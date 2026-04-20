package com.ticngo.ticngo.javafx;

import com.ticngo.ticngo.entity.Admin;
import com.ticngo.ticngo.entity.Client;
import com.ticngo.ticngo.repository.AdminRepository;
import com.ticngo.ticngo.repository.ClientRepository;
import com.ticngo.ticngo.TicNGoApp;
import javafx.fxml.FXML;
import javafx.geometry.Insets;
import javafx.scene.control.*;
import javafx.scene.layout.GridPane;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

import java.util.Optional;

@Component
public class LoginController {

    @FXML private TextField     emailField;
    @FXML private PasswordField passwordField;
    @FXML private Label         errorLabel;

    @Autowired private AdminRepository  adminRepository;
    @Autowired private ClientRepository clientRepository;
    @Autowired private PasswordEncoder  passwordEncoder;
    @Autowired private SessionContext   sessionContext;

    @FXML
    public void initialize() {
        if (emailField    != null) emailField.clear();
        if (passwordField != null) passwordField.clear();
        hideError();
    }

    @FXML
    private void handleLogin() {
        String email    = emailField.getText().trim();
        String password = passwordField.getText();

        if (email.isBlank() || password.isBlank()) {
            showError("Veuillez remplir tous les champs.");
            return;
        }

        Optional<Admin> adminOpt = adminRepository.findByEmailIgnoreCase(email);
        if (adminOpt.isPresent()) {
            Admin admin = adminOpt.get();
            if (passwordEncoder.matches(password, admin.getPassword())) {
                sessionContext.setAdmin(admin);
                navigateToAdmin();
                return;
            } else {
                showError("Mot de passe incorrect.");
                return;
            }
        }

        Optional<Client> clientOpt = clientRepository.findByEmailIgnoreCase(email);
        if (clientOpt.isPresent()) {
            Client client = clientOpt.get();
            if (client.getPassword() == null || client.getPassword().isBlank()) {
                showError("Ce compte n'a pas de mot de passe. Contactez un administrateur.");
                return;
            }
            if (passwordEncoder.matches(password, client.getPassword())) {
                sessionContext.setClient(client);
                navigateToClient();
                return;
            } else {
                showError("Mot de passe incorrect.");
                return;
            }
        }

        showError("Aucun compte trouvé avec cet email.");
    }

    @FXML
    private void handleRegister() {
        Dialog<ButtonType> dlg = new Dialog<>();
        dlg.setTitle("Créer un compte client");
        dlg.setHeaderText("Inscription — Espace Client");

        TextField     nameField     = new TextField();
        TextField     regEmailField = new TextField();
        PasswordField passField     = new PasswordField();
        PasswordField confirmField  = new PasswordField();

        nameField.setPromptText("Jean Dupont");
        regEmailField.setPromptText("votre@email.fr");
        passField.setPromptText("••••••••");
        confirmField.setPromptText("••••••••");

        Label regErrorLabel = new Label();
        regErrorLabel.setStyle("-fx-text-fill: #dc3545; -fx-font-size: 12; -fx-wrap-text: true;");
        regErrorLabel.setVisible(false);
        regErrorLabel.setManaged(false);
        regErrorLabel.setMaxWidth(300);

        GridPane grid = new GridPane();
        grid.setHgap(10);
        grid.setVgap(12);
        grid.setPadding(new Insets(20));
        grid.add(new Label("Nom :"),              0, 0); grid.add(nameField,     1, 0);
        grid.add(new Label("Email :"),            0, 1); grid.add(regEmailField, 1, 1);
        grid.add(new Label("Mot de passe :"),     0, 2); grid.add(passField,     1, 2);
        grid.add(new Label("Confirmation :"),     0, 3); grid.add(confirmField,  1, 3);
        grid.add(regErrorLabel,                   0, 4, 2, 1);

        nameField.setPrefWidth(240);
        regEmailField.setPrefWidth(240);
        passField.setPrefWidth(240);
        confirmField.setPrefWidth(240);

        dlg.getDialogPane().setContent(grid);
        dlg.getDialogPane().getButtonTypes().addAll(ButtonType.OK, ButtonType.CANCEL);

        Button okBtn = (Button) dlg.getDialogPane().lookupButton(ButtonType.OK);
        okBtn.setText("S'inscrire");
        okBtn.addEventFilter(javafx.event.ActionEvent.ACTION, event -> {
            String name    = nameField.getText().trim();
            String email   = regEmailField.getText().trim();
            String pass    = passField.getText();
            String confirm = confirmField.getText();

            if (name.isBlank() || email.isBlank() || pass.isBlank() || confirm.isBlank()) {
                regErrorLabel.setText("Veuillez remplir tous les champs.");
                regErrorLabel.setVisible(true);
                regErrorLabel.setManaged(true);
                event.consume();
                return;
            }
            if (!pass.equals(confirm)) {
                regErrorLabel.setText("Les mots de passe ne correspondent pas.");
                regErrorLabel.setVisible(true);
                regErrorLabel.setManaged(true);
                event.consume();
                return;
            }
            if (pass.length() < 6) {
                regErrorLabel.setText("Le mot de passe doit contenir au moins 6 caractères.");
                regErrorLabel.setVisible(true);
                regErrorLabel.setManaged(true);
                event.consume();
                return;
            }
            if (clientRepository.findByEmailIgnoreCase(email).isPresent()
                    || adminRepository.findByEmailIgnoreCase(email).isPresent()) {
                regErrorLabel.setText("Cet email est déjà utilisé.");
                regErrorLabel.setVisible(true);
                regErrorLabel.setManaged(true);
                event.consume();
                return;
            }
        });

        dlg.showAndWait().ifPresent(btn -> {
            if (btn != ButtonType.OK) return;
            Client client = new Client();
            client.setName(nameField.getText().trim());
            client.setEmail(regEmailField.getText().trim());
            client.setPassword(passwordEncoder.encode(passField.getText()));
            clientRepository.save(client);

            new Alert(Alert.AlertType.INFORMATION,
                    "Compte créé avec succès ! Vous pouvez maintenant vous connecter.",
                    ButtonType.OK).showAndWait();

            emailField.setText(regEmailField.getText().trim());
            passwordField.clear();
        });
    }

    private void navigateToAdmin() {
        try {
            TicNGoApp.navigateTo("/fxml/admin/main.fxml",
                    "Tic'n Go — Administration", 1280, 800, true);
        } catch (Exception e) {
            showError("Erreur lors du chargement de l'interface : " + e.getMessage());
        }
    }

    private void navigateToClient() {
        try {
            TicNGoApp.navigateTo("/fxml/client/main.fxml",
                    "Tic'n Go — Espace Client", 1100, 720, true);
        } catch (Exception e) {
            showError("Erreur lors du chargement de l'interface : " + e.getMessage());
        }
    }

    private void showError(String msg) {
        errorLabel.setText(msg);
        errorLabel.setVisible(true);
        errorLabel.setManaged(true);
    }

    private void hideError() {
        errorLabel.setVisible(false);
        errorLabel.setManaged(false);
    }
}
