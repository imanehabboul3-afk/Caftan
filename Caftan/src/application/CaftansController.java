package application;

import javafx.fxml.FXML;
import javafx.scene.control.*;

public class CaftansController {

    @FXML private TextField nomField, couleurField, prixField, cautionField, detailField;
    @FXML private ComboBox<String> tailleBox;
    @FXML private Button validerButton;
    @FXML private TableView<Caftan> table;
    @FXML private TableColumn<Caftan, String> colId, colNom, colCouleur, colTaille,
            colPrix, colCaution, colDetail, colStatut;

    private final DataService data = DataService.get();
    private Caftan enModification = null; // null = on ajoute un nouveau caftan

    @FXML
    private void initialize() {
        tailleBox.getItems().addAll("S", "M", "L", "XL");

        // Une ligne par colonne : quelle information afficher
        Outils.colonne(colId, Caftan::getId);
        Outils.colonne(colNom, Caftan::getNom);
        Outils.colonne(colCouleur, Caftan::getCouleur);
        Outils.colonne(colTaille, Caftan::getTaille);
        Outils.colonne(colPrix, c -> Outils.dh(c.getPrix()));
        Outils.colonne(colCaution, c -> Outils.dh(c.getCaution()));
        Outils.colonne(colDetail, Caftan::getDetail);
        Outils.colonne(colStatut, Caftan::getStatut);
        rafraichir();
    }

    private void rafraichir() {
        table.getItems().setAll(data.caftans);
        table.refresh();
    }

    /** Bouton « Ajouter caftan » (ou « Enregistrer » en mode modification). */
    @FXML
    private void valider() {
        String nom = nomField.getText().trim();
        String couleur = couleurField.getText().trim();
        String detail = detailField.getText().trim();
        String taille = tailleBox.getValue();
        if (nom.isEmpty() || couleur.isEmpty() || detail.isEmpty() || taille == null) {
            Outils.erreur("Veuillez remplir tous les champs.");
            return;
        }
        double prix, caution;
        try {
            prix = Double.parseDouble(prixField.getText().trim().replace(',', '.'));
            caution = Double.parseDouble(cautionField.getText().trim().replace(',', '.'));
        } catch (NumberFormatException e) {
            Outils.erreur("Le prix et la caution doivent être des nombres.");
            return;
        }
        if (!Double.isFinite(prix) || !Double.isFinite(caution) || prix <= 0 || caution < 0) {
            Outils.erreur("Prix ou caution invalide.");
            return;
        }

        if (enModification == null) {
            data.caftans.add(new Caftan(data.nouvelId(), nom, couleur, taille, prix, caution, detail));
        } else {
            enModification.modifier(nom, couleur, taille, prix, caution, detail);
        }
        data.sauvegarder();
        rafraichir();
        vider(); // les champs sont prêts pour une nouvelle saisie
    }

    /** Bouton « Modifier » : copie la ligne sélectionnée dans le formulaire. */
    @FXML
    private void modifier() {
        Caftan c = table.getSelectionModel().getSelectedItem();
        if (c == null) {
            Outils.erreur("Sélectionnez d'abord un caftan dans le tableau.");
            return;
        }
        enModification = c;
        nomField.setText(c.getNom());
        couleurField.setText(c.getCouleur());
        tailleBox.setValue(c.getTaille());
        prixField.setText(String.valueOf(c.getPrix()));
        cautionField.setText(String.valueOf(c.getCaution()));
        detailField.setText(c.getDetail());
        validerButton.setText("Enregistrer la modification");
    }

    @FXML
    private void supprimer() {
        Caftan c = table.getSelectionModel().getSelectedItem();
        if (c == null) {
            Outils.erreur("Sélectionnez d'abord un caftan dans le tableau.");
        } else if (data.estEnLocation(c)) {
            Outils.erreur("Impossible : ce caftan est en location.");
        } else if (Outils.confirmer("Supprimer " + c.getNom() + " ?")) {
            data.caftans.remove(c);
            data.sauvegarder();
            rafraichir();
            vider();
        }
    }

    @FXML
    private void vider() {
        enModification = null;
        for (TextField champ : new TextField[]{nomField, couleurField, prixField, cautionField, detailField}) {
            champ.clear();
        }
        tailleBox.setValue(null);
        validerButton.setText("Ajouter caftan");
    }
}
