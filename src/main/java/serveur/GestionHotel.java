package serveur;

import models.*;
import java.io.Serializable;
import java.rmi.RemoteException;
import java.rmi.server.UnicastRemoteObject;
import java.sql.*;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

public class GestionHotel extends UnicastRemoteObject implements IGestionHotel, Serializable {

    private static final long serialVersionUID = 1L;
    private Connection conn;

    public GestionHotel() throws RemoteException {
        super();
        try {
            this.conn = DBConnection.getConnection();

            if (this.conn == null) {
                throw new RemoteException("Échec connexion BD: connexion NULL");
            }

            if (this.conn.isClosed()) {
                throw new RemoteException("Connexion BD fermée immédiatement après création");
            }

            System.out.println("✅ Connexion BD établie avec succès");

            // Test de la connexion
            try (Statement stmt = this.conn.createStatement()) {
                ResultSet rs = stmt.executeQuery("SELECT 1");
                if (rs.next()) {
                    System.out.println("✅ Test connexion BD réussi");
                }
            }

        } catch (SQLException e) {
            System.err.println("❌ ERREUR FATALE connexion BD:");
            e.printStackTrace();
            throw new RemoteException("Impossible d'initialiser la connexion BD", e);
        }
    }

    private void checkConnection() {
        try {
            if (this.conn == null || this.conn.isClosed()) {
                System.out.println("Tentative de reconnexion...");
                this.conn = DBConnection.getConnection();
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    // ======================== Client =================================
    @Override
    public synchronized List<Client> rechercherClientsParNom(String motCle) throws RemoteException {
        checkConnection();
        List<Client> clients = new ArrayList<>();
        String sql = "SELECT * FROM clients WHERE nom LIKE ? OR prenom LIKE ?";

        try (PreparedStatement ps = this.conn.prepareStatement(sql)) {
            String searchPattern = "%" + motCle + "%";
            ps.setString(1, searchPattern);
            ps.setString(2, searchPattern);
            ResultSet rs = ps.executeQuery();

            while (rs.next()) {
                Client c = new Client();
                c.setId(rs.getInt("id"));
                c.setNom(rs.getString("nom"));
                c.setPrenom(rs.getString("prenom"));
                c.setEmail(rs.getString("email"));
                c.setTelephone(rs.getString("telephone"));
                c.setPassword(rs.getString("password"));
                clients.add(c);
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
        return clients;
    }

    @Override
    public synchronized List<Client> listerClients() {
        checkConnection();
        List<Client> clients = new ArrayList<>();
        String sql = "SELECT * FROM clients";

        try (Statement st = this.conn.createStatement();
             ResultSet rs = st.executeQuery(sql)) {
            while (rs.next()) {
                Client c = new Client();
                c.setId(rs.getInt("id"));
                c.setNom(rs.getString("nom"));
                c.setPrenom(rs.getString("prenom"));
                c.setEmail(rs.getString("email"));
                c.setTelephone(rs.getString("telephone"));
                c.setPassword(rs.getString("password"));
                clients.add(c);
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
        return clients;
    }

    @Override
    public synchronized void ajouterClient(Client client) {
        checkConnection();
        String sql = "INSERT INTO clients(nom, prenom, email, telephone, password) VALUES(?, ?, ?, ?, ?)";
        try (PreparedStatement ps = this.conn.prepareStatement(sql)) {
            ps.setString(1, client.getNom());
            ps.setString(2, client.getPrenom());
            ps.setString(3, client.getEmail());
            ps.setString(4, client.getTelephone());
            ps.setString(5, client.getPassword());
            ps.executeUpdate();
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    @Override
    public synchronized boolean modifierClient(Client client) {
        checkConnection();
        String sql = "UPDATE clients SET nom=?, prenom=?, email=?, telephone=?, password=? WHERE id=?";
        try (PreparedStatement ps = this.conn.prepareStatement(sql)) {
            ps.setString(1, client.getNom());
            ps.setString(2, client.getPrenom());
            ps.setString(3, client.getEmail());
            ps.setString(4, client.getTelephone());
            ps.setString(5, client.getPassword());
            ps.setInt(6, client.getId());
            return ps.executeUpdate() > 0;
        } catch (Exception e) {
            e.printStackTrace();
        }
        return false;
    }

    @Override
    public synchronized Client rechercherClient(int id) {
        checkConnection();
        String sql = "SELECT * FROM clients WHERE id = ?";
        try (PreparedStatement ps = this.conn.prepareStatement(sql)) {
            ps.setInt(1, id);
            ResultSet rs = ps.executeQuery();
            if (rs.next()) {
                Client c = new Client();
                c.setId(rs.getInt("id"));
                c.setNom(rs.getString("nom"));
                c.setPrenom(rs.getString("prenom"));
                c.setEmail(rs.getString("email"));
                c.setTelephone(rs.getString("telephone"));
                c.setPassword(rs.getString("password"));
                return c;
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
        return null;
    }

    @Override
    public synchronized boolean supprimerClient(int id) {
        checkConnection();
        String sql = "DELETE FROM clients WHERE id = ?";
        try (PreparedStatement ps = this.conn.prepareStatement(sql)) {
            ps.setInt(1, id);
            return ps.executeUpdate() > 0;
        } catch (Exception e) {
            e.printStackTrace();
        }
        return false;
    }

    // ================== Chambres =======================================



    // ================== Chambres =======================================



    @Override
    public synchronized List<Chambre> listerChambres() throws RemoteException {
        System.out.println("\n========== DÉBUT listerChambres() ==========");

        checkConnection();

        if (this.conn == null) {
            System.err.println("❌ ERREUR CRITIQUE : Connexion à la BD est NULL !");
            return new ArrayList<>();
        }

        try {
            if (this.conn.isClosed()) {
                System.err.println("❌ ERREUR : La connexion est fermée !");
                return new ArrayList<>();
            }
            System.out.println("✓ Connexion BD active");
        } catch (SQLException e) {
            System.err.println("❌ Erreur lors de la vérification de la connexion");
            e.printStackTrace();
            return new ArrayList<>();
        }

        List<Chambre> list = new ArrayList<>();

        // REQUÊTE ULTRA-SIMPLE : Juste récupérer les chambres avec leur statut physique
        // La vérification de disponibilité pour une période se fait dans verifierDisponibilite()
        String sql = "SELECT id, type, prix, disponible FROM chambre ORDER BY id";
        System.out.println("📝 Requête SQL : " + sql);

        PreparedStatement ps = null;
        ResultSet rs = null;

        try {
            ps = this.conn.prepareStatement(sql);
            System.out.println("✓ PreparedStatement créé");

            rs = ps.executeQuery();
            System.out.println("✓ Requête exécutée");

            int count = 0;
            while (rs.next()) {
                try {
                    int id = rs.getInt("id");
                    String type = rs.getString("type");
                    double prix = rs.getDouble("prix");
                    boolean disponible = rs.getBoolean("disponible");

                    // IMPORTANT : On retourne le statut PHYSIQUE de la chambre
                    // Pas la disponibilité pour une période spécifique
                    Chambre c = new Chambre(id, type, prix, disponible);
                    list.add(c);
                    count++;

                    System.out.println("  ✓ Chambre " + count + " : ID=" + id + ", Type=" + type +
                            ", Prix=" + prix + " DH, Physiquement disponible=" + disponible);

                } catch (Exception e) {
                    System.err.println("❌ Erreur lors de la lecture d'une ligne:");
                    e.printStackTrace();
                }
            }

            System.out.println("✅ TOTAL RÉCUPÉRÉ : " + count + " chambre(s)");

        } catch (SQLException e) {
            System.err.println("❌ ERREUR SQL dans listerChambres:");
            System.err.println("   Code erreur SQL: " + e.getErrorCode());
            System.err.println("   État SQL: " + e.getSQLState());
            System.err.println("   Message: " + e.getMessage());
            e.printStackTrace();

        } catch (Exception e) {
            System.err.println("❌ ERREUR GÉNÉRALE dans listerChambres:");
            e.printStackTrace();

        } finally {
            try {
                if (rs != null) {
                    rs.close();
                    System.out.println("✓ ResultSet fermé");
                }
            } catch (SQLException e) {
                System.err.println("⚠️ Erreur fermeture ResultSet: " + e.getMessage());
            }

            try {
                if (ps != null) {
                    ps.close();
                    System.out.println("✓ PreparedStatement fermé");
                }
            } catch (SQLException e) {
                System.err.println("⚠️ Erreur fermeture PreparedStatement: " + e.getMessage());
            }
        }

        System.out.println("========== FIN listerChambres() - Retour de " + list.size() + " chambres ==========\n");
        return list;
    }

    @Override
    public synchronized Chambre ajouterChambre(Chambre c) throws RemoteException {
        checkConnection();
        String sql = "INSERT INTO chambre(type, prix, disponible) VALUES (?, ?, ?)";

        try (PreparedStatement ps = this.conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            ps.setString(1, c.getType());
            ps.setDouble(2, c.getPrix());
            ps.setBoolean(3, c.isDisponible());

            int affectedRows = ps.executeUpdate();
            System.out.println("📝 Lignes insérées: " + affectedRows);

            if (affectedRows > 0) {
                ResultSet keys = ps.getGeneratedKeys();
                if (keys.next()) {
                    int generatedId = keys.getInt(1);
                    c.setId(generatedId);
                    System.out.println("✅ Chambre ajoutée avec ID: " + generatedId);
                }
            }

        } catch (Exception e) {
            System.err.println("❌ Erreur lors de l'ajout de la chambre:");
            e.printStackTrace();
        }

        return c;
    }

    @Override
    public synchronized boolean supprimerChambre(int id) throws RemoteException {
        checkConnection();

        // Vérifier d'abord s'il y a des réservations actives
        String checkSql = "SELECT COUNT(*) FROM reservation WHERE chambre_id = ? AND statut != 'Annulée'";
        try (PreparedStatement ps = this.conn.prepareStatement(checkSql)) {
            ps.setInt(1, id);
            ResultSet rs = ps.executeQuery();
            if (rs.next() && rs.getInt(1) > 0) {
                System.out.println("⚠️ Impossible de supprimer la chambre " + id + " : réservations actives");
                return false;
            }
        } catch (Exception e) {
            e.printStackTrace();
            return false;
        }

        // Supprimer la chambre
        String sql = "DELETE FROM chambre WHERE id = ?";
        try (PreparedStatement ps = this.conn.prepareStatement(sql)) {
            ps.setInt(1, id);
            boolean result = ps.executeUpdate() > 0;
            if (result) {
                System.out.println("✅ Chambre " + id + " supprimée");
            }
            return result;
        } catch (Exception e) {
            System.err.println("❌ Erreur lors de la suppression:");
            e.printStackTrace();
            return false;
        }
    }

    @Override
    public synchronized boolean modifierChambre(Chambre c) throws RemoteException {
        checkConnection();
        String sql = "UPDATE chambre SET type=?, prix=?, disponible=? WHERE id=?";

        try (PreparedStatement ps = this.conn.prepareStatement(sql)) {
            ps.setString(1, c.getType());
            ps.setDouble(2, c.getPrix());
            ps.setBoolean(3, c.isDisponible());
            ps.setInt(4, c.getId());

            boolean result = ps.executeUpdate() > 0;
            if (result) {
                System.out.println("✅ Chambre " + c.getId() + " modifiée");
            } else {
                System.out.println("⚠️ Aucune chambre modifiée avec l'ID " + c.getId());
            }
            return result;

        } catch (Exception e) {
            System.err.println("❌ Erreur lors de la modification:");
            e.printStackTrace();
            return false;
        }
    }

    @Override
    public synchronized Chambre findById(int id) throws RemoteException {
        checkConnection();
        String sql = "SELECT * FROM chambre WHERE id = ?";

        try (PreparedStatement ps = this.conn.prepareStatement(sql)) {
            ps.setInt(1, id);
            ResultSet rs = ps.executeQuery();

            if (rs.next()) {
                Chambre c = new Chambre(
                        rs.getInt("id"),
                        rs.getString("type"),
                        rs.getDouble("prix"),
                        rs.getBoolean("disponible")
                );
                System.out.println("✓ Chambre " + id + " trouvée");
                return c;
            } else {
                System.out.println("⚠️ Chambre " + id + " introuvable");
            }

        } catch (Exception e) {
            System.err.println("❌ Erreur dans findById:");
            e.printStackTrace();
        }

        return null;
    }
    // ========================= Reservation (MISE À JOUR IMPORTANTE) ================================


// ==================== MÉTHODE CORRIGÉE verifierDisponibilite() ====================

    @Override
    public boolean verifierDisponibilite(int idChambre, String dateDebutStr, String dateFinStr) throws RemoteException {
        System.out.println("\n========== VÉRIFICATION DISPONIBILITÉ ==========");
        System.out.println("Chambre ID: " + idChambre);
        System.out.println("Période demandée: " + dateDebutStr + " → " + dateFinStr);

        // 1. VÉRIFICATION CONNEXION
        if (this.conn == null) {
            System.err.println("❌ ERREUR CRITIQUE: Connexion BD NULL");
            throw new RemoteException("Connexion à la base de données non initialisée");
        }

        try {
            if (this.conn.isClosed()) {
                System.err.println("❌ Connexion fermée, tentative de reconnexion...");
                this.conn = DBConnection.getConnection();
                if (this.conn == null || this.conn.isClosed()) {
                    throw new RemoteException("Impossible de rétablir la connexion BD");
                }
            }

            // 2. CONVERSION DATES
            java.sql.Date dateDebut = java.sql.Date.valueOf(dateDebutStr);
            java.sql.Date dateFin = java.sql.Date.valueOf(dateFinStr);

            System.out.println("Dates converties: " + dateDebut + " → " + dateFin);

            // 3. REQUÊTE SQL CORRIGÉE
            // Détecte TOUS les chevauchements possibles:
            // - Réservation existante qui commence AVANT la fin demandée
            // - ET qui termine APRÈS le début demandé
            // On exclut aussi les réservations annulées
            String sql = """
            SELECT COUNT(*) FROM reservation
            WHERE chambre_id = ?
            AND statut != 'Annulée'
            AND date_debut < ?
            AND date_fin > ?
        """;

            System.out.println("📋 Exécution requête SQL...");

            try (PreparedStatement pst = conn.prepareStatement(sql)) {
                pst.setInt(1, idChambre);
                pst.setDate(2, dateFin);      // date_debut < dateFin demandée
                pst.setDate(3, dateDebut);    // date_fin > dateDebut demandée

                ResultSet rs = pst.executeQuery();

                if (rs.next()) {
                    int conflits = rs.getInt(1);
                    System.out.println("Conflits trouvés: " + conflits);

                    if (conflits == 0) {
                        System.out.println("✅ Chambre DISPONIBLE");
                        return true;
                    } else {
                        System.out.println("❌ Chambre OCCUPÉE (" + conflits + " conflit(s))");
                        return false;
                    }
                }

            } catch (SQLException e) {
                System.err.println("❌ Erreur SQL:");
                System.err.println("   Code: " + e.getErrorCode());
                System.err.println("   État: " + e.getSQLState());
                System.err.println("   Message: " + e.getMessage());
                e.printStackTrace();
                throw new RemoteException("Erreur lors de la vérification: " + e.getMessage());
            }

        } catch (IllegalArgumentException e) {
            System.err.println("❌ Format de date invalide: " + e.getMessage());
            throw new RemoteException("Format de date invalide (attendu: YYYY-MM-DD)");
        } catch (Exception e) {
            System.err.println("❌ Erreur inattendue:");
            e.printStackTrace();
            throw new RemoteException("Erreur système: " + e.getMessage());
        }

        System.out.println("========== FIN VÉRIFICATION ==========\n");
        return false;
    }


// ==================== MÉTHODE CORRIGÉE ajouterReservation() ====================

    // Dans GestionHotel.java

    @Override
    public synchronized void ajouterReservation(Reservation r) throws RemoteException {
        System.out.println("\n========== AJOUT RÉSERVATION ==========");
        // ... (Logique existante de vérification) ...

        checkConnection();

        // Vérification de disponibilité par dates (existante)
        boolean dispo = verifierDisponibilite(r.getIdChambre(), r.getDateDebut().toString(), r.getDateFin().toString());
        if (!dispo) {
            throw new RemoteException("Chambre non disponible pour cette période");
        }

        // SQL pour la réservation
        String sqlRes = "INSERT INTO reservation(client_id, chambre_id, date_debut, date_fin, statut) VALUES(?, ?, ?, ?, ?)";

        // SQL pour la facture
        String sqlFacture = "INSERT INTO facture(reservation_id, date_facture, nombre_jours, prix_par_nuit, montant_total, statut) VALUES(?, CURDATE(), ?, ?, ?, 'Non Payée')";

        // --- NOUVEAU : SQL pour mettre à jour le statut de la chambre ---
        String sqlUpdateChambre = "UPDATE chambre SET disponible = 0 WHERE id = ?";

        try {
            this.conn.setAutoCommit(false); // Début Transaction
            int reservationId = 0;

            // 1. Insertion Réservation
            try (PreparedStatement psRes = this.conn.prepareStatement(sqlRes, Statement.RETURN_GENERATED_KEYS)) {
                psRes.setInt(1, r.getIdClient());
                psRes.setInt(2, r.getIdChambre());
                psRes.setDate(3, java.sql.Date.valueOf(r.getDateDebut()));
                psRes.setDate(4, java.sql.Date.valueOf(r.getDateFin()));
                psRes.setString(5, r.getStatut() != null ? r.getStatut() : "Confirmée");
                psRes.executeUpdate();

                ResultSet keys = psRes.getGeneratedKeys();
                if (keys.next()) {
                    reservationId = keys.getInt(1);
                } else {
                    throw new SQLException("Échec récupération ID réservation");
                }
            }

            // 2. Récupération prix et calcul (Code existant inchangé...)
            double prix = 0;
            try (PreparedStatement psPrix = this.conn.prepareStatement("SELECT prix FROM chambre WHERE id = ?")) {
                psPrix.setInt(1, r.getIdChambre());
                ResultSet rsPrix = psPrix.executeQuery();
                if (rsPrix.next()) prix = rsPrix.getDouble("prix");
            }
            long jours = java.time.temporal.ChronoUnit.DAYS.between(r.getDateDebut(), r.getDateFin());
            if (jours <= 0) jours = 1;
            double total = jours * prix;

            // 3. Création facture (Code existant...)
            try (PreparedStatement psFac = this.conn.prepareStatement(sqlFacture)) {
                psFac.setInt(1, reservationId);
                psFac.setInt(2, (int) jours);
                psFac.setDouble(3, prix);
                psFac.setDouble(4, total);
                psFac.executeUpdate();
            }

            // --- 4. NOUVEAU : MISE À JOUR DU STATUT DE LA CHAMBRE ---
            // Cela va changer la colonne 'disponible' à 0 (False) dans la BDD
            try (PreparedStatement psUpd = this.conn.prepareStatement(sqlUpdateChambre)) {
                psUpd.setInt(1, r.getIdChambre());
                psUpd.executeUpdate();
                System.out.println("✅ Statut chambre mis à jour : Indisponible");
            }

            this.conn.commit(); // Validation de toutes les opérations
            System.out.println("✅ TRANSACTION VALIDÉE");

        } catch (SQLException e) {
            try { this.conn.rollback(); } catch (SQLException ex) { ex.printStackTrace(); }
            e.printStackTrace();
            throw new RemoteException("Erreur lors de la réservation: " + e.getMessage());
        } finally {
            try { this.conn.setAutoCommit(true); } catch (SQLException e) {}
        }
    }

    @Override
    public synchronized boolean modifierReservation(Reservation r) {
        checkConnection();
        // Mise à jour pour inclure le 'statut'
        String sql = "UPDATE reservation SET client_id = ?, chambre_id = ?, date_debut = ?, date_fin = ?, statut = ? WHERE id = ?";
        try (PreparedStatement ps = this.conn.prepareStatement(sql)) {
            ps.setInt(1, r.getIdClient());
            ps.setInt(2, r.getIdChambre());
            ps.setDate(3, java.sql.Date.valueOf(r.getDateDebut()));
            ps.setDate(4, java.sql.Date.valueOf(r.getDateFin()));
            ps.setString(5, r.getStatut()); // Statut choisi dans l'interface
            ps.setInt(6, r.getId());
            return ps.executeUpdate() > 0;
        } catch (Exception e) { e.printStackTrace(); }
        return false;
    }

    @Override
    public synchronized Reservation rechercherReservation(int id) {
        checkConnection();
        String sql = "SELECT * FROM reservation WHERE id = ?";
        try (PreparedStatement ps = this.conn.prepareStatement(sql)) {
            ps.setInt(1, id);
            ResultSet rs = ps.executeQuery();
            if (rs.next()) {
                // Utilisation du constructeur complet avec statut
                return new Reservation(
                        rs.getInt("id"),
                        rs.getInt("client_id"),
                        rs.getInt("chambre_id"),
                        rs.getDate("date_debut").toLocalDate(),
                        rs.getDate("date_fin").toLocalDate(),
                        rs.getString("statut")
                );
            }
        } catch (Exception e) { e.printStackTrace(); }
        return null;
    }

    @Override
    public synchronized List<Reservation> listerReservations() {
        checkConnection();
        List<Reservation> list = new ArrayList<>();
        String sql = "SELECT * FROM reservation";
        try (Statement st = this.conn.createStatement(); ResultSet rs = st.executeQuery(sql)) {
            while (rs.next()) {
                // Lecture du statut depuis la BDD
                list.add(new Reservation(
                        rs.getInt("id"),
                        rs.getInt("client_id"),
                        rs.getInt("chambre_id"),
                        rs.getDate("date_debut").toLocalDate(),
                        rs.getDate("date_fin").toLocalDate(),
                        rs.getString("statut")
                ));
            }
        } catch (Exception e) { e.printStackTrace(); }
        return list;
    }

    @Override
    public synchronized List<Reservation> listerReservationsParClient(int clientId) throws RemoteException {
        checkConnection();
        List<Reservation> list = new ArrayList<>();
        String sql = "SELECT * FROM reservation WHERE client_id = ?";
        try (PreparedStatement ps = this.conn.prepareStatement(sql)) {
            ps.setInt(1, clientId);
            ResultSet rs = ps.executeQuery();
            while (rs.next()) {
                list.add(new Reservation(
                        rs.getInt("id"),
                        rs.getInt("client_id"),
                        rs.getInt("chambre_id"),
                        rs.getDate("date_debut").toLocalDate(),
                        rs.getDate("date_fin").toLocalDate(),
                        rs.getString("statut")
                ));
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
        return list;
    }

    @Override
    public synchronized boolean supprimerReservation(int id) {
        checkConnection();
        String sql = "DELETE FROM reservation WHERE id = ?";
        try (PreparedStatement ps = this.conn.prepareStatement(sql)) {
            ps.setInt(1, id);
            return ps.executeUpdate() > 0;
        } catch (Exception e) { e.printStackTrace(); }
        return false;
    }

    // ========================= Facture ================================
    @Override
    public synchronized List<Facture> listerFactures(int clientId) throws RemoteException {
        checkConnection();
        List<Facture> factures = new ArrayList<>();
        String sql = """
            SELECT f.*, c.type 
            FROM facture f
            JOIN reservation r ON f.reservation_id = r.id
            JOIN chambre c ON r.chambre_id = c.id
            WHERE r.client_id = ?
        """;

        try (PreparedStatement ps = this.conn.prepareStatement(sql)) {
            ps.setInt(1, clientId);
            ResultSet rs = ps.executeQuery();

            while (rs.next()) {
                Facture f = new Facture();
                f.setId(rs.getInt("id"));
                f.setReservationId(rs.getInt("reservation_id"));
                f.setDateFacture(rs.getDate("date_facture").toLocalDate());
                f.setNombreJours(rs.getInt("nombre_jours"));
                f.setPrixParNuit(rs.getDouble("prix_par_nuit"));
                f.setMontantTotal(rs.getDouble("montant_total"));
                f.setStatut(rs.getString("statut"));
                f.setTypeChambre(rs.getString("type"));
                factures.add(f);
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
        return factures;
    }

    @Override
    public synchronized boolean PayerFacture(int factureId) throws RemoteException {
        checkConnection();
        String sql = "UPDATE facture SET statut = 'Payée' WHERE id = ?";
        try (PreparedStatement ps = this.conn.prepareStatement(sql)) {
            ps.setInt(1, factureId);
            return ps.executeUpdate() > 0;
        } catch (Exception e) {
            e.printStackTrace();
            return false;
        }
    }

    // ========================= Rapport ================================
    @Override
    public synchronized Rapport consulterRapport() throws RemoteException {
        checkConnection();
        Rapport rapport = new Rapport();

        try {
            // Nombre de clients
            try (PreparedStatement ps = this.conn.prepareStatement("SELECT COUNT(*) FROM clients");
                 ResultSet rs = ps.executeQuery()) {
                if (rs.next()) rapport.setNombreClients(rs.getInt(1));
            }

            // Nombre d'employés
            try (PreparedStatement ps = this.conn.prepareStatement("SELECT COUNT(*) FROM employees");
                 ResultSet rs = ps.executeQuery()) {
                if (rs.next()) rapport.setNombreEmployes(rs.getInt(1));
            }

            // Nombre de chambres total
            try (PreparedStatement ps = this.conn.prepareStatement("SELECT COUNT(*) FROM chambre");
                 ResultSet rs = ps.executeQuery()) {
                if (rs.next()) rapport.setNombreChambres(rs.getInt(1));
            }

            // Chambres disponibles (non occupées et physiquement dispo)
            // Logique simplifiée : count physical availability
            try (PreparedStatement ps = this.conn.prepareStatement("SELECT COUNT(*) FROM chambre WHERE disponible = 1");
                 ResultSet rs = ps.executeQuery()) {
                if (rs.next()) rapport.setChambresDisponibles(rs.getInt(1));
            }

            // Dernière réservation
            try (PreparedStatement ps = this.conn.prepareStatement("SELECT client_id, chambre_id FROM reservation ORDER BY id DESC LIMIT 1");
                 ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    Reservation derniere = new Reservation();
                    derniere.setIdClient(rs.getInt("client_id"));
                    derniere.setIdChambre(rs.getInt("chambre_id"));
                    rapport.setDerniereReservation(derniere);
                }
            }

            // Réservations du mois (excluant les annulées si nécessaire, ici tout compris)
            try (PreparedStatement ps = this.conn.prepareStatement("SELECT COUNT(*) FROM reservation WHERE date_debut >= CURDATE() - INTERVAL 1 MONTH");
                 ResultSet rs = ps.executeQuery()) {
                if (rs.next()) rapport.setNombreReservationsDernierMois(rs.getInt(1));
            }

            // Total réservations
            try (PreparedStatement ps = this.conn.prepareStatement("SELECT COUNT(*) FROM reservation");
                 ResultSet rs = ps.executeQuery()) {
                if (rs.next()) rapport.setNombreTotalReservations(rs.getInt(1));
            }

        } catch (Exception e) {
            e.printStackTrace();
        }

        return rapport;
    }
}