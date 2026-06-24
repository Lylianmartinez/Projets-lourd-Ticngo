package com.ticngo.ticngo.service;

import com.google.zxing.BarcodeFormat;
import com.google.zxing.client.j2se.MatrixToImageWriter;
import com.google.zxing.common.BitMatrix;
import com.google.zxing.qrcode.QRCodeWriter;
import com.lowagie.text.*;
import com.lowagie.text.pdf.*;
import com.lowagie.text.pdf.draw.LineSeparator;
import com.ticngo.ticngo.dto.TicketForm;
import com.ticngo.ticngo.entity.Client;
import com.ticngo.ticngo.entity.PricingCategory;
import com.ticngo.ticngo.entity.Session;
import com.ticngo.ticngo.entity.Show;
import com.ticngo.ticngo.entity.Ticket;
import com.ticngo.ticngo.entity.Ticket.TicketStatus;
import com.ticngo.ticngo.repository.ClientRepository;
import com.ticngo.ticngo.repository.PricingCategoryRepository;
import com.ticngo.ticngo.repository.SessionRepository;
import com.ticngo.ticngo.repository.TicketRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.mail.SimpleMailMessage;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.awt.Color;
import java.io.ByteArrayOutputStream;
import java.time.format.DateTimeFormatter;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.NoSuchElementException;

@Service
public class TicketService {

    private static final Logger log = LoggerFactory.getLogger(TicketService.class);

    @Autowired
    private TicketRepository ticketRepository;
    @Autowired
    private SessionRepository sessionRepository;
    @Autowired
    private ClientRepository clientRepository;
    @Autowired
    private PricingCategoryRepository pricingCategoryRepository;
    @Autowired(required = false)
    private JavaMailSender mailSender;

    @Value("${ticngo.mail.enabled:false}")
    private boolean mailEnabled;

    public List<Ticket> findAll() {
        return ticketRepository.findAll();
    }

    @Transactional(readOnly = true)
    public Ticket findById(Long id) {
        return ticketRepository.findById(id)
            .orElseThrow(() -> new NoSuchElementException("Billet introuvable : " + id));
    }

    @Transactional
    public Ticket create(TicketForm form) {
        Client client = clientRepository.findById(form.getClientId())
            .orElseThrow(() -> new NoSuchElementException("Client introuvable"));
        Session session = sessionRepository.findById(form.getSessionId())
            .orElseThrow(() -> new NoSuchElementException("Séance introuvable"));
        PricingCategory pricing = pricingCategoryRepository.findById(form.getPricingCategoryId())
            .orElseThrow(() -> new NoSuchElementException("Tarif introuvable"));

        if (session.getAvailableSeats() != null && session.getAvailableSeats() <= 0) {
            throw new IllegalStateException("Plus de places disponibles pour cette séance");
        }

        Ticket ticket = new Ticket();
        ticket.setClient(client);
        ticket.setSession(session);
        ticket.setPricingCategory(pricing);
        ticket.setPricePaid(form.getPricePaid());
        ticket.setStatus(TicketStatus.VALID);

        if (session.getAvailableSeats() != null) {
            session.setAvailableSeats(session.getAvailableSeats() - 1);
            sessionRepository.save(session);
        }

        return ticketRepository.save(ticket);
    }

    @Transactional
    public Ticket updateStatus(Long id, TicketStatus newStatus) {
        Ticket ticket = findById(id);
        TicketStatus oldStatus = ticket.getStatus();
        ticket.setStatus(newStatus);
        ticketRepository.save(ticket);

        if (oldStatus == TicketStatus.VALID &&
            (newStatus == TicketStatus.CANCELLED || newStatus == TicketStatus.REFUNDED)) {
            Session session = ticket.getSession();
            if (session.getAvailableSeats() != null) {
                session.setAvailableSeats(session.getAvailableSeats() + 1);
                sessionRepository.save(session);
            }
            if (mailEnabled && mailSender != null) {
                sendCancellationEmail(ticket);
            }
        }

        return ticket;
    }

    public List<Ticket> search(TicketStatus status, Long clientId, Long showId) {
        return ticketRepository.search(status, clientId, showId);
    }

    public Map<String, Long> getStats() {
        Map<String, Long> stats = new HashMap<>();
        stats.put("total", ticketRepository.count());
        stats.put("valid", ticketRepository.countByStatus(TicketStatus.VALID));
        stats.put("cancelled", ticketRepository.countByStatus(TicketStatus.CANCELLED));
        stats.put("refunded", ticketRepository.countByStatus(TicketStatus.REFUNDED));
        return stats;
    }

    @Transactional(readOnly = true)
    public byte[] generatePdf(Long ticketId) throws Exception {
        Ticket ticket = findById(ticketId);
        Session session = ticket.getSession();
        Show show = session.getShow();

        ByteArrayOutputStream baos = new ByteArrayOutputStream();
        Document document = new Document(PageSize.A4);
        PdfWriter.getInstance(document, baos);
        document.open();

        Font titleFont = FontFactory.getFont(FontFactory.HELVETICA_BOLD, 22, Color.DARK_GRAY);
        Font sectionFont = FontFactory.getFont(FontFactory.HELVETICA_BOLD, 13, Color.DARK_GRAY);
        Font normalFont = FontFactory.getFont(FontFactory.HELVETICA, 12, Color.BLACK);
        Font codeFont = FontFactory.getFont(FontFactory.COURIER_BOLD, 20, Color.BLACK);

        // En-tête
        Paragraph header = new Paragraph("TIC'N GO — BILLET", titleFont);
        header.setAlignment(Element.ALIGN_CENTER);
        header.setSpacingAfter(20);
        document.add(header);
        document.add(new Paragraph(new Chunk(new LineSeparator())));
        document.add(Chunk.NEWLINE);

        // Infos spectacle
        DateTimeFormatter fmt = DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm");
        document.add(new Paragraph("Spectacle", sectionFont));
        document.add(new Paragraph(show.getTitle(), normalFont));
        if (show.getVenue() != null) {
            document.add(new Paragraph("Lieu : " + show.getVenue().getName(), normalFont));
        }
        document.add(new Paragraph("Date : " + session.getDateTime().format(fmt), normalFont));
        document.add(Chunk.NEWLINE);

        // Infos client
        document.add(new Paragraph("Client", sectionFont));
        document.add(new Paragraph(ticket.getClient().getName(), normalFont));
        document.add(new Paragraph(ticket.getClient().getEmail(), normalFont));
        document.add(Chunk.NEWLINE);

        // Tarif & statut
        document.add(new Paragraph("Tarification", sectionFont));
        document.add(new Paragraph(ticket.getPricingCategory().getName()
            + " — " + ticket.getPricePaid() + " €", normalFont));
        document.add(new Paragraph("Statut : " + ticket.getStatus().getLabel(), normalFont));
        document.add(Chunk.NEWLINE);

        document.add(new Paragraph(new Chunk(new LineSeparator())));
        document.add(Chunk.NEWLINE);

        // Numéro de billet
        Paragraph ticketNum = new Paragraph(ticket.getTicketNumber(), codeFont);
        ticketNum.setAlignment(Element.ALIGN_CENTER);
        document.add(ticketNum);
        document.add(Chunk.NEWLINE);

        // QR Code
        try {
            byte[] qrBytes = generateQrCode(ticket.getTicketNumber(), 200, 200);
            Image qrImage = Image.getInstance(qrBytes);
            qrImage.setAlignment(Image.ALIGN_CENTER);
            qrImage.scaleToFit(150, 150);
            document.add(qrImage);
        } catch (Exception e) {
            // QR code optionnel : le billet reste valide sans, on n'interrompt pas la génération du PDF
            log.warn("Impossible d'ajouter le QR code au PDF du billet : {}", e.getMessage());
        }

        document.close();
        return baos.toByteArray();
    }

    public String generateQrCodeBase64(String content) throws Exception {
        byte[] bytes = generateQrCode(content, 200, 200);
        return java.util.Base64.getEncoder().encodeToString(bytes);
    }

    private byte[] generateQrCode(String content, int width, int height) throws Exception {
        QRCodeWriter writer = new QRCodeWriter();
        BitMatrix matrix = writer.encode(content, BarcodeFormat.QR_CODE, width, height);
        ByteArrayOutputStream stream = new ByteArrayOutputStream();
        MatrixToImageWriter.writeToStream(matrix, "PNG", stream);
        return stream.toByteArray();
    }

    private void sendCancellationEmail(Ticket ticket) {
        try {
            SimpleMailMessage msg = new SimpleMailMessage();
            msg.setTo(ticket.getClient().getEmail());
            msg.setSubject("Annulation — " + ticket.getSession().getShow().getTitle());
            msg.setText(String.format(
                "Bonjour %s,%n%nVotre billet n° %s pour \"%s\" a été %s.%n%nCordialement,%nL'équipe Tic'n Go",
                ticket.getClient().getName(),
                ticket.getTicketNumber(),
                ticket.getSession().getShow().getTitle(),
                ticket.getStatus().getLabel().toLowerCase()
            ));
            mailSender.send(msg);
        } catch (Exception e) {
            // L'envoi d'email est best-effort : un échec ne doit pas bloquer l'annulation du billet
            log.warn("Échec de l'envoi de l'email d'annulation : {}", e.getMessage());
        }
    }

    public void delete(Long id) {
        ticketRepository.deleteById(id);
    }
}
