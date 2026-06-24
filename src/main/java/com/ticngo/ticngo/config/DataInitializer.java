package com.ticngo.ticngo.config;

import com.ticngo.ticngo.entity.*;
import com.ticngo.ticngo.entity.Ticket.TicketStatus;
import com.ticngo.ticngo.repository.*;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.CommandLineRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.time.ZoneId;

/**
 * Initialise des données de démonstration au démarrage si la base est vide.
 * Crée également le compte admin par défaut.
 */
@Component
public class DataInitializer implements CommandLineRunner {

    private static final Logger log = LoggerFactory.getLogger(DataInitializer.class);

    private static final String DEMO_CLIENT_PASSWORD = "client123";
    private static final BigDecimal STANDARD_PRICE = new BigDecimal("35.00");
    private static final String LANG_FRENCH = "Français";

    @Autowired private AdminRepository adminRepo;
    @Autowired private VenueRepository venueRepo;
    @Autowired private TagRepository tagRepo;
    @Autowired private ShowRepository showRepo;
    @Autowired private SessionRepository sessionRepo;
    @Autowired private ClientRepository clientRepo;
    @Autowired private PricingCategoryRepository pricingRepo;
    @Autowired private TicketRepository ticketRepo;
    @Autowired private PasswordEncoder passwordEncoder;

    @Override
    public void run(String... args) {
        createAdminIfMissing();
        if (showRepo.count() == 0) {
            loadSampleData();
        } else {
            fixClientPasswordsIfMissing();
            fixExpiredSessions();
        }
    }

    private void fixExpiredSessions() {
        LocalDateTime now = LocalDateTime.now(ZoneId.systemDefault());
        sessionRepo.findAll().stream()
            .filter(s -> s.getDateTime().isBefore(now))
            .forEach(s -> {
                s.setDateTime(s.getDateTime().plusYears(
                    java.time.temporal.ChronoUnit.YEARS.between(s.getDateTime(), now) + 1));
                sessionRepo.save(s);
            });
    }

    private void fixClientPasswordsIfMissing() {
        clientRepo.findAll().stream()
            .filter(c -> c.getPassword() == null || c.getPassword().isBlank())
            .forEach(c -> {
                c.setPassword(passwordEncoder.encode(DEMO_CLIENT_PASSWORD));
                clientRepo.save(c);
                log.info(">>> Mot de passe initialisé pour : {}", c.getEmail());
            });
    }

    private void createAdminIfMissing() {
        if (adminRepo.count() == 0) {
            Admin admin = new Admin();
            admin.setEmail("admin@ticngo.fr");
            admin.setPassword(passwordEncoder.encode("admin123"));
            admin.setRole(Admin.AdminRole.SUPER_ADMIN);
            adminRepo.save(admin);
            log.info(">>> Compte admin créé : admin@ticngo.fr / admin123");
        }
    }

    private void loadSampleData() {
        // Tags
        Tag tagComedyMusical = createTag("Comédie musicale");
        Tag tagOnemanShow = createTag("One-man-show");
        Tag tagTheatre = createTag("Théâtre");
        Tag tagJeunesse = createTag("Jeunesse");
        Tag tagHumour = createTag("Humour");

        // Lieux
        Venue olympia = new Venue();
        olympia.setName("L'Olympia");
        olympia.setAddress("28 Boulevard des Capucines, 75009 Paris");
        olympia.setCapacity(1996);
        venueRepo.save(olympia);

        Venue comedie = new Venue();
        comedie.setName("La Comédie des Champs-Élysées");
        comedie.setAddress("15 Avenue Montaigne, 75008 Paris");
        comedie.setCapacity(600);
        venueRepo.save(comedie);

        // Tarifs
        PricingCategory plein = createPricing("Plein tarif", "Tarif standard", STANDARD_PRICE, 0);
        PricingCategory reduit = createPricing("Tarif réduit", "Étudiants, demandeurs d'emploi", STANDARD_PRICE, 30);
        PricingCategory groupe = createPricing("Groupe (10+)", "À partir de 10 personnes", STANDARD_PRICE, 20);

        // Spectacle 1
        Show show1 = new Show();
        show1.setTitle("Les Misérables — La Comédie Musicale");
        show1.setVenue(olympia);
        show1.setDurationMinutes(150);
        show1.setLanguage(LANG_FRENCH);
        show1.setShortDescription("Le chef-d'œuvre de Victor Hugo adapté en comédie musicale spectaculaire.");
        show1.setLongDescription("Plongez dans le Paris du XIXe siècle avec Jean Valjean, Fantine et Cosette dans cette adaptation grandiose qui mêle chants, danses et décors époustouflants.");
        show1.getTags().add(tagComedyMusical);
        show1.getTags().add(tagTheatre);
        showRepo.save(show1);

        // Séances spectacle 1
        createSession(show1, LocalDateTime.now(ZoneId.systemDefault()).plusDays(7).withHour(20).withMinute(0), 1996);
        createSession(show1, LocalDateTime.now(ZoneId.systemDefault()).plusDays(8).withHour(15).withMinute(0), 1996);
        createSession(show1, LocalDateTime.now(ZoneId.systemDefault()).plusDays(14).withHour(20).withMinute(0), 1996);

        // Spectacle 2
        Show show2 = new Show();
        show2.setTitle("Gad Elmaleh — Heureux !");
        show2.setVenue(comedie);
        show2.setDurationMinutes(90);
        show2.setLanguage(LANG_FRENCH);
        show2.setShortDescription("Gad Elmaleh revient sur scène avec un nouveau spectacle plein de bonne humeur.");
        show2.getTags().add(tagOnemanShow);
        show2.getTags().add(tagHumour);
        show2.setMinAge(16);
        showRepo.save(show2);

        // Spectacle 3 — Jeunesse
        Show show3 = new Show();
        show3.setTitle("Le Petit Prince — Spectacle jeunesse");
        show3.setVenue(comedie);
        show3.setDurationMinutes(60);
        show3.setLanguage(LANG_FRENCH);
        show3.setMinAge(3);
        show3.setShortDescription("Adaptation théâtrale du chef-d'œuvre de Saint-Exupéry pour toute la famille.");
        show3.getTags().add(tagJeunesse);
        show3.getTags().add(tagTheatre);
        showRepo.save(show3);
        createSession(show3, LocalDateTime.now(ZoneId.systemDefault()).plusDays(5).withHour(14).withMinute(0), 600);

        Session session2 = createSession(show2, LocalDateTime.now(ZoneId.systemDefault()).plusDays(3).withHour(20).withMinute(30), 600);
        createSession(show2, LocalDateTime.now(ZoneId.systemDefault()).plusDays(10).withHour(19).withMinute(0), 600);

        // Clients
        Client client1 = new Client();
        client1.setName("Marie Dupont");
        client1.setEmail("marie.dupont@email.fr");
        client1.setPhone("+33 6 12 34 56 78");
        client1.setAddress("10 Rue de Rivoli, 75001 Paris");
        client1.setPassword(passwordEncoder.encode(DEMO_CLIENT_PASSWORD));
        clientRepo.save(client1);

        Client client2 = new Client();
        client2.setName("Jean Martin");
        client2.setEmail("jean.martin@email.fr");
        client2.setPassword(passwordEncoder.encode(DEMO_CLIENT_PASSWORD));
        clientRepo.save(client2);

        Client client3 = new Client();
        client3.setName("Sophie Bernard");
        client3.setEmail("sophie.bernard@email.fr");
        client3.setPhone("+33 7 98 76 54 32");
        client3.setPassword(passwordEncoder.encode(DEMO_CLIENT_PASSWORD));
        clientRepo.save(client3);

        log.info(">>> Comptes clients de démo : marie.dupont@email.fr / client123");

        // Billets
        createTicket(client1, session2, plein, new BigDecimal("35.00"), TicketStatus.VALID);
        createTicket(client2, session2, reduit, new BigDecimal("24.50"), TicketStatus.VALID);
        createTicket(client3, session2, plein, new BigDecimal("35.00"), TicketStatus.CANCELLED);
        createTicket(client1, session2, groupe, new BigDecimal("28.00"), TicketStatus.VALID);

        log.info(">>> Données de démonstration chargées.");
    }

    private Tag createTag(String label) {
        Tag tag = new Tag();
        tag.setLabel(label);
        return tagRepo.save(tag);
    }

    private PricingCategory createPricing(String name, String desc, BigDecimal base, int discount) {
        PricingCategory p = new PricingCategory();
        p.setName(name);
        p.setDescription(desc);
        p.setBasePrice(base);
        p.setDiscountPercent(discount);
        BigDecimal reduction = base.multiply(BigDecimal.valueOf(discount)).divide(BigDecimal.valueOf(100));
        p.setFinalPrice(base.subtract(reduction));
        return pricingRepo.save(p);
    }

    private Session createSession(Show show, LocalDateTime dt, int seats) {
        Session s = new Session();
        s.setShow(show);
        s.setDateTime(dt);
        s.setTotalSeats(seats);
        s.setAvailableSeats(seats);
        return sessionRepo.save(s);
    }

    private void createTicket(Client client, Session session, PricingCategory pricing,
                               BigDecimal price, TicketStatus status) {
        Ticket t = new Ticket();
        t.setClient(client);
        t.setSession(session);
        t.setPricingCategory(pricing);
        t.setPricePaid(price);
        t.setStatus(status);
        if (status == TicketStatus.VALID && session.getAvailableSeats() != null) {
            session.setAvailableSeats(session.getAvailableSeats() - 1);
            sessionRepo.save(session);
        }
        ticketRepo.save(t);
    }
}
