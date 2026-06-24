package com.ticngo.ticngo.javafx.client;

import com.ticngo.ticngo.TicNGoApp;
import com.ticngo.ticngo.dto.TicketForm;
import com.ticngo.ticngo.entity.*;
import com.ticngo.ticngo.javafx.SessionContext;
import com.ticngo.ticngo.repository.*;
import com.ticngo.ticngo.service.TicketService;
import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.geometry.Insets;
import javafx.scene.control.*;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.layout.VBox;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.io.ByteArrayInputStream;
import java.time.LocalDateTime;
import java.time.ZoneId;
import java.time.format.DateTimeFormatter;
import java.util.Base64;
import java.util.List;

@Component
public class ClientController {

    @FXML private Label welcomeLabel;

    // ─── Spectacles ──────────────────────────────────────────────────────────
    @FXML private TableView<Show>          showTable;
    @FXML private TableColumn<Show,String> showTitleCol;
    @FXML private TableColumn<Show,String> showVenueCol;
    @FXML private TableColumn<Show,String> showDurationCol;
    @FXML private TableColumn<Show,String> showLangCol;
    @FXML private TableColumn<Show,String> showNextSessionCol;
    @FXML private TextField searchShowField;
    private ObservableList<Show> allShows = FXCollections.observableArrayList();

    // ─── Mes billets ─────────────────────────────────────────────────────────
    @FXML private TableView<Ticket>          ticketTable;
    @FXML private TableColumn<Ticket,String> ticketNumberCol;
    @FXML private TableColumn<Ticket,String> ticketShowCol;
    @FXML private TableColumn<Ticket,String> ticketDateCol;
    @FXML private TableColumn<Ticket,String> ticketPricingCol;
    @FXML private TableColumn<Ticket,String> ticketStatusCol;
    @FXML private TableColumn<Ticket,String> ticketPriceCol;

    // ─── Dépendances ─────────────────────────────────────────────────────────
    @Autowired private ShowRepository          showRepository;
    @Autowired private TicketRepository        ticketRepository;
    @Autowired private SessionRepository       sessionRepository;
    @Autowired private PricingCategoryRepository pricingRepository;
    @Autowired private TicketService           ticketService;
    @Autowired private SessionContext          sessionContext;

    private static final DateTimeFormatter FMT = DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm");

    // ─── Initialisation ──────────────────────────────────────────────────────

    @FXML
    public void initialize() {
        welcomeLabel.setText("Bonjour, " + sessionContext.getDisplayName());
        setupShowTable();
        setupTicketTable();
        loadShows();
        loadMyTickets();
    }

    // ─── SPECTACLES ──────────────────────────────────────────────────────────

    private void setupShowTable() {
        showTitleCol.setCellValueFactory(c    -> new SimpleStringProperty(c.getValue().getTitle()));
        showVenueCol.setCellValueFactory(c    -> new SimpleStringProperty(
                c.getValue().getVenue() != null ? c.getValue().getVenue().getName() : "—"));
        showDurationCol.setCellValueFactory(c -> new SimpleStringProperty(
                c.getValue().getDurationMinutes() != null ? c.getValue().getDurationMinutes() + " min" : "—"));
        showLangCol.setCellValueFactory(c     -> new SimpleStringProperty(
                c.getValue().getLanguage() != null ? c.getValue().getLanguage() : "—"));
        showNextSessionCol.setCellValueFactory(c -> {
            // Cherche la prochaine séance de ce spectacle
            List<Session> sessions = sessionRepository
                    .findByShowIdAndDateTimeAfterOrderByDateTimeAsc(c.getValue().getId(), LocalDateTime.now(ZoneId.systemDefault()));
            String next = sessions.isEmpty() ? "Aucune séance" : sessions.get(0).getDateTime().format(FMT);
            return new SimpleStringProperty(next);
        });
    }

    @FXML public void loadShows() {
        allShows.setAll(showRepository.findAllWithDetails());
        showTable.setItems(allShows);
    }

    @FXML public void filterShows() {
        String q = searchShowField.getText().toLowerCase();
        if (q.isBlank()) { showTable.setItems(allShows); return; }
        showTable.setItems(allShows.filtered(s -> s.getTitle().toLowerCase().contains(q)));
    }

    @FXML public void bookShow() {
        Show selected = showTable.getSelectionModel().getSelectedItem();
        if (selected == null) { alert("Sélectionnez un spectacle."); return; }

        List<Session> sessions = sessionRepository
                .findByShowIdAndDateTimeAfterOrderByDateTimeAsc(selected.getId(), LocalDateTime.now(ZoneId.systemDefault()));
        if (sessions.isEmpty()) { alert("Aucune séance disponible pour ce spectacle."); return; }

        List<PricingCategory> pricings = pricingRepository.findAll();
        if (pricings.isEmpty()) { alert("Aucun tarif disponible."); return; }

        // Dialogue de réservation
        Dialog<ButtonType> dlg = new Dialog<>();
        dlg.setTitle("Réserver — " + selected.getTitle());

        ComboBox<Session> sessionBox = new ComboBox<>(FXCollections.observableArrayList(sessions));
        sessionBox.setConverter(new javafx.util.StringConverter<>() {
            public String toString(Session s)   { return s == null ? "" : s.getDateTime().format(FMT) + " (" + s.getAvailableSeats() + " places)"; }
            public Session fromString(String s) { return null; }
        });
        sessionBox.getSelectionModel().selectFirst();

        ComboBox<PricingCategory> pricingBox = new ComboBox<>(FXCollections.observableArrayList(pricings));
        pricingBox.setConverter(new javafx.util.StringConverter<>() {
            public String toString(PricingCategory p)   { return p == null ? "" : p.getName() + " — " + p.getFinalPrice() + " €"; }
            public PricingCategory fromString(String s) { return null; }
        });
        pricingBox.getSelectionModel().selectFirst();

        Spinner<Integer> qtySpinner = new Spinner<>(1, 10, 1);
        qtySpinner.setEditable(true);

        VBox content = new VBox(10,
                new Label("Séance :"),     sessionBox,
                new Label("Tarif :"),      pricingBox,
                new Label("Quantité :"),   qtySpinner
        );
        content.setPadding(new Insets(20));
        dlg.getDialogPane().setContent(content);
        dlg.getDialogPane().getButtonTypes().addAll(ButtonType.OK, ButtonType.CANCEL);

        dlg.showAndWait().ifPresent(btn -> {
            if (btn == ButtonType.OK) {
                confirmBooking(sessionBox.getValue(), pricingBox.getValue(), qtySpinner.getValue());
            }
        });
    }

    /** Valide la disponibilité puis crée les billets pour la réservation choisie. */
    private void confirmBooking(Session session, PricingCategory pricing, int qty) {
        if (session == null || pricing == null) {
            return;
        }
        if (session.getAvailableSeats() != null && session.getAvailableSeats() < qty) {
            alert("Pas assez de places disponibles (" + session.getAvailableSeats() + " restantes).");
            return;
        }
        try {
            Client client = sessionContext.getCurrentClient();
            createTickets(client, session, pricing, qty);
            alert(qty + " billet(s) réservé(s) avec succès !");
            loadMyTickets();
        } catch (Exception e) {
            alert("Erreur lors de la réservation : " + e.getMessage());
        }
    }

    private void createTickets(Client client, Session session, PricingCategory pricing, int qty) {
        for (int i = 0; i < qty; i++) {
            TicketForm tf = new TicketForm();
            tf.setClientId(client.getId());
            tf.setSessionId(session.getId());
            tf.setPricingCategoryId(pricing.getId());
            tf.setPricePaid(pricing.getFinalPrice());
            ticketService.create(tf);
        }
    }

    // ─── MES BILLETS ─────────────────────────────────────────────────────────

    private void setupTicketTable() {
        ticketNumberCol.setCellValueFactory(c  -> new SimpleStringProperty(c.getValue().getTicketNumber()));
        ticketShowCol.setCellValueFactory(c    -> new SimpleStringProperty(
                c.getValue().getSession() != null && c.getValue().getSession().getShow() != null
                        ? c.getValue().getSession().getShow().getTitle() : "—"));
        ticketDateCol.setCellValueFactory(c    -> new SimpleStringProperty(
                c.getValue().getSession() != null && c.getValue().getSession().getDateTime() != null
                        ? c.getValue().getSession().getDateTime().format(FMT) : "—"));
        ticketPricingCol.setCellValueFactory(c -> new SimpleStringProperty(
                c.getValue().getPricingCategory() != null
                        ? c.getValue().getPricingCategory().getName() : "—"));
        ticketStatusCol.setCellValueFactory(c  -> new SimpleStringProperty(c.getValue().getStatus().getLabel()));
        ticketPriceCol.setCellValueFactory(c   -> new SimpleStringProperty(c.getValue().getPricePaid() + " €"));
    }

    @FXML public void loadMyTickets() {
        Client client = sessionContext.getCurrentClient();
        if (client == null) return;
        ticketTable.setItems(FXCollections.observableArrayList(
                ticketRepository.findByClientIdWithDetails(client.getId())));
    }

    @FXML public void showQrCode() {
        Ticket selected = ticketTable.getSelectionModel().getSelectedItem();
        if (selected == null) { alert("Sélectionnez un billet."); return; }
        try {
            String base64 = ticketService.generateQrCodeBase64(selected.getTicketNumber());
            byte[] bytes  = Base64.getDecoder().decode(base64);
            Image fxImage = new Image(new ByteArrayInputStream(bytes));

            ImageView iv = new ImageView(fxImage);
            iv.setFitWidth(250); iv.setFitHeight(250); iv.setPreserveRatio(true);

            VBox box = new VBox(10,
                    new Label("Billet : " + selected.getTicketNumber()),
                    iv);
            box.setPadding(new Insets(20));
            box.setAlignment(javafx.geometry.Pos.CENTER);

            Dialog<Void> qrDlg = new Dialog<>();
            qrDlg.setTitle("QR Code — " + selected.getTicketNumber());
            qrDlg.getDialogPane().setContent(box);
            qrDlg.getDialogPane().getButtonTypes().add(ButtonType.CLOSE);
            qrDlg.showAndWait();
        } catch (Exception e) {
            alert("Erreur QR : " + e.getMessage());
        }
    }

    // ─── Navigation ──────────────────────────────────────────────────────────

    @FXML public void handleLogout() {
        sessionContext.clear();
        try {
            TicNGoApp.navigateTo("/fxml/login.fxml", "Tic'n Go — Connexion", 460, 420, false);
        } catch (Exception e) {
            alert("Erreur : " + e.getMessage());
        }
    }

    private void alert(String msg) {
        new Alert(Alert.AlertType.INFORMATION, msg, ButtonType.OK).showAndWait();
    }
}
