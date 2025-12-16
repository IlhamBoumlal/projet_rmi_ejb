package GUI.client;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;

public class Fonctions extends JFrame {

    private int clientId;

    // --- PALETTE DE COULEURS (THEME BOIS & SABLE) ---
    private final Color THEME_BROWN_DARK = new Color(60, 45, 35);    // Marron foncé (Textes)
    private final Color THEME_WOOD = new Color(139, 69, 19);         // Marron bois (Icônes)
    private final Color THEME_CREAM = new Color(245, 235, 225);      // Beige très clair (Fond cartes)
    private final Color THEME_SAND = new Color(230, 215, 195);       // Beige Sable (Survol)
    private final Color THEME_OVERLAY = new Color(0, 0, 0, 60);      // Overlay image

    public Fonctions(int clientId) {
        this.clientId = clientId;

        setTitle("Espace Client - Tableau de Bord");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(1100, 650);
        setLocationRelativeTo(null);

        // =========================================================================
        // 1. MAIN PANEL AVEC IMAGE DE FOND
        // =========================================================================
        JPanel mainPanel = new JPanel() {
            @Override
            protected void paintComponent(Graphics g) {
                super.paintComponent(g);
                try {
                    // Assurez-vous que l'image est dans le dossier resources
                    ImageIcon bgImage = new ImageIcon(getClass().getResource("/img.jpg"));
                    g.drawImage(bgImage.getImage(), 0, 0, getWidth(), getHeight(), this);

                    // Overlay semi-transparent
                    g.setColor(THEME_OVERLAY);
                    g.fillRect(0, 0, getWidth(), getHeight());
                } catch (Exception e) {
                    g.setColor(new Color(220, 215, 205)); // Couleur de secours
                    g.fillRect(0, 0, getWidth(), getHeight());
                }
            }
        };
        mainPanel.setLayout(new BorderLayout());

        // =========================================================================
        // 2. EN-TÊTE (HEADER)
        // =========================================================================
        JPanel headerPanel = new JPanel(new BorderLayout());
        headerPanel.setBackground(new Color(60, 45, 35, 200)); // Marron transparent
        headerPanel.setBorder(new EmptyBorder(20, 30, 20, 30));

        JLabel titleLabel = new JLabel("Bienvenue dans votre Espace");
        titleLabel.setFont(new Font("Segoe UI", Font.BOLD, 28));
        titleLabel.setForeground(THEME_CREAM);

        JButton btnLogout = new JButton("Se Déconnecter");
        styleButton(btnLogout);
        btnLogout.addActionListener(e -> {
            new AuthentificationClient(); // Retour à la page de connexion
            dispose();
        });

        headerPanel.add(titleLabel, BorderLayout.WEST);
        headerPanel.add(btnLogout, BorderLayout.EAST);
        mainPanel.add(headerPanel, BorderLayout.NORTH);

        // =========================================================================
        // 3. CONTENU CENTRAL (CARTES MENU)
        // =========================================================================
        JPanel centerWrapper = new JPanel(new GridBagLayout());
        centerWrapper.setOpaque(false); // Transparent pour voir l'image

        // Conteneur des cartes (Grille 1 ligne, 3 colonnes)
        JPanel cardsContainer = new JPanel(new GridLayout(1, 3, 30, 0));
        cardsContainer.setOpaque(false);
        cardsContainer.setPreferredSize(new Dimension(1000, 350));

        // --- Création des 3 Cartes ---

        // Carte 1 : Réserver
        JPanel cardReservation = createMenuCard(
                "Nouvelle Réservation",
                "Consulter les chambres disponibles et réserver votre séjour.",
                "🏨"
        );
        cardReservation.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseClicked(MouseEvent e) {
                ouvrirReservation();
            }
        });

        // Carte 2 : Mes Réservations
        JPanel cardMesResa = createMenuCard(
                "Mes Réservations",
                "Consulter l'historique et l'état de vos réservations.",
                "📅"
        );
        cardMesResa.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseClicked(MouseEvent e) {
                ouvrirMesReservations();
            }
        });

        // Carte 3 : Factures
        JPanel cardFactures = createMenuCard(
                "Mes Factures",
                "Consulter vos factures et effectuer vos paiements en ligne.",
                "💳"
        );
        cardFactures.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseClicked(MouseEvent e) {
                ouvrirFactures();
            }
        });

        // Ajout des cartes
        cardsContainer.add(cardReservation);
        cardsContainer.add(cardMesResa);
        cardsContainer.add(cardFactures);

        centerWrapper.add(cardsContainer);
        mainPanel.add(centerWrapper, BorderLayout.CENTER);

        // =========================================================================
        // 4. PIED DE PAGE (FOOTER)
        // =========================================================================
        JPanel footerPanel = new JPanel();
        footerPanel.setBackground(new Color(60, 45, 35, 200));
        JLabel lblFooter = new JLabel("© 2025 Système de Gestion Hôtelière - Tous droits réservés");
        lblFooter.setForeground(new Color(200, 200, 200));
        lblFooter.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        footerPanel.add(lblFooter);
       // mainPanel.add(footerPanel, BorderLayout.SOUTH);

        add(mainPanel);
        setVisible(true);
    }

    // --- Méthodes de création d'interface ---

    /**
     * Crée une carte (tuile) pour le menu avec le style Bois & Sable
     */
    private JPanel createMenuCard(String title, String description, String icon) {
        JPanel card = new JPanel(new BorderLayout());
        card.setBackground(THEME_CREAM); // Fond crème

        // Bordure élégante marron
        card.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(new Color(160, 140, 120), 1),
                new EmptyBorder(20, 20, 20, 20)
        ));
        card.setCursor(new Cursor(Cursor.HAND_CURSOR));

        // Icône centrale
        JLabel lblIcon = new JLabel(icon, SwingConstants.CENTER);
        lblIcon.setFont(new Font("Segoe UI Emoji", Font.PLAIN, 80));
        lblIcon.setForeground(THEME_WOOD); // Couleur bois

        // Textes
        JPanel textPanel = new JPanel(new GridLayout(2, 1, 0, 10));
        textPanel.setBackground(THEME_CREAM);
        textPanel.setBorder(new EmptyBorder(20, 0, 0, 0));

        JLabel lblTitle = new JLabel(title, SwingConstants.CENTER);
        lblTitle.setFont(new Font("Segoe UI", Font.BOLD, 20));
        lblTitle.setForeground(THEME_BROWN_DARK);

        JTextArea txtDesc = new JTextArea(description);
        txtDesc.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        txtDesc.setForeground(new Color(90, 70, 60)); // Marron clair
        txtDesc.setWrapStyleWord(true);
        txtDesc.setLineWrap(true);
        txtDesc.setEditable(false);
        txtDesc.setFocusable(false);
        txtDesc.setBackground(THEME_CREAM);
        txtDesc.setAlignmentX(Component.CENTER_ALIGNMENT);
        txtDesc.setMargin(new Insets(0, 10, 0, 10));

        textPanel.add(lblTitle);
        textPanel.add(txtDesc);

        card.add(lblIcon, BorderLayout.CENTER);
        card.add(textPanel, BorderLayout.SOUTH);

        // Effet de survol (Change la couleur de fond en Sable)
        card.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseEntered(MouseEvent e) {
                card.setBackground(THEME_SAND);
                textPanel.setBackground(THEME_SAND);
                txtDesc.setBackground(THEME_SAND);
            }

            @Override
            public void mouseExited(MouseEvent e) {
                card.setBackground(THEME_CREAM);
                textPanel.setBackground(THEME_CREAM);
                txtDesc.setBackground(THEME_CREAM);
            }
        });

        return card;
    }

    private void styleButton(JButton btn) {
        btn.setFont(new Font("Segoe UI", Font.BOLD, 14));
        btn.setBackground(new Color(245, 235, 225, 200)); // Beige clair transparent
        btn.setForeground(THEME_BROWN_DARK);
        btn.setFocusPainted(false);
        btn.setBorder(BorderFactory.createEmptyBorder(10, 20, 10, 20));
        btn.setCursor(new Cursor(Cursor.HAND_CURSOR));

        // Effet survol bouton
        btn.addMouseListener(new MouseAdapter() {
            public void mouseEntered(MouseEvent e) {
                btn.setBackground(new Color(230, 215, 195, 230));
            }
            public void mouseExited(MouseEvent e) {
                btn.setBackground(new Color(245, 235, 225, 200));
            }
        });
    }

    // --- Actions ---

    private void ouvrirReservation() {
        SwingUtilities.invokeLater(() -> {
            try {
                new reserverChambres(clientId);
                dispose();
            } catch (Exception ex) {
                ex.printStackTrace();
            }
        });
    }

    private void ouvrirMesReservations() {
        SwingUtilities.invokeLater(() -> {
            try {
                // Assurez-vous que cette classe existe (ex: MesReservations.java)
                new MesReservations(clientId);
                dispose();
            } catch (Exception ex) {
                ex.printStackTrace();
            }
        });
    }

    private void ouvrirFactures() {
        SwingUtilities.invokeLater(() -> {
            try {
                // Assurez-vous que cette classe existe (ex: PayerFacture.java)
                new PayerFacture(clientId);
                dispose();
            } catch (Exception ex) {
                ex.printStackTrace();
            }
        });
    }

    public static void main(String[] args) {
        try {
            UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName());
        } catch (Exception ignored) {}

        SwingUtilities.invokeLater(() -> new Fonctions(1));
    }
}