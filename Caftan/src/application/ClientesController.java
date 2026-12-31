package application;

import javafx.fxml.FXML;
import javafx.scene.control.*;

public class ClientesController {

    @FXML private TextField nomField, prenomField, telField, cinField;
    @FXML private Button validerButton;
    @FXML private TableView<Cliente> table;
    @FXML private TableColumn<Cliente, String> colNom, colPrenom, colTel, colCin;

    private final DataService data = DataService.get();
    private Cliente enModification = null;

    @FXML
    private void initialize() {
        Outils.colonne(colNom, Cliente::getNom);
        Outils.colonne(colPrenom, Cliente::getPrenom);
        Outils.colonne(colTel, Cliente::getTelephone);
        Outils.colonne(colCin, Cliente::getCin);
        rafraichir();
    }

    private void rafraichir() {
        table.getItems().setAll(data.clientes);
        table.refresh();
    }

    @FXML
    private void valider() {
        String nom = nomField.getText().trim();
        String prenom = prenomField.getText().trim();
        String tel = telField.getText().replace(" ", "");
        String cin = cinField.getText().trim().toUpperCase();

        if (nom.isEmpty() || prenom.isEmpty() || tel.isEmpty() || cin.isEmpty()) {
            Outils.erreur("Veuillez remplir tous les champs.");
            return;
        }
        if (!tel.matches("(\\+212|0)[5-7]\\d{8}")) {
            Outils.erreur("Téléphone invalide (exemple : 0612345678).");
            return;
        }
        if (!cin.matches("[A-Z]{1,2}\\d{3,7}")) {
            Outils.erreur("CIN invalide (exemple : AB123456).");
            return;
        }
        // Deux clientes ne peuvent pas avoir le même CIN
        if (data.clientes.stream().anyMatch(c -> c != enModification && c.getCin().equals(cin))) {
            Outils.erreur("Ce CIN existe déjà.");
            return;
        }

        if (enModification == null) {
            data.clientes.add(new Cliente(nom, prenom, tel, cin));
        } else {
            enModification.modifier(nom, prenom, tel, cin);
        }
        data.sauvegarder();
        rafraichir();
        vider();
    }

    @FXML
    private void modifier() {
        Cliente c = table.getSelectionModel().getSelectedItem();
        if (c == null) {
            Outils.erreur("Sélectionnez d'abord une cliente.");
            return;
        }
        enModification = c;
        nomField.setText(c.getNom());
        prenomField.setText(c.getPrenom());
        telField.setText(c.getTelephone());
        cinField.setText(c.getCin());
        validerButton.setText("Enregistrer la modification");
    }

    @FXML
    private void supprimer() {
        Cliente c = table.getSelectionModel().getSelectedItem();
        if (c == null) {
            Outils.erreur("Sélectionnez d'abord une cliente.");
        } else if (data.estEnLocation(c)) {
            Outils.erreur("Impossible : cette cliente a une location en cours.");
        } else if (Outils.confirmer("Supprimer " + c + " ?")) {
            data.clientes.remove(c);
            data.sauvegarder();
            rafraichir();
            vider();
        }
    }

    @FXML
    private void vider() {
        enModification = null;
        nomField.clear();
        prenomField.clear();
        telField.clear();
        cinField.clear();
        validerButton.setText("Ajouter cliente");
    }
}
