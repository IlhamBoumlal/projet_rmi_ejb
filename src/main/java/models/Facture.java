package models;

import java.io.Serializable;
import java.time.LocalDate;

public class Facture implements Serializable {

    private static final long serialVersionUID = 1L;

    private int id;
    private int reservationId;
    private LocalDate dateFacture;

    // Nouveaux détails
    private String typeChambre;   // <--- AJOUTÉ : Pour afficher le nom de la chambre
    private int nombreJours;
    private double prixParNuit;
    private double montantTotal;
    private String statut;

    // Constructeur vide (Requis)
    public Facture() {
    }

    // --- CONSTRUCTEUR AJOUTÉ POUR CORRIGER VOTRE ERREUR ---
    // Correspond à : new Facture(refReservation, designationChambre, tarifUnitaire, nbJours, coutTotalLigne);
    public Facture(int reservationId, String typeChambre, double prixParNuit, long nombreJours, double montantTotal) {
        this.reservationId = reservationId;
        this.typeChambre = typeChambre;
        this.prixParNuit = prixParNuit;
        this.nombreJours = (int) nombreJours; // Conversion long -> int
        this.montantTotal = montantTotal;

        // Valeurs par défaut
        this.dateFacture = LocalDate.now();
        this.statut = "En attente";
    }
    // ------------------------------------------------------

    // Constructeur complet existant
    public Facture(int id, int reservationId, LocalDate dateFacture, int nombreJours, double prixParNuit, String statut) {
        this.id = id;
        this.reservationId = reservationId;
        this.dateFacture = dateFacture;
        this.nombreJours = nombreJours;
        this.prixParNuit = prixParNuit;
        this.statut = statut;
        this.montantTotal = nombreJours * prixParNuit;
    }

    // --- Getters et Setters ---

    public int getId() { return id; }
    public void setId(int id) { this.id = id; }

    public int getReservationId() { return reservationId; }
    public void setReservationId(int reservationId) { this.reservationId = reservationId; }

    public String getTypeChambre() { return typeChambre; } // <--- Getter ajouté
    public void setTypeChambre(String typeChambre) { this.typeChambre = typeChambre; } // <--- Setter ajouté

    public LocalDate getDateFacture() { return dateFacture; }
    public void setDateFacture(LocalDate dateFacture) { this.dateFacture = dateFacture; }

    public int getNombreJours() { return nombreJours; }
    public void setNombreJours(int nombreJours) {
        this.nombreJours = nombreJours;
        this.recalculerMontant();
    }

    public double getPrixParNuit() { return prixParNuit; }
    public void setPrixParNuit(double prixParNuit) {
        this.prixParNuit = prixParNuit;
        this.recalculerMontant();
    }

    public double getMontantTotal() { return montantTotal; }
    public void setMontantTotal(double montantTotal) { this.montantTotal = montantTotal; }

    public String getStatut() { return statut; }
    public void setStatut(String statut) { this.statut = statut; }

    private void recalculerMontant() {
        this.montantTotal = this.nombreJours * this.prixParNuit;
    }

    @Override
    public String toString() {
        return "Facture Res#" + reservationId + " (" + typeChambre + ") : " + montantTotal + " MAD";
    }
}