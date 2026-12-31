package application;

import java.io.Serializable;

/** Une cliente de la boutique. */
public class Cliente implements Serializable {
    private static final long serialVersionUID = 1L;

    private String nom, prenom, telephone, cin;

    public Cliente(String nom, String prenom, String telephone, String cin) {
        modifier(nom, prenom, telephone, cin);
    }

    public void modifier(String nom, String prenom, String telephone, String cin) {
        this.nom = nom;
        this.prenom = prenom;
        this.telephone = telephone;
        this.cin = cin;
    }

    public String getNom() { return nom; }
    public String getPrenom() { return prenom; }
    public String getTelephone() { return telephone; }
    public String getCin() { return cin; }

    @Override
    public String toString() {
        return prenom + " " + nom + " - " + cin;
    }
}
