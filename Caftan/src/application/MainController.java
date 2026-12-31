package application;

import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.control.Label;
import javafx.scene.layout.BorderPane;

import java.io.IOException;
import java.io.UncheckedIOException;

/** Le menu de gauche. Les pages s'affichent au centre du BorderPane. */
public class MainController {

    @FXML private BorderPane racine;
    @FXML private Label bonjourLabel;

    /** initialize() est appelée automatiquement après le chargement du FXML. */
    @FXML
    private void initialize() {
        tableauDeBord();
    }

    public void setPrenom(String prenom) {
        bonjourLabel.setText("Bonjour, " + prenom);
    }

    private void afficher(String fichier) {
        try {
            racine.setCenter(FXMLLoader.load(Main.class.getResource(fichier)));
        } catch (IOException e) {
            throw new UncheckedIOException(e);
        }
    }

    @FXML private void tableauDeBord() { afficher("dashboard.fxml"); }
    @FXML private void caftans() { afficher("caftans.fxml"); }
    @FXML private void clientes() { afficher("clientes.fxml"); }
    @FXML private void locations() { afficher("locations.fxml"); }
    @FXML private void deconnexion() { Main.changerEcran("login.fxml"); }
}
