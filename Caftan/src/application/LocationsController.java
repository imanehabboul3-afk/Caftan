package application;

import javafx.fxml.FXML;
import javafx.scene.control.*;

import java.time.LocalDate;

public class LocationsController {

    @FXML private ComboBox<Cliente> clienteBox;
    @FXML private ComboBox<Caftan> caftanBox;
    @FXML private DatePicker debutPicker, retourPicker;
    @FXML private Label totalLabel;
    @FXML private Button validerButton;
    @FXML private TableView<Location> table;
    @FXML private TableColumn<Location, String> colCliente, colCin, colCaftan, colDebut,
            colRetour, colTotal, colCaution, colStatut;

    private final DataService data = DataService.get();
    private Location enModification = null;

    @FXML
    private void initialize() {
        Outils.colonne(colCliente, l -> l.getCliente().getPrenom() + " " + l.getCliente().getNom());
        Outils.colonne(colCin, l -> l.getCliente().getCin());
        Outils.colonne(colCaftan, l -> l.getCaftan().getNom());
        Outils.colonne(colDebut, l -> Outils.date(l.getDebut()));
        Outils.colonne(colRetour, l -> Outils.date(l.getRetour()));
        Outils.colonne(colTotal, l -> Outils.dh(l.getTotal()));
        Outils.colonne(colCaution, l -> Outils.dh(l.getCaution()));
        Outils.colonne(colStatut, Location::getStatut);

        // Recalcule le total dès que le caftan ou une date change
        caftanBox.valueProperty().addListener((obs, avant, apres) -> calculer());
        debutPicker.valueProperty().addListener((obs, avant, apres) -> calculer());
        retourPicker.valueProperty().addListener((obs, avant, apres) -> calculer());

        rafraichir();
        vider();
    }

    private void rafraichir() {
        // Le tableau montre seulement les locations non terminées
        table.getItems().setAll(data.locations.stream().filter(l -> !l.isTerminee()).toList());
        table.refresh();
    }

    private void calculer() {
        Caftan c = caftanBox.getValue();
        LocalDate debut = debutPicker.getValue(), retour = retourPicker.getValue();
        if (c == null || debut == null || retour == null || retour.isBefore(debut)) {
            totalLabel.setText("Total : -   |   Caution : -");
        } else {
            totalLabel.setText("Total : " + Outils.dh(Location.calculerTotal(c, debut, retour))
                    + " DH   |   Caution : " + Outils.dh(c.getCaution()) + " DH");
        }
    }

    @FXML
    private void valider() {
        Cliente cliente = clienteBox.getValue();
        Caftan caftan = caftanBox.getValue();
        LocalDate debut = debutPicker.getValue(), retour = retourPicker.getValue();

        if (cliente == null || caftan == null || debut == null || retour == null) {
            Outils.erreur("Veuillez remplir tous les champs.");
            return;
        }
        if (retour.isBefore(debut)) {
            Outils.erreur("La date de retour doit être après la date de début.");
            return;
        }

        if (enModification == null) {
            data.locations.add(new Location(cliente, caftan, debut, retour));
        } else {
            enModification.getCaftan().setDisponible(true); // libère l'ancien caftan
            enModification.modifier(cliente, caftan, debut, retour);
        }
        caftan.setDisponible(false);
        data.sauvegarder();
        rafraichir();
        vider();
    }

    /** Retourne la ligne sélectionnée, ou affiche un message et retourne null. */
    private Location selection() {
        Location l = table.getSelectionModel().getSelectedItem();
        if (l == null) Outils.erreur("Sélectionnez d'abord une location.");
        return l;
    }

    @FXML
    private void modifier() {
        Location l = selection();
        if (l == null) return;
        vider();
        enModification = l;
        caftanBox.getItems().add(l.getCaftan()); // son caftan doit rester proposé
        clienteBox.setValue(l.getCliente());
        caftanBox.setValue(l.getCaftan());
        debutPicker.setValue(l.getDebut());
        retourPicker.setValue(l.getRetour());
        validerButton.setText("Enregistrer la modification");
    }

    /** La cliente rend le caftan : la location reste comptée dans le chiffre d'affaires. */
    @FXML
    private void retourner() {
        Location l = selection();
        if (l == null) return;
        l.terminer();
        l.getCaftan().setDisponible(true);
        data.sauvegarder();
        rafraichir();
        vider();
    }

    /** Supprimer = location saisie par erreur (elle disparaît aussi du chiffre d'affaires). */
    @FXML
    private void supprimer() {
        Location l = selection();
        if (l == null || !Outils.confirmer("Supprimer cette location ?")) return;
        data.locations.remove(l);
        l.getCaftan().setDisponible(true);
        data.sauvegarder();
        rafraichir();
        vider();
    }

    @FXML
    private void vider() {
        enModification = null;
        clienteBox.getItems().setAll(data.clientes);
        caftanBox.getItems().setAll(data.caftans.stream().filter(Caftan::isDisponible).toList());
        clienteBox.setValue(null);
        caftanBox.setValue(null);
        debutPicker.setValue(LocalDate.now());
        retourPicker.setValue(LocalDate.now().plusDays(1));
        validerButton.setText("Valider la location");
    }
}
