package application;

import javafx.beans.property.SimpleStringProperty;
import javafx.scene.control.*;

import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.function.Function;

/** Petites méthodes réutilisées par plusieurs écrans (pour éviter de recopier le code). */
public class Outils {

    private static final DateTimeFormatter FORMAT = DateTimeFormatter.ofPattern("dd/MM/yyyy");

    /** Dit à une colonne du TableView quelle valeur afficher pour chaque ligne. */
    public static <T> void colonne(TableColumn<T, String> col, Function<T, Object> valeur) {
        col.setCellValueFactory(cellule ->
                new SimpleStringProperty(String.valueOf(valeur.apply(cellule.getValue()))));
    }

    public static String date(LocalDate d) {
        return d.format(FORMAT);
    }

    public static String dh(double montant) {
        return String.format("%.2f", montant);
    }

    public static void erreur(String message) {
        new Alert(Alert.AlertType.WARNING, message).showAndWait();
    }

    /** Affiche une question ; retourne true si l'utilisatrice clique sur OK. */
    public static boolean confirmer(String question) {
        return new Alert(Alert.AlertType.CONFIRMATION, question)
                .showAndWait().filter(b -> b == ButtonType.OK).isPresent();
    }
}
