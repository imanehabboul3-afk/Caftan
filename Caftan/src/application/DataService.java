package application;


import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.sql.*;
import java.time.LocalDate;
import java.util.*;

/**
 * Garde les données en mémoire (listes) et les enregistre dans MySQL.
 * Au démarrage : on LIT les tables. Après chaque changement : on les RÉÉCRIT.
 * C'est simple, et suffisant pour une application utilisée sur un seul ordinateur.
 */
public class DataService {

    public final List<Utilisateur> utilisateurs = new ArrayList<>();
    public final List<Caftan> caftans = new ArrayList<>();
    public final List<Cliente> clientes = new ArrayList<>();
    public final List<Location> locations = new ArrayList<>();
    private int dernierId = 0;

    private static DataService instance;

    public static DataService get() {
        if (instance == null) {
            DataService d = new DataService();
            d.charger();
            instance = d; // seulement si la lecture a réussi
        }
        return instance;
    }

    // ---------------- LECTURE ----------------
    private void charger() {
        Map<Integer, Cliente> clientesParId = new HashMap<>();
        Map<Integer, Caftan> caftansParId = new HashMap<>();

        try (Connection cn = DBConnection.getConnection(); Statement st = cn.createStatement()) {
            try (ResultSet r = st.executeQuery("SELECT * FROM utilisateur")) {
                while (r.next()) {
                    utilisateurs.add(new Utilisateur(r.getString("nom"), r.getString("prenom"),
                            r.getString("email"), r.getString("mot_de_passe")));
                }
            }
            try (ResultSet r = st.executeQuery("SELECT * FROM cliente ORDER BY id")) {
                while (r.next()) {
                    Cliente c = new Cliente(r.getString("nom"), r.getString("prenom"),
                            r.getString("telephone"), r.getString("cin"));
                    clientesParId.put(r.getInt("id"), c);
                    if (r.getBoolean("actif")) clientes.add(c);
                }
            }
            try (ResultSet r = st.executeQuery("SELECT * FROM caftan ORDER BY id")) {
                while (r.next()) {
                    Caftan c = new Caftan(r.getInt("id"), r.getString("nom"), r.getString("couleur"),
                            r.getString("taille"), r.getDouble("prix"), r.getDouble("caution"),
                            r.getString("detail"));
                    c.setDisponible(r.getBoolean("disponible"));
                    caftansParId.put(c.getId(), c);
                    dernierId = Math.max(dernierId, c.getId());
                    if (r.getBoolean("actif")) caftans.add(c);
                }
            }
            try (ResultSet r = st.executeQuery("SELECT * FROM location ORDER BY id")) {
                while (r.next()) {
                    Location l = new Location(clientesParId.get(r.getInt("cliente_id")),
                            caftansParId.get(r.getInt("caftan_id")),
                            r.getObject("date_debut", LocalDate.class),
                            r.getObject("date_retour", LocalDate.class));
                    l.restaurer(r.getDouble("total"), r.getDouble("caution"), r.getBoolean("terminee"));
                    locations.add(l);
                }
            }
        } catch (SQLException e) {
            Outils.erreur("Connexion à la base impossible. MySQL est-il démarré ?\n" + e.getMessage());
            throw new IllegalStateException(e);
        }
    }

    // ---------------- ÉCRITURE ----------------
    public void sauvegarder() {
        try (Connection cn = DBConnection.getConnection()) {
            cn.setAutoCommit(false); // "transaction" : tout est enregistré, ou rien
            try (Statement st = cn.createStatement()) {
                st.executeUpdate("DELETE FROM location"); // en premier (clés étrangères)
                st.executeUpdate("DELETE FROM caftan");
                st.executeUpdate("DELETE FROM cliente");
                st.executeUpdate("DELETE FROM utilisateur");
            }

            for (Utilisateur u : utilisateurs) {
                inserer(cn, "INSERT INTO utilisateur (nom, prenom, email, mot_de_passe) VALUES (?,?,?,?)",
                        u.nom(), u.prenom(), u.email(), u.motDePasseHache());
            }

            // Les éléments actuels + ceux supprimés qui restent dans l'historique
            Set<Cliente> toutesClientes = new LinkedHashSet<>(clientes);
            Set<Caftan> tousCaftans = new LinkedHashSet<>(caftans);
            for (Location l : locations) {
                toutesClientes.add(l.getCliente());
                tousCaftans.add(l.getCaftan());
            }

            Map<Cliente, Integer> idClientes = new HashMap<>();
            for (Cliente c : toutesClientes) {
                int id = idClientes.size() + 1;
                idClientes.put(c, id);
                inserer(cn, "INSERT INTO cliente VALUES (?,?,?,?,?,?)",
                        id, c.getNom(), c.getPrenom(), c.getTelephone(), c.getCin(), clientes.contains(c));
            }
            for (Caftan c : tousCaftans) {
                inserer(cn, "INSERT INTO caftan VALUES (?,?,?,?,?,?,?,?,?)",
                        c.getId(), c.getNom(), c.getCouleur(), c.getTaille(), c.getPrix(),
                        c.getCaution(), c.getDetail(), c.isDisponible(), caftans.contains(c));
            }
            for (Location l : locations) {
                inserer(cn, "INSERT INTO location (cliente_id, caftan_id, date_debut, date_retour, "
                                + "total, caution, terminee) VALUES (?,?,?,?,?,?,?)",
                        idClientes.get(l.getCliente()), l.getCaftan().getId(), l.getDebut(),
                        l.getRetour(), l.getTotal(), l.getCaution(), l.isTerminee());
            }
            cn.commit(); // valide la transaction (sinon elle est annulée à la fermeture)
        } catch (SQLException e) {
            Outils.erreur("Enregistrement impossible : " + e.getMessage());
            throw new IllegalStateException(e);
        }
    }

    /** Exécute une requête INSERT : chaque "?" reçoit une valeur, dans l'ordre. */
    private void inserer(Connection cn, String sql, Object... valeurs) throws SQLException {
        try (PreparedStatement ps = cn.prepareStatement(sql)) {
            for (int i = 0; i < valeurs.length; i++) {
                ps.setObject(i + 1, valeurs[i]);
            }
            ps.executeUpdate();
        }
    }

    // ---------------- OUTILS (inchangés) ----------------
    public int nouvelId() {
        return ++dernierId;
    }

    public static String hacher(String motDePasse) {
        try {
            byte[] octets = MessageDigest.getInstance("SHA-256")
                    .digest(motDePasse.getBytes(StandardCharsets.UTF_8));
            return Base64.getEncoder().encodeToString(octets);
        } catch (NoSuchAlgorithmException e) {
            throw new IllegalStateException(e);
        }
    }

    public Optional<Utilisateur> trouverUtilisateur(String email) {
        return utilisateurs.stream().filter(u -> u.email().equalsIgnoreCase(email)).findFirst();
    }

    public boolean estEnLocation(Object clienteOuCaftan) {
        return locations.stream().anyMatch(l -> !l.isTerminee()
                && (l.getCliente() == clienteOuCaftan || l.getCaftan() == clienteOuCaftan));
    }
}
