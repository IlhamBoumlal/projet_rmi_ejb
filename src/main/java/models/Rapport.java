package models;

import java.io.Serializable;

public class Rapport implements Serializable {
    private static final long serialVersionUID = 1L;

    private int nombreClients;
    private int nombreEmployes;
    private int nombreChambres;
    private int chambresDisponibles;
    private int nombreReservationsDernierMois;
    private int nombreTotalReservations;

    // CORRECTION ICI : Type Reservation au lieu de LocalDate
    private Reservation derniereReservation;

    public Rapport() {}

    // Getters et Setters
    public int getNombreClients() { return nombreClients; }
    public void setNombreClients(int nombreClients) { this.nombreClients = nombreClients; }

    public int getNombreEmployes() { return nombreEmployes; }
    public void setNombreEmployes(int nombreEmployes) { this.nombreEmployes = nombreEmployes; }

    public int getNombreChambres() { return nombreChambres; }
    public void setNombreChambres(int nombreChambres) { this.nombreChambres = nombreChambres; }

    public int getChambresDisponibles() { return chambresDisponibles; }
    public void setChambresDisponibles(int chambresDisponibles) { this.chambresDisponibles = chambresDisponibles; }

    public int getNombreReservationsDernierMois() { return nombreReservationsDernierMois; }
    public void setNombreReservationsDernierMois(int nombreReservationsDernierMois) { this.nombreReservationsDernierMois = nombreReservationsDernierMois; }

    public int getNombreTotalReservations() { return nombreTotalReservations; }
    public void setNombreTotalReservations(int nombreTotalReservations) { this.nombreTotalReservations = nombreTotalReservations; }

    // Getters et Setters pour la correction
    public Reservation getDerniereReservation() { return derniereReservation; }
    public void setDerniereReservation(Reservation derniereReservation) { this.derniereReservation = derniereReservation; }
}