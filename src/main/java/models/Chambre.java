package models;

import java.io.Serializable;

////Les modèles doivent implémenter Serializable pour fonctionner avec RMI
public class Chambre implements Serializable {
    private int id;
    private String type; // simple, double, suite
    private double prix;
    private boolean disponible;

    public Chambre() {}

    public Chambre(int id, String type, double prix, boolean disponible) {
        this.id = id;
        this.type = type;
        this.prix = prix;
        this.disponible = disponible;
    }

    public int getId() { return id; }
    public void setId(int id) { this.id = id; }

    public String getType() { return type; }
    public void setType(String type) { this.type = type; }

    public double getPrix() { return prix; }
    public void setPrix(double prix) { this.prix = prix; }

    public boolean isDisponible() { return disponible; }
    public void setDisponible(boolean disponible) { this.disponible = disponible; }

}
