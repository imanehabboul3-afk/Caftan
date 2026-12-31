package application;

import java.io.Serializable;
import java.time.LocalDate;
import java.time.temporal.ChronoUnit;

/** Une location : une cliente loue un caftan entre deux dates. */
public class Location implements Serializable {
    private static final long serialVersionUID = 1L;

    private Cliente cliente;
    private Caftan caftan;
    private LocalDate debut, retour;
    private double total, caution;
    private boolean terminee = false;

    public Location(Cliente cliente, Caftan caftan, LocalDate debut, LocalDate retour) {
        modifier(cliente, caftan, debut, retour);
    }

    public void modifier(Cliente cliente, Caftan caftan, LocalDate debut, LocalDate retour) {
        this.cliente = cliente;
        this.caftan = caftan;
        this.debut = debut;
        this.retour = retour;
        this.total = calculerTotal(caftan, debut, retour);
        this.caution = caftan.getCaution();
    }

    /** Total = prix par jour x nombre de jours (au minimum 1 jour). */
    public static double calculerTotal(Caftan c, LocalDate debut, LocalDate retour) {
        long jours = Math.max(1, ChronoUnit.DAYS.between(debut, retour));
        return jours * c.getPrix();
    }

    public void restaurer(double total, double caution, boolean terminee) {
        this.total = total;
        this.caution = caution;
        this.terminee = terminee;
    }

    public Cliente getCliente() { return cliente; }
    public Caftan getCaftan() { return caftan; }
    public LocalDate getDebut() { return debut; }
    public LocalDate getRetour() { return retour; }
    public double getTotal() { return total; }
    public double getCaution() { return caution; }
    public boolean isTerminee() { return terminee; }
    public void terminer() { terminee = true; }

    public String getStatut() {
        LocalDate aujourdhui = LocalDate.now();
        if (retour.isBefore(aujourdhui)) return "En retard";
        if (retour.isEqual(aujourdhui)) return "À rendre aujourd'hui";
        return "En cours";
    }
}
