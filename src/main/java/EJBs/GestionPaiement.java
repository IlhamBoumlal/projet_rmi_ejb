package EJBs;

import models.Facture;
import serveur.DBConnection;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.time.LocalDate;
import java.time.temporal.ChronoUnit;
import java.util.ArrayList;
import java.util.List;

public class GestionPaiement implements IGestionPaiement{
    @Override
    public double calculerMontantGlobal(int idClient) {
        Connection conn = null;
        PreparedStatement ps = null;
        ResultSet rs = null;

        double montantTotal = 0.0;

        try {
            // Récupération de la connexion
            conn = DBConnection.getConnection();

            if (conn == null) {
                System.err.println("Erreur: Connexion BDD introuvable.");
                return 0.0;
            }

            // Requête pour récupérer les montants des réservations confirmées
            String requete = "SELECT c.prix, r.date_debut, r.date_fin " +
                    "FROM reservations r " +
                    "INNER JOIN chambres c ON r.chambre_id = c.num_chambre " +
                    "WHERE r.client_id = ? AND r.statut = 'confirmée'";

            ps = conn.prepareStatement(requete);
            ps.setInt(1, idClient);

            rs = ps.executeQuery();

            while (rs.next()) {
                double tarifNuitee = rs.getDouble("prix");
                LocalDate debut = rs.getDate("date_debut").toLocalDate();
                LocalDate fin = rs.getDate("date_fin").toLocalDate();

                // Calcul de la durée du séjour
                long dureeSejour = ChronoUnit.DAYS.between(debut, fin);

                // Gestion du cas où début == fin (minimum 1 jour facturé)
                if (dureeSejour <= 0) {
                    dureeSejour = 1;
                }

                montantTotal += (dureeSejour * tarifNuitee);
            }

        } catch (SQLException ex) {
            ex.printStackTrace();
        } finally {
            fermerRessources(rs, ps, conn);
        }

        return montantTotal;
    }

    @Override
    public List<Facture> recupererDetailsFacture(int idClient) {
        Connection conn = null;
        PreparedStatement ps = null;
        ResultSet rs = null;

        List<Facture> listeDetails = new ArrayList<>();

        try {
            conn = DBConnection.getConnection();

            if (conn == null) {
                return listeDetails;
            }

            String requete = "SELECT r.id, c.type_chambre, c.prix, r.date_debut, r.date_fin " +
                    "FROM reservations r " +
                    "JOIN chambres c ON r.chambre_id = c.num_chambre " +
                    "WHERE r.client_id = ? AND r.statut = 'confirmée'";

            ps = conn.prepareStatement(requete);
            ps.setInt(1, idClient);

            rs = ps.executeQuery();

            while (rs.next()) {
                int refReservation = rs.getInt("id");
                String designationChambre = rs.getString("type_chambre");
                double tarifUnitaire = rs.getDouble("prix");
                LocalDate dateArrivee = rs.getDate("date_debut").toLocalDate();
                LocalDate dateDepart = rs.getDate("date_fin").toLocalDate();

                long nbJours = ChronoUnit.DAYS.between(dateArrivee, dateDepart);
                if (nbJours <= 0) nbJours = 1;

                double coutTotalLigne = nbJours * tarifUnitaire;

                Facture detail = new Facture(refReservation, designationChambre, tarifUnitaire, nbJours, coutTotalLigne);
                listeDetails.add(detail);
            }

        } catch (SQLException ex) {
            ex.printStackTrace();
        } finally {
            fermerRessources(rs, ps, conn);
        }

        return listeDetails;
    }

    @Override
    public boolean validerReglement(int idReservation) {
        String sqlUpdate = "UPDATE reservations SET statut = 'payé' WHERE id = ?";

        try (Connection connexion = DBConnection.getConnection();
             PreparedStatement statement = connexion.prepareStatement(sqlUpdate)) {

            statement.setInt(1, idReservation);
            int lignesModifiees = statement.executeUpdate();

            return lignesModifiees > 0;

        } catch (SQLException e) {
            System.err.println("Erreur lors du paiement : " + e.getMessage());
            return false;
        }
    }

    // Méthode utilitaire pour éviter la répétition du bloc finally
    private void fermerRessources(ResultSet rs, PreparedStatement ps, Connection conn) {
        try {
            if (rs != null) rs.close();
            if (ps != null) ps.close();
            if (conn != null) conn.close();
        } catch (SQLException e) {
            System.err.println("Erreur fermeture ressources: " + e.getMessage());
        }
    }
}
