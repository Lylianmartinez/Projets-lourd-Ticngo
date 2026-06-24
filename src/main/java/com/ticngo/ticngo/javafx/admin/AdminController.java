package com.ticngo.ticngo.javafx.admin;

import com.ticngo.ticngo.TicNGoApp;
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
import javafx.scene.layout.GridPane;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.io.File;
import java.io.FileOutputStream;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.Optional;

@Component
public class AdminController {

    // ─── Header ──────────────────────────────────────────────────────────────
    @FXML private Label welcomeLabel;

    // ─── Spectacles ──────────────────────────────────────────────────────────
    @FXML private TableView<Show>          showTable;
    @FXML private TableColumn<Show,String> showIdCol;
    @FXML private TableColumn<Show,String> showTitleCol;
    @FXML private TableColumn<Show,String> showVenueCol;
    @FXML private TableColumn<Show,String> showDurationCol;
    @FXML private TableColumn<Show,String> showLangCol;
    @FXML private TableColumn<Show,String> showAgeCol;
    @FXML private TextField searchShowField;
    private ObservableList<Show> allShows = FXCollections.observableArrayList();

    // ─── Clients ─────────────────────────────────────────────────────────────
    @FXML private TableView<Client>          clientTable;
    @FXML private TableColumn<Client,String> clientIdCol;
    @FXML private TableColumn<Client,String> clientNameCol;
    @FXML private TableColumn<Client,String> clientEmailCol;
    @FXML private TableColumn<Client,String> clientPhoneCol;
    @FXML private TextField searchClientField;
    private ObservableList<Client> allClients = FXCollections.observableArrayList();

    // ─── Billets ─────────────────────────────────────────────────────────────
    @FXML private TableView<Ticket>          ticketTable;
    @FXML private TableColumn<Ticket,String> ticketIdCol;
    @FXML private TableColumn<Ticket,String> ticketNumberCol;
    @FXML private TableColumn<Ticket,String> ticketClientCol;
    @FXML private TableColumn<Ticket,String> ticketShowCol;
    @FXML private TableColumn<Ticket,String> ticketDateCol;
    @FXML private TableColumn<Ticket,String> ticketStatusCol;
    @FXML private TableColumn<Ticket,String> ticketPriceCol;

    // ─── Lieux ───────────────────────────────────────────────────────────────
    @FXML private TableView<Venue>          venueTable;
    @FXML private TableColumn<Venue,String> venueIdCol;
    @FXML private TableColumn<Venue,String> venueNameCol;
    @FXML private TableColumn<Venue,String> venueAddressCol;
    @FXML private TableColumn<Venue,String> venueCapacityCol;

    // ─── Services ────────────────────────────────────────────────────────────
    @Autowired private ShowRepository    showRepository;
    @Autowired private ClientRepository  clientRepository;
    @Autowired private TicketRepository  ticketRepository;
    @Autowired private VenueRepository   venueRepository;
    @Autowired private TicketService     ticketService;
    @Autowired private SessionContext    sessionContext;

    private static final DateTimeFormatter FMT = DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm");
    private static final String MSG_SELECT_TICKET = "Sélectionnez un billet.";

    // ─── Initialisation ──────────────────────────────────────────────────────

    @FXML
    public void initialize() {
        welcomeLabel.setText("Connecté : " + sessionContext.getDisplayName());
        setupShowTable();
        setupClientTable();
        setupTicketTable();
        setupVenueTable();
        loadShows();
        loadClients();
        loadTickets();
        loadVenues();
    }

    // ─── SPECTACLES ──────────────────────────────────────────────────────────

    private void setupShowTable() {
        showIdCol.setCellValueFactory(c       -> new SimpleStringProperty(String.valueOf(c.getValue().getId())));
        showTitleCol.setCellValueFactory(c    -> new SimpleStringProperty(c.getValue().getTitle()));
        showVenueCol.setCellValueFactory(c    -> new SimpleStringProperty(
                c.getValue().getVenue() != null ? c.getValue().getVenue().getName() : "—"));
        showDurationCol.setCellValueFactory(c -> new SimpleStringProperty(
                c.getValue().getDurationMinutes() != null ? c.getValue().getDurationMinutes() + " min" : "—"));
        showLangCol.setCellValueFactory(c     -> new SimpleStringProperty(
                c.getValue().getLanguage() != null ? c.getValue().getLanguage() : "—"));
        showAgeCol.setCellValueFactory(c      -> new SimpleStringProperty(
                c.getValue().getMinAge() != null ? c.getValue().getMinAge() + "+" : "Tout public"));
    }

    @FXML public void loadShows() {
        allShows.setAll(showRepository.findAllWithDetails());
        showTable.setItems(allShows);
    }

    @FXML public void filterShows() {
        String q = searchShowField.getText().toLowerCase();
        if (q.isBlank()) {
            showTable.setItems(allShows);
        } else {
            showTable.setItems(allShows.filtered(s ->
                    s.getTitle().toLowerCase().contains(q)));
        }
    }

    @FXML public void addShow() {
        showShowDialog(null).ifPresent(show -> {
            showRepository.save(show);
            loadShows();
        });
    }

    @FXML public void editShow() {
        Show selected = showTable.getSelectionModel().getSelectedItem();
        if (selected == null) { alert("Sélectionnez un spectacle."); return; }
        showShowDialog(selected).ifPresent(show -> {
            showRepository.save(show);
            loadShows();
        });
    }

    @FXML public void deleteShow() {
        Show selected = showTable.getSelectionModel().getSelectedItem();
        if (selected == null) { alert("Sélectionnez un spectacle."); return; }
        if (confirm("Supprimer « " + selected.getTitle() + " » ?")) {
            showRepository.deleteById(selected.getId());
            loadShows();
        }
    }

    private Optional<Show> showShowDialog(Show existing) {
        boolean isNew = (existing == null);
        Show show = isNew ? new Show() : existing;

        Dialog<Show> dlg = new Dialog<>();
        dlg.setTitle(isNew ? "Nouveau spectacle" : "Modifier spectacle");

        GridPane grid = new GridPane();
        grid.setHgap(10); grid.setVgap(10);
        grid.setPadding(new Insets(20));

        TextField titleF    = field(show.getTitle());
        TextField durationF = field(show.getDurationMinutes() != null ? String.valueOf(show.getDurationMinutes()) : "");
        TextField langF     = field(show.getLanguage());
        TextField ageF      = field(show.getMinAge() != null ? String.valueOf(show.getMinAge()) : "");
        TextField descF     = field(show.getShortDescription());

        // Combobox lieux
        List<Venue> venues = venueRepository.findAll();
        ComboBox<Venue> venueBox = new ComboBox<>(FXCollections.observableArrayList(venues));
        venueBox.setConverter(new javafx.util.StringConverter<>() {
            public String toString(Venue v)   { return v == null ? "" : v.getName(); }
            public Venue fromString(String s) { return null; }
        });
        if (show.getVenue() != null) venueBox.setValue(show.getVenue());

        grid.addRow(0, new Label("Titre *"), titleF);
        grid.addRow(1, new Label("Lieu"),    venueBox);
        grid.addRow(2, new Label("Durée (min)"), durationF);
        grid.addRow(3, new Label("Langue"),   langF);
        grid.addRow(4, new Label("Âge min"),  ageF);
        grid.addRow(5, new Label("Description courte"), descF);

        dlg.getDialogPane().setContent(grid);
        dlg.getDialogPane().getButtonTypes().addAll(ButtonType.OK, ButtonType.CANCEL);

        dlg.setResultConverter(btn -> {
            if (btn != ButtonType.OK) return null;
            if (titleF.getText().isBlank()) { alert("Le titre est obligatoire."); return null; }
            show.setTitle(titleF.getText().trim());
            show.setVenue(venueBox.getValue());
            show.setLanguage(langF.getText().trim());
            show.setShortDescription(descF.getText().trim());
            try { show.setDurationMinutes(Integer.parseInt(durationF.getText().trim())); } catch (NumberFormatException e) { /* champ optionnel : valeur ignorée si non numérique */ }
            try { show.setMinAge(Integer.parseInt(ageF.getText().trim())); } catch (NumberFormatException e) { /* champ optionnel : valeur ignorée si non numérique */ }
            return show;
        });

        return dlg.showAndWait();
    }

    // ─── CLIENTS ─────────────────────────────────────────────────────────────

    private void setupClientTable() {
        clientIdCol.setCellValueFactory(c    -> new SimpleStringProperty(String.valueOf(c.getValue().getId())));
        clientNameCol.setCellValueFactory(c  -> new SimpleStringProperty(c.getValue().getName()));
        clientEmailCol.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getEmail()));
        clientPhoneCol.setCellValueFactory(c -> new SimpleStringProperty(
                c.getValue().getPhone() != null ? c.getValue().getPhone() : "—"));
    }

    @FXML public void loadClients() {
        allClients.setAll(clientRepository.findAll());
        clientTable.setItems(allClients);
    }

    @FXML public void filterClients() {
        String q = searchClientField.getText().toLowerCase();
        if (q.isBlank()) {
            clientTable.setItems(allClients);
        } else {
            clientTable.setItems(allClients.filtered(c ->
                    c.getName().toLowerCase().contains(q) ||
                    c.getEmail().toLowerCase().contains(q)));
        }
    }

    @FXML public void editClient() {
        Client selected = clientTable.getSelectionModel().getSelectedItem();
        if (selected == null) { alert("Sélectionnez un client."); return; }

        Dialog<Client> dlg = new Dialog<>();
        dlg.setTitle("Modifier client");
        GridPane grid = new GridPane();
        grid.setHgap(10); grid.setVgap(10); grid.setPadding(new Insets(20));

        TextField nameF  = field(selected.getName());
        TextField emailF = field(selected.getEmail());
        TextField phoneF = field(selected.getPhone());

        grid.addRow(0, new Label("Nom"),       nameF);
        grid.addRow(1, new Label("Email"),     emailF);
        grid.addRow(2, new Label("Téléphone"), phoneF);

        dlg.getDialogPane().setContent(grid);
        dlg.getDialogPane().getButtonTypes().addAll(ButtonType.OK, ButtonType.CANCEL);
        dlg.setResultConverter(btn -> {
            if (btn != ButtonType.OK) return null;
            selected.setName(nameF.getText().trim());
            selected.setEmail(emailF.getText().trim());
            selected.setPhone(phoneF.getText().trim());
            return selected;
        });

        dlg.showAndWait().ifPresent(c -> {
            clientRepository.save(c);
            loadClients();
        });
    }

    @FXML public void deleteClient() {
        Client selected = clientTable.getSelectionModel().getSelectedItem();
        if (selected == null) { alert("Sélectionnez un client."); return; }
        if (confirm("Supprimer le client « " + selected.getName() + " » ?")) {
            clientRepository.deleteById(selected.getId());
            loadClients();
        }
    }

    // ─── BILLETS ─────────────────────────────────────────────────────────────

    private void setupTicketTable() {
        ticketIdCol.setCellValueFactory(c     -> new SimpleStringProperty(String.valueOf(c.getValue().getId())));
        ticketNumberCol.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getTicketNumber()));
        ticketClientCol.setCellValueFactory(c -> new SimpleStringProperty(
                c.getValue().getClient() != null ? c.getValue().getClient().getName() : "—"));
        ticketShowCol.setCellValueFactory(c   -> new SimpleStringProperty(
                c.getValue().getSession() != null && c.getValue().getSession().getShow() != null
                        ? c.getValue().getSession().getShow().getTitle() : "—"));
        ticketDateCol.setCellValueFactory(c   -> new SimpleStringProperty(
                c.getValue().getSession() != null && c.getValue().getSession().getDateTime() != null
                        ? c.getValue().getSession().getDateTime().format(FMT) : "—"));
        ticketStatusCol.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getStatus().getLabel()));
        ticketPriceCol.setCellValueFactory(c  -> new SimpleStringProperty(
                c.getValue().getPricePaid() + " €"));
    }

    @FXML public void loadTickets() {
        ticketTable.setItems(FXCollections.observableArrayList(
                ticketRepository.findAllWithDetails()));
    }

    @FXML public void validateTicket() {
        Ticket t = ticketTable.getSelectionModel().getSelectedItem();
        if (t == null) { alert(MSG_SELECT_TICKET); return; }
        ticketService.updateStatus(t.getId(), Ticket.TicketStatus.VALID);
        loadTickets();
    }

    @FXML public void cancelTicket() {
        Ticket t = ticketTable.getSelectionModel().getSelectedItem();
        if (t == null) { alert(MSG_SELECT_TICKET); return; }
        if (confirm("Annuler le billet " + t.getTicketNumber() + " ?")) {
            ticketService.updateStatus(t.getId(), Ticket.TicketStatus.CANCELLED);
            loadTickets();
        }
    }

    @FXML public void generatePdf() {
        Ticket t = ticketTable.getSelectionModel().getSelectedItem();
        if (t == null) { alert(MSG_SELECT_TICKET); return; }
        try {
            byte[] pdf = ticketService.generatePdf(t.getId());
            File f = new File(System.getProperty("user.home"), "billet_" + t.getTicketNumber() + ".pdf");
            try (FileOutputStream fos = new FileOutputStream(f)) {
                fos.write(pdf);
            }
            alert("PDF enregistré : " + f.getAbsolutePath());
        } catch (Exception e) {
            alert("Erreur PDF : " + e.getMessage());
        }
    }

    // ─── LIEUX ───────────────────────────────────────────────────────────────

    private void setupVenueTable() {
        venueIdCol.setCellValueFactory(c       -> new SimpleStringProperty(String.valueOf(c.getValue().getId())));
        venueNameCol.setCellValueFactory(c     -> new SimpleStringProperty(c.getValue().getName()));
        venueAddressCol.setCellValueFactory(c  -> new SimpleStringProperty(
                c.getValue().getAddress() != null ? c.getValue().getAddress() : "—"));
        venueCapacityCol.setCellValueFactory(c -> new SimpleStringProperty(
                c.getValue().getCapacity() != null ? String.valueOf(c.getValue().getCapacity()) : "—"));
    }

    @FXML public void loadVenues() {
        venueTable.setItems(FXCollections.observableArrayList(venueRepository.findAll()));
    }

    @FXML public void addVenue() {
        showVenueDialog(null).ifPresent(v -> { venueRepository.save(v); loadVenues(); });
    }

    @FXML public void editVenue() {
        Venue selected = venueTable.getSelectionModel().getSelectedItem();
        if (selected == null) { alert("Sélectionnez un lieu."); return; }
        showVenueDialog(selected).ifPresent(v -> { venueRepository.save(v); loadVenues(); });
    }

    @FXML public void deleteVenue() {
        Venue selected = venueTable.getSelectionModel().getSelectedItem();
        if (selected == null) { alert("Sélectionnez un lieu."); return; }
        if (confirm("Supprimer « " + selected.getName() + " » ?")) {
            venueRepository.deleteById(selected.getId());
            loadVenues();
        }
    }

    private Optional<Venue> showVenueDialog(Venue existing) {
        boolean isNew = (existing == null);
        Venue venue = isNew ? new Venue() : existing;

        Dialog<Venue> dlg = new Dialog<>();
        dlg.setTitle(isNew ? "Nouveau lieu" : "Modifier lieu");
        GridPane grid = new GridPane();
        grid.setHgap(10); grid.setVgap(10); grid.setPadding(new Insets(20));

        TextField nameF     = field(venue.getName());
        TextField addressF  = field(venue.getAddress());
        TextField capacityF = field(venue.getCapacity() != null ? String.valueOf(venue.getCapacity()) : "");

        grid.addRow(0, new Label("Nom *"),      nameF);
        grid.addRow(1, new Label("Adresse"),    addressF);
        grid.addRow(2, new Label("Capacité"),   capacityF);

        dlg.getDialogPane().setContent(grid);
        dlg.getDialogPane().getButtonTypes().addAll(ButtonType.OK, ButtonType.CANCEL);
        dlg.setResultConverter(btn -> {
            if (btn != ButtonType.OK) return null;
            if (nameF.getText().isBlank()) { alert("Le nom est obligatoire."); return null; }
            venue.setName(nameF.getText().trim());
            venue.setAddress(addressF.getText().trim());
            try { venue.setCapacity(Integer.parseInt(capacityF.getText().trim())); } catch (NumberFormatException e) { /* champ optionnel : valeur ignorée si non numérique */ }
            return venue;
        });

        return dlg.showAndWait();
    }

    // ─── Navigation ──────────────────────────────────────────────────────────

    @FXML public void handleLogout() {
        sessionContext.clear();
        try {
            TicNGoApp.navigateTo("/fxml/login.fxml", "Tic'n Go — Connexion", 460, 420, false);
        } catch (Exception e) {
            alert("Erreur lors de la déconnexion : " + e.getMessage());
        }
    }

    // ─── Utilitaires ─────────────────────────────────────────────────────────

    private TextField field(String value) {
        TextField tf = new TextField(value != null ? value : "");
        tf.setPrefWidth(280);
        return tf;
    }

    private void alert(String msg) {
        new Alert(Alert.AlertType.INFORMATION, msg, ButtonType.OK).showAndWait();
    }

    private boolean confirm(String msg) {
        return new Alert(Alert.AlertType.CONFIRMATION, msg, ButtonType.YES, ButtonType.NO)
                .showAndWait().orElse(ButtonType.NO) == ButtonType.YES;
    }
}
