package application;

import javafx.fxml.FXML;
import javafx.scene.control.*;

public class RegisterController {

    @FXML private TextField nomField, prenomField, emailField;
    @FXML private PasswordField motDePasseField;
    @FXML private Label messageLabel;

    @FXML
    private void creerCompte() {
        String nom = nomField.getText().trim();
        String prenom = prenomField.getText().trim();
        String email = emailField.getText().trim().toLowerCase();
        String mdp = motDePasseField.getText();
        DataService data = DataService.get();

        // Vérifications : on s'arrête à la première erreur
        if (nom.isEmpty() || prenom.isEmpty() || email.isEmpty() || mdp.isEmpty()) {
            messageLabel.setText("Tous les champs sont obligatoires.");
        } else if (!email.matches("[a-z0-9._+-]+@gmail\\.com")) {
            messageLabel.setText("Utilisez une adresse Gmail (exemple@gmail.com).");
        } else if (mdp.length() < 6) {
            messageLabel.setText("Mot de passe : 6 caractères minimum.");
        } else if (data.trouverUtilisateur(email).isPresent()) {
            messageLabel.setText("Un compte existe déjà avec cet email.");
        } else {
            data.utilisateurs.add(new Utilisateur(nom, prenom, email, DataService.hacher(mdp)));
            data.sauvegarder();
            // Retour à la connexion, avec les champs déjà remplis
            LoginController login = Main.changerEcran("login.fxml");
            login.preremplir(email, mdp);
        }
    }

    @FXML
    private void retour() {
        Main.changerEcran("login.fxml");
    }
}
