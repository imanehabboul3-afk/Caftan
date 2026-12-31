package application;

import javafx.application.Application;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.stage.Stage;

import java.io.IOException;
import java.io.UncheckedIOException;

/** Point de départ de l'application. */
public class Main extends Application {

    private static Stage fenetre; // l'unique fenêtre de l'application

    @Override
    public void start(Stage stage) {
        fenetre = stage;
        fenetre.setTitle("CAFTAN ROYAL");
        fenetre.setMinWidth(1100);
        fenetre.setMinHeight(700);
        changerEcran("login.fxml");
        fenetre.show();
    }

    /**
     * Remplace tout l'écran par le fichier FXML demandé.
     * Retourne le contrôleur de ce nouvel écran (utile pour lui envoyer des données).
     */
    public static <T> T changerEcran(String fichier) {
        try {
            FXMLLoader loader = new FXMLLoader(Main.class.getResource(fichier));
            Parent racine = loader.load();
            if (fenetre.getScene() == null) {
                Scene scene = new Scene(racine, 1180, 740);
                scene.getStylesheets().add(Main.class.getResource("styles.css").toExternalForm());
                fenetre.setScene(scene);
            } else {
                fenetre.getScene().setRoot(racine); // on garde la taille de la fenêtre
            }
            return loader.getController();
        } catch (IOException e) {
            throw new UncheckedIOException("Impossible de charger " + fichier, e);
        }
    }

    public static void main(String[] args) {
        launch(args);
    }
}
