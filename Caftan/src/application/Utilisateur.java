package application;

import java.io.Serializable;

/**
 * Un compte de connexion. Un "record" est une classe très courte :
 * Java crée tout seul le constructeur et les méthodes nom(), prenom(), etc.
 * "Serializable" signifie que l'objet peut être enregistré dans un fichier.
 */
public record Utilisateur(String nom, String prenom, String email, String motDePasseHache)
        implements Serializable {
}
