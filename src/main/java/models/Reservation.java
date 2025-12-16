package models;

import java.io.Serializable;
import java.time.LocalDate;

public class Reservation implements Serializable {
    // IMPORTANT : Fixe la version pour éviter l'erreur RMI
    private static final long serialVersionUID = 1L;

    private int id;
    private int idClient;
    private int idChambre;
    private LocalDate dateDebut;
    private LocalDate dateFin;
    private String statut; // Nouveau champ

    public Reservation() {}

    // Constructeur COMPLET
    public Reservation(int id, int idClient, int idChambre,
                       LocalDate dateDebut, LocalDate dateFin, String statut) {
        this.id = id;
        this.idClient = idClient;
        this.idChambre = idChambre;
        this.dateDebut = dateDebut;
        this.dateFin = dateFin;
        this.statut = statut;
    }

    // Constructeur SIMPLIFIÉ (par défaut "En attente")
    public Reservation(int id, int idClient, int idChambre,
                       LocalDate dateDebut, LocalDate dateFin) {
        this(id, idClient, idChambre, dateDebut, dateFin, "En attente");
    }

    // Getters et Setters
    public int getId() { return id; }
    public void setId(int id) { this.id = id; }

    public int getIdClient() { return idClient; }
    public void setIdClient(int idClient) { this.idClient = idClient; }

    public int getIdChambre() { return idChambre; }
    public void setIdChambre(int idChambre) { this.idChambre = idChambre; }

    public LocalDate getDateDebut() { return dateDebut; }
    public void setDateDebut(LocalDate dateDebut) { this.dateDebut = dateDebut; }

    public LocalDate getDateFin() { return dateFin; }
    public void setDateFin(LocalDate dateFin) { this.dateFin = dateFin; }

    public String getStatut() { return statut; }
    public void setStatut(String statut) { this.statut = statut; }
}