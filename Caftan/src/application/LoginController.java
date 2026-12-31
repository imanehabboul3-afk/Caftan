package application;

import javafx.fxml.FXML;
import javafx.scene.control.*;

public class LoginController {

    // @FXML relie ces variables aux composants qui ont le même fx:id dans login.fxml
    @FXML private TextField emailField;
    @FXML private PasswordField motDePasseField;
    @FXML private Label messageLabel;

    /** Appelée par l'écran d'inscription pour remplir les deux champs. */
    public void preremplir(String email, String motDePasse) {
        emailField.setText(email);
        motDePasseField.setText(motDePasse);
        messageLabel.setStyle("-fx-text-fill: green;");
        messageLabel.setText("Compte créé ! Cliquez sur « Se connecter ».");
    }

    /** Clic sur « Se connecter » (onAction="#seConnecter" dans le FXML). */
    @FXML
    private void seConnecter() {
        String email = emailField.getText().trim();
        String mdp = motDePasseField.getText();
        messageLabel.setStyle("");

        if (email.isEmpty() || mdp.isEmpty()) {
            messageLabel.setText("Veuillez remplir les deux champs.");
            return;
        }
        Utilisateur u = DataService.get().trouverUtilisateur(email).orElse(null);
        if (u == null || !u.motDePasseHache().equals(DataService.hacher(mdp))) {
            messageLabel.setText("Email ou mot de passe incorrect.");
            return;
        }
        MainController principal = Main.changerEcran("main.fxml");
        principal.setPrenom(u.prenom());
    }

    @FXML
    private void allerInscription() {
        Main.changerEcran("register.fxml");
    }
}
