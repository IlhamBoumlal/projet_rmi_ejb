package EJBs;

import jakarta.ejb.Remote;
import models.Facture;

import java.util.List;

@Remote
public interface IGestionPaiement {
    // Calcule la somme totale due par le client
    public double calculerMontantGlobal(int idClient);

    // Récupère la liste détaillée des factures pour affichage
    public List<Facture> recupererDetailsFacture(int idClient);

    // Met à jour le statut de la réservation une fois payée
    public boolean validerReglement(int idReservation);
}
