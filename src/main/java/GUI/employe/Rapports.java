package GUI.employe;

import models.Rapport;
import serveur.IGestionHotel;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.net.MalformedURLException;
import java.rmi.Naming;
import java.rmi.NotBoundException;
import java.rmi.RemoteException;

public class Rapports extends JFrame {
    private JLabel lblClients, lblEmployes, lblChambres, lblDispo;
    private JLabel lblLastResa, lblResaMois, lblTotalResa;
    private int employeeId;

    // --- PALETTE DE COULEURS (THEME BOIS & SABLE) ---
    private final Color THEME_BROWN_DARK = new Color(60, 45, 35);    // Marron foncé (Textes)
    private final Color THEME_WOOD = new Color(139, 69, 19);         // Marron bois (Accents)
    private final Color THEME_CREAM = new Color(245, 235, 225);      // Beige très clair (Fond cartes)
    private final Color THEME_OVERLAY = new Color(0, 0, 0, 60);      // Overlay image

    // Couleurs spécifiques pour les indicateurs (adaptées au thème terre)
    private final Color STAT_GREEN = new Color(39, 174, 96);
    private final Color STAT_BLUE = new Color(41, 128, 185);
    private final Color STAT_GOLD = new Color(211, 84, 0); // Orange brûlé
    private final Color STAT_RED = new Color(192, 57, 43);

    public Rapports(int employeeId) throws MalformedURLException, NotBoundException, RemoteException {
        this.employeeId = employeeId;

        setTitle("Tableau de Bord - Statistiques");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(1100, 700);
        setLocationRelativeTo(null);

        // =========================================================================
        // 1. MAIN PANEL AVEC IMAGE DE FOND
        // =========================================================================
        JPanel mainPanel = new JPanel() {
            @Override
            protected void paintComponent(Graphics g) {
                super.paintComponent(g);
                try {
                    ImageIcon bgImage = new ImageIcon(getClass().getResource("/img.jpg"));
                    g.drawImage(bgImage.getImage(), 0, 0, getWidth(), getHeight(), this);
                    g.setColor(THEME_OVERLAY);
                    g.fillRect(0, 0, getWidth(), getHeight());
                } catch (Exception e) {
                    g.setColor(new Color(220, 215, 205));
                    g.fillRect(0, 0, getWidth(), getHeight());
                }
            }
        };
        mainPanel.setLayout(new BorderLayout());

        // =========================================================================
        // 2. EN-TÊTE (HEADER)
        // =========================================================================
        JPanel headerPanel = new JPanel(new BorderLayout());
        headerPanel.setBackground(new Color(60, 45, 35, 220)); // Marron transparent
        headerPanel.setBorder(new EmptyBorder(15, 25, 15, 25));

        JLabel titleLabel = new JLabel("Rapports & Statistiques");
        titleLabel.setFont(new Font("Segoe UI", Font.BOLD, 26));
        titleLabel.setForeground(THEME_CREAM);

        // Navigation
        JPanel navPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT, 15, 0));
        navPanel.setOpaque(false);

        JButton btnHome = createNavButton("Accueil");
        JButton btnBack = createNavButton("Déconnexion");

        navPanel.add(btnHome);
        navPanel.add(btnBack);

        headerPanel.add(titleLabel, BorderLayout.WEST);
        headerPanel.add(navPanel, BorderLayout.EAST);
        mainPanel.add(headerPanel, BorderLayout.NORTH);

        // =========================================================================
        // 3. CONTENU PRINCIPAL (DASHBOARD)
        // =========================================================================
        JPanel contentPanel = new JPanel(new GridBagLayout());
        contentPanel.setOpaque(false); // Transparent pour voir l'image
        contentPanel.setBorder(new EmptyBorder(30, 30, 30, 30));

        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(15, 15, 15, 15); // Espacement entre les cartes
        gbc.fill = GridBagConstraints.BOTH;
        gbc.weightx = 1.0;
        gbc.weighty = 1.0;

        // --- Initialisation des Labels ---
        lblClients = new JLabel("...");
        lblEmployes = new JLabel("...");
        lblChambres = new JLabel("...");
        lblDispo = new JLabel("...");
        lblTotalResa = new JLabel("...");
        lblResaMois = new JLabel("...");
        lblLastResa = new JLabel("...");

        // --- LIGNE 1 : Cartes KPI (4 colonnes) ---
        gbc.gridy = 0;
        gbc.weighty = 0.5; // Hauteur relative

        gbc.gridx = 0; contentPanel.add(createCard("Clients Inscrits", lblClients, STAT_GREEN), gbc);
        gbc.gridx = 1; contentPanel.add(createCard("Employés Actifs", lblEmployes, STAT_BLUE), gbc);
        gbc.gridx = 2; contentPanel.add(createCard("Total Chambres", lblChambres, STAT_RED), gbc);
        gbc.gridx = 3; contentPanel.add(createCard("Disponibles", lblDispo, STAT_GOLD), gbc);

        // --- LIGNE 2 : Cartes Détails (3 colonnes, la dernière prend 2 places) ---
        gbc.gridy = 1;
        gbc.weighty = 0.5;

        // Réservations Totales
        gbc.gridx = 0;
        gbc.gridwidth = 1;
        contentPanel.add(createCard("Réservations Totales", lblTotalResa, THEME_WOOD), gbc);

        // Réservations du Mois
        gbc.gridx = 1;
        contentPanel.add(createCard("Ce Mois-ci", lblResaMois, THEME_WOOD), gbc);

        // Dernière Réservation (Plus large pour afficher les détails)
        gbc.gridx = 2;
        gbc.gridwidth = 2; // Prend 2 colonnes
        //contentPanel.add(createCard("Dernière Activité", lblLastResa, THEME_BROWN_DARK), gbc);

        mainPanel.add(contentPanel, BorderLayout.CENTER);
        add(mainPanel);

        // =========================================================================
        // 4. LISTENERS
        // =========================================================================

        btnHome.addActionListener(e -> {
            new Fonctions(employeeId);
            dispose();
        });

        btnBack.addActionListener(e -> {
            new AuthentificationEmployee();
            dispose();
        });

        afficherStatistiques();
        setVisible(true);
    }

    // --- Helpers UI ---

    private JPanel createCard(String title, JLabel valueLabel, Color barColor) {
        JPanel card = new JPanel(new BorderLayout());
        card.setBackground(THEME_CREAM); // Fond crème

        // Bordure composée : Ligne marron + marge interne
        card.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(new Color(160, 140, 120), 1),
                new EmptyBorder(15, 20, 15, 20)
        ));

        // Barre de couleur décorative à gauche
        JPanel colorBar = new JPanel();
        colorBar.setBackground(barColor);
        colorBar.setPreferredSize(new Dimension(6, 0));
        card.add(colorBar, BorderLayout.WEST);

        // Contenu de la carte
        JPanel content = new JPanel(new GridLayout(2, 1, 0, 5)); // GridLayout avec espacement vertical
        content.setBackground(THEME_CREAM);
        content.setBorder(new EmptyBorder(0, 15, 0, 0)); // Marge gauche après la barre

        // Titre de la stat
        JLabel lblTitle = new JLabel(title.toUpperCase());
        lblTitle.setFont(new Font("Segoe UI", Font.BOLD, 13));
        lblTitle.setForeground(new Color(100, 80, 70)); // Gris/Marron

        // Valeur de la stat
        valueLabel.setFont(new Font("Segoe UI", Font.BOLD, 32));
        valueLabel.setForeground(THEME_BROWN_DARK);

        content.add(lblTitle);
        content.add(valueLabel);
        card.add(content, BorderLayout.CENTER);

        return card;
    }

    private JButton createNavButton(String text) {
        JButton btn = new JButton(text);
        btn.setFont(new Font("Segoe UI", Font.BOLD, 14));
        btn.setBackground(new Color(245, 235, 225, 200)); // Beige clair
        btn.setForeground(THEME_BROWN_DARK);
        btn.setFocusPainted(false);
        btn.setBorderPainted(false);
        btn.setCursor(new Cursor(Cursor.HAND_CURSOR));
        btn.setPreferredSize(new Dimension(130, 35));

        btn.addMouseListener(new MouseAdapter() {
            public void mouseEntered(MouseEvent e) { btn.setBackground(new Color(220, 205, 190, 230)); }
            public void mouseExited(MouseEvent e) { btn.setBackground(new Color(245, 235, 225, 200)); }
        });
        return btn;
    }

    // --- Logique Métier (Inchangée) ---

    private void afficherStatistiques() {
        try {
            IGestionHotel hotel = (IGestionHotel) Naming.lookup("rmi://localhost:1099/gestionHotel");
            Rapport r = hotel.consulterRapport();

            lblClients.setText(String.valueOf(r.getNombreClients()));
            lblEmployes.setText(String.valueOf(r.getNombreEmployes()));
            lblChambres.setText(String.valueOf(r.getNombreChambres()));
            lblDispo.setText(String.valueOf(r.getChambresDisponibles()));

            lblTotalResa.setText(String.valueOf(r.getNombreTotalReservations()));
            lblResaMois.setText(String.valueOf(r.getNombreReservationsDernierMois()));

            if (r.getDerniereReservation() != null) {
                // Affiche un résumé plus court pour ne pas casser la mise en page
                String details = "<html>Client #" + r.getDerniereReservation().getIdClient() +
                        "<br>Chambre #" + r.getDerniereReservation().getIdChambre() + "</html>";
                lblLastResa.setText(details);
                lblLastResa.setFont(new Font("Segoe UI", Font.PLAIN, 16)); // Police plus petite pour les détails
            } else {
                lblLastResa.setText("Aucune");
            }

        } catch (Exception e) {
            e.printStackTrace();
            JOptionPane.showMessageDialog(this, "Erreur connexion : " + e.getMessage());
        }
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            try {
                UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName());
                new Rapports(1);
            } catch (Exception e) {
                e.printStackTrace();
            }
        });
    }
}