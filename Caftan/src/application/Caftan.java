package application;

import java.io.Serializable;

/** Un caftan du catalogue. */
public class Caftan implements Serializable {
    private static final long serialVersionUID = 1L;

    private final int id;
    private String nom, couleur, taille, detail;
    private double prix, caution;
    private boolean disponible = true;

    public Caftan(int id, String nom, String couleur, String taille,
                  double prix, double caution, String detail) {
        this.id = id;
        modifier(nom, couleur, taille, prix, caution, detail);
    }

    public void modifier(String nom, String couleur, String taille,
                         double prix, double caution, String detail) {
        this.nom = nom;
        this.couleur = couleur;
        this.taille = taille;
        this.prix = prix;
        this.caution = caution;
        this.detail = detail;
    }

    public int getId() { return id; }
    public String getNom() { return nom; }
    public String getCouleur() { return couleur; }
    public String getTaille() { return taille; }
    public String getDetail() { return detail; }
    public double getPrix() { return prix; }
    public double getCaution() { return caution; }
    public boolean isDisponible() { return disponible; }
    public void setDisponible(boolean disponible) { this.disponible = disponible; }
    public String getStatut() { return disponible ? "Disponible" : "En location"; }

    /** Texte affiché dans les listes déroulantes. */
    @Override
    public String toString() {
        return "#" + id + " " + nom + " (" + couleur + ", " + taille + ")";
    }
}
