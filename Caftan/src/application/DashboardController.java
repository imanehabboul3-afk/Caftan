package application;

import javafx.fxml.FXML;
import javafx.scene.control.*;

import java.time.LocalDate;

public class DashboardController {

    @FXML private Label totalLabel, disponiblesLabel, loueesLabel, chiffreLabel;
    @FXML private TableView<Location> table;
    @FXML private TableColumn<Location, String> colCliente, colCaftan, colDate, colStatut, colTel;

    @FXML
    private void initialize() {
        DataService data = DataService.get();

        // Les 4 cartes
        long disponibles = data.caftans.stream().filter(Caftan::isDisponible).count();
        totalLabel.setText(String.valueOf(data.caftans.size()));
        disponiblesLabel.setText(String.valueOf(disponibles));
        loueesLabel.setText(String.valueOf(data.caftans.size() - disponibles));
        // Chiffre d'affaires = somme de toutes les locations (la caution n'est pas un revenu)
        chiffreLabel.setText(Outils.dh(data.locations.stream().mapToDouble(Location::getTotal).sum()));

        // Le tableau des retours prévus aujourd'hui
        Outils.colonne(colCliente, l -> l.getCliente().getPrenom() + " " + l.getCliente().getNom());
        Outils.colonne(colCaftan, l -> l.getCaftan().getNom());
        Outils.colonne(colDate, l -> Outils.date(l.getRetour()));
        Outils.colonne(colStatut, Location::getStatut);
        Outils.colonne(colTel, l -> l.getCliente().getTelephone());

        data.locations.stream()
                .filter(l -> !l.isTerminee() && l.getRetour().isEqual(LocalDate.now()))
                .forEach(table.getItems()::add);
    }
}
