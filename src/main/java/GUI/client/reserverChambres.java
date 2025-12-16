        package GUI.client;

import models.Chambre;
import models.Reservation;
import serveur.IGestionHotel;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.border.TitledBorder;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.DefaultTableModel;
import javax.swing.table.JTableHeader;
import javax.swing.table.TableCellRenderer;
import javax.swing.text.DateFormatter;
import java.awt.*;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.net.MalformedURLException;
import java.rmi.Naming;
import java.rmi.NotBoundException;
import java.rmi.RemoteException;
import java.text.SimpleDateFormat;
import java.time.LocalDate;
import java.time.format.DateTimeParseException;
import java.util.List;

public class reserverChambres extends JFrame {

    private JTable table;
    private DefaultTableModel tableModel;
    private JFormattedTextField txtDateDebut, txtDateFin;
    private JButton btnHome, btnBack;
    private int clientId;

    // --- PALETTE DE COULEURS (THEME BOIS & SABLE) ---
    private final Color THEME_BROWN_DARK = new Color(60, 45, 35);    // Marron foncé
    private final Color THEME_SAND = new Color(230, 215, 195, 240);  // Beige Sable
    private final Color THEME_WOOD = new Color(139, 69, 19);         // Marron bois
    private final Color THEME_CREAM = new Color(245, 235, 225);      // Beige très clair
    private final Color THEME_OVERLAY = new Color(0, 0, 0, 60);      // Overlay image
    private final Color ACCENT_GREEN = new Color(39, 174, 96);       // Vert
    private final Color ALERT_RED = new Color(192, 57, 43);          // Rouge

    public reserverChambres(int clientId) throws MalformedURLException, NotBoundException, RemoteException {
        this.clientId = clientId;

        setTitle("Espace Client - Réservation de Chambres");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(1200, 750);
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
        headerPanel.setBackground(new Color(60, 45, 35, 220));
        headerPanel.setBorder(new EmptyBorder(15, 25, 15, 25));

        JLabel titleLabel = new JLabel("Nouvelle Réservation");
        titleLabel.setFont(new Font("Segoe UI", Font.BOLD, 26));
        titleLabel.setForeground(THEME_CREAM);

        JPanel navPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT, 15, 0));
        navPanel.setOpaque(false);

        btnHome = createNavButton("Retour");
        btnBack = createNavButton("Déconnexion");

        navPanel.add(btnHome);
        navPanel.add(btnBack);

        headerPanel.add(titleLabel, BorderLayout.WEST);
        headerPanel.add(navPanel, BorderLayout.EAST);
        mainPanel.add(headerPanel, BorderLayout.NORTH);

        // =========================================================================
        // 3. CONTENU PRINCIPAL
        // =========================================================================
        JPanel contentPanel = new JPanel(new BorderLayout(20, 20));
        contentPanel.setOpaque(false);
        contentPanel.setBorder(new EmptyBorder(20, 20, 20, 20));

        // --- A. Panneau Configuration (Gauche) ---
        JPanel leftWrapper = new JPanel(new BorderLayout());
        leftWrapper.setOpaque(false);
        leftWrapper.setPreferredSize(new Dimension(320, 0));

        JPanel configPanel = new JPanel(new GridBagLayout());
        configPanel.setBackground(THEME_SAND);

        TitledBorder titledBorder = BorderFactory.createTitledBorder(
                BorderFactory.createLineBorder(THEME_BROWN_DARK, 1),
                " Période de séjour ",
                TitledBorder.DEFAULT_JUSTIFICATION,
                TitledBorder.DEFAULT_POSITION,
                new Font("Segoe UI", Font.BOLD, 16),
                THEME_BROWN_DARK
        );
        configPanel.setBorder(BorderFactory.createCompoundBorder(titledBorder, new EmptyBorder(10, 10, 10, 10)));

        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(10, 15, 5, 15);
        gbc.fill = GridBagConstraints.HORIZONTAL;
        gbc.gridx = 0;

        SimpleDateFormat format = new SimpleDateFormat("yyyy-MM-dd");
        DateFormatter df = new DateFormatter(format);

        gbc.gridy = 0;
        configPanel.add(createLabel("Date Début (YYYY-MM-DD) :"), gbc);

        gbc.gridy = 1;
        txtDateDebut = new JFormattedTextField(df);
        txtDateDebut.setValue(new java.util.Date());
        styleTextField(txtDateDebut);
        configPanel.add(txtDateDebut, gbc);

        gbc.gridy = 2;
        configPanel.add(createLabel("Date Fin (YYYY-MM-DD) :"), gbc);

        gbc.gridy = 3;
        txtDateFin = new JFormattedTextField(df);
        txtDateFin.setValue(new java.util.Date());
        styleTextField(txtDateFin);
        configPanel.add(txtDateFin, gbc);

        gbc.gridy = 4;
        JTextArea infoLabel = new JTextArea("1. Sélectionnez vos dates.\n2. Vérifiez la disponibilité.\n3. Cliquez sur RÉSERVER.");
        infoLabel.setWrapStyleWord(true);
        infoLabel.setLineWrap(true);
        infoLabel.setEditable(false);
        infoLabel.setFont(new Font("Segoe UI", Font.ITALIC, 13));
        infoLabel.setForeground(new Color(90, 70, 60));
        infoLabel.setOpaque(false);
        gbc.insets = new Insets(25, 15, 15, 15);
        configPanel.add(infoLabel, gbc);

        leftWrapper.add(configPanel, BorderLayout.NORTH);
        contentPanel.add(leftWrapper, BorderLayout.WEST);

        // --- B. Tableau des Chambres (Centre) ---
        JPanel rightWrapper = new JPanel(new BorderLayout());
        rightWrapper.setOpaque(false);

        JPanel tableContainer = new JPanel(new BorderLayout(0, 10));
        tableContainer.setOpaque(false);

        JLabel lblTable = new JLabel("Liste des Chambres Disponibles");
        lblTable.setFont(new Font("Segoe UI", Font.BOLD, 18));
        lblTable.setForeground(THEME_CREAM);
        tableContainer.add(lblTable, BorderLayout.NORTH);

        String[] columnNames = {"N° Chambre", "Type", "Prix / Nuit", "Disponibilité", "Action"};
        tableModel = new DefaultTableModel(columnNames, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return column == 4;
            }
        };

        table = new JTable(tableModel);
        styleTable(table);

        table.getColumn("Disponibilité").setCellRenderer(new StatusCellRenderer());
        table.getColumn("Action").setCellRenderer(new ButtonRenderer());
        table.getColumn("Action").setCellEditor(new ButtonEditor(new JCheckBox()));

        JScrollPane scrollPane = new JScrollPane(table);
        scrollPane.setBorder(BorderFactory.createLineBorder(THEME_BROWN_DARK, 1));
        scrollPane.getViewport().setBackground(THEME_CREAM);

        // Empêcher le fond blanc de remplir toute la zone vide
        table.setFillsViewportHeight(false);
        scrollPane.setPreferredSize(new Dimension(600, 400));

        tableContainer.add(scrollPane, BorderLayout.CENTER);
        rightWrapper.add(tableContainer, BorderLayout.NORTH);

        contentPanel.add(rightWrapper, BorderLayout.CENTER);
        mainPanel.add(contentPanel, BorderLayout.CENTER);
        add(mainPanel);

        // =========================================================================
        // 3. LISTENERS
        // =========================================================================

        btnHome.addActionListener(e -> { new Fonctions(clientId); dispose(); });
        btnBack.addActionListener(e -> { new AuthentificationClient(); dispose(); });

        afficherChambres();
        setVisible(true);
    }

    // --- Méthodes Métier ---

    private void afficherChambres() {
        try {
            IGestionHotel hotel = (IGestionHotel) Naming.lookup("rmi://localhost:1099/gestionHotel");
            List<Chambre> chambres = hotel.listerChambres();

            tableModel.setRowCount(0);
            for (Chambre c : chambres) {
                String status = c.isDisponible() ? "Oui" : "Non";
                tableModel.addRow(new Object[]{
                        c.getId(),
                        c.getType(),
                        c.getPrix() + " MAD",
                        status,
                        "RÉSERVER"
                });
            }
        } catch (Exception e) {
            e.printStackTrace();
            JOptionPane.showMessageDialog(this, "Erreur : " + e.getMessage());
        }
    }

    private void traiterReservation(int numChambre) {
        System.out.println("\n========== TRAITEMENT RÉSERVATION (CLIENT) ==========");

        String dateDebutStr = txtDateDebut.getText();
        String dateFinStr = txtDateFin.getText();

        System.out.println("Chambre sélectionnée: " + numChambre);
        System.out.println("Date début saisie: " + dateDebutStr);
        System.out.println("Date fin saisie: " + dateFinStr);

        if (dateDebutStr.isEmpty() || dateFinStr.isEmpty()) {
            JOptionPane.showMessageDialog(this,
                    "Veuillez sélectionner les dates de début et de fin.",
                    "Attention", JOptionPane.WARNING_MESSAGE);
            return;
        }

        try {
            LocalDate debut = LocalDate.parse(dateDebutStr);
            LocalDate fin = LocalDate.parse(dateFinStr);

            System.out.println("Date début parsée: " + debut);
            System.out.println("Date fin parsée: " + fin);
            System.out.println("Date du jour: " + LocalDate.now());

            // VALIDATION 1 : La date de fin doit être APRÈS la date de début
            if (!fin.isAfter(debut)) {
                JOptionPane.showMessageDialog(this,
                        "La date de fin doit être après la date de début.",
                        "Erreur Date", JOptionPane.ERROR_MESSAGE);
                return;
            }

            // VALIDATION 2 : La date de début ne peut pas être dans le passé
            if (debut.isBefore(LocalDate.now())) {
                JOptionPane.showMessageDialog(this,
                        "La date de début ne peut pas être dans le passé.",
                        "Erreur Date", JOptionPane.ERROR_MESSAGE);
                return;
            }

            IGestionHotel hotel = (IGestionHotel) Naming.lookup("rmi://localhost:1099/gestionHotel");

            System.out.println("🔍 Vérification disponibilité pour la période...");
            boolean disponible = hotel.verifierDisponibilite(numChambre, debut.toString(), fin.toString());
            System.out.println("Résultat disponibilité: " + disponible);

            if (disponible) {
                // =================================================================
                // MODIFICATION 1 : Le statut est défini sur "En attente"
                // =================================================================
                Reservation r = new Reservation(0, clientId, numChambre, debut, fin, "En attente");

                System.out.println("💾 Enregistrement de la demande de réservation...");
                hotel.ajouterReservation(r);

                // =================================================================
                // MODIFICATION 2 : Message adapté (Demande reçue vs Confirmée)
                // =================================================================
                JOptionPane.showMessageDialog(this,
                        "✅ Votre demande a été enregistrée avec succès !\n\n" +
                                "Chambre N°" + numChambre + "\n" +
                                "Du: " + debut + "\n" +
                                "Au: " + fin + "\n\n" +
                                "Statut actuel : EN ATTENTE\n" +
                                "Un employé validera votre séjour prochainement.",
                        "Demande envoyée", JOptionPane.INFORMATION_MESSAGE);

                System.out.println("✅ Demande de réservation envoyée avec succès");
                afficherChambres(); // Rafraîchir la liste (la chambre passera en rouge car réservée physiquement)

            } else {
                System.out.println("❌ Chambre indisponible pour la période");
                JOptionPane.showMessageDialog(this,
                        "❌ Cette chambre n'est pas disponible pour la période sélectionnée.\n\n" +
                                "Il existe déjà une réservation pour ces dates.\n" +
                                "Veuillez choisir d'autres dates ou une autre chambre.",
                        "Indisponible", JOptionPane.WARNING_MESSAGE);
            }

        } catch (DateTimeParseException ex) {
            System.err.println("❌ Erreur format date: " + ex.getMessage());
            JOptionPane.showMessageDialog(this,
                    "Format de date invalide.\nUtilisez le format: YYYY-MM-DD\n\nExemple: 2025-12-25",
                    "Erreur", JOptionPane.ERROR_MESSAGE);
        } catch (Exception e) {
            System.err.println("❌ Erreur lors de la réservation:");
            e.printStackTrace();
            JOptionPane.showMessageDialog(this,
                    "Erreur lors de la réservation:\n" + e.getMessage(),
                    "Erreur", JOptionPane.ERROR_MESSAGE);
        }

        System.out.println("========== FIN TRAITEMENT RÉSERVATION ==========\n");
    }


    private JButton createNavButton(String text) {
        JButton btn = new JButton(text);
        btn.setFont(new Font("Segoe UI", Font.BOLD, 14));
        btn.setBackground(new Color(245, 235, 225, 200));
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

    private JLabel createLabel(String text) {
        JLabel lbl = new JLabel(text);
        lbl.setFont(new Font("Segoe UI", Font.BOLD, 14));
        lbl.setForeground(THEME_BROWN_DARK);
        return lbl;
    }

    private void styleTextField(JFormattedTextField tf) {
        tf.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        tf.setBackground(Color.WHITE);
        tf.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(new Color(160, 140, 120)),
                BorderFactory.createEmptyBorder(5, 5, 5, 5)
        ));
        tf.setPreferredSize(new Dimension(200, 35));
    }


    private void styleTable(JTable table) {
        table.setRowHeight(40);
        table.setShowVerticalLines(false);
        table.setIntercellSpacing(new Dimension(0, 0));
        table.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        table.setSelectionBackground(new Color(230, 215, 195));
        table.setSelectionForeground(Color.BLACK);

        // Création d'un renderer spécifique pour le header
        DefaultTableCellRenderer headerRenderer = new DefaultTableCellRenderer();
        headerRenderer.setBackground(THEME_BROWN_DARK); // Fond Marron
        headerRenderer.setForeground(Color.WHITE);      // Texte Blanc
        headerRenderer.setFont(new Font("Segoe UI", Font.BOLD, 14));
        headerRenderer.setHorizontalAlignment(JLabel.CENTER);
        headerRenderer.setBorder(BorderFactory.createMatteBorder(0, 0, 2, 0, THEME_WOOD));

        // Appliquer ce renderer à toutes les colonnes
        for (int i = 0; i < table.getColumnModel().getColumnCount(); i++) {
            table.getColumnModel().getColumn(i).setHeaderRenderer(headerRenderer);
        }

        // Centrer le contenu des cellules
        DefaultTableCellRenderer centerRenderer = new DefaultTableCellRenderer();
        centerRenderer.setHorizontalAlignment(JLabel.CENTER);
        for (int i = 0; i < 5; i++) {
            table.getColumnModel().getColumn(i).setCellRenderer(centerRenderer);
        }
    }


    class StatusCellRenderer extends DefaultTableCellRenderer {
        @Override
        public Component getTableCellRendererComponent(JTable table, Object value, boolean isSelected, boolean hasFocus, int row, int column) {
            super.getTableCellRendererComponent(table, value, isSelected, hasFocus, row, column);
            setHorizontalAlignment(JLabel.CENTER);
            String status = (String) value;
            if ("Oui".equals(status)) {
                setForeground(ACCENT_GREEN);
                setText("Oui");
                setFont(new Font("Segoe UI", Font.BOLD, 13));
            } else {
                setForeground(ALERT_RED);
                setText("Non");
                setFont(new Font("Segoe UI", Font.BOLD, 13));
            }
            if(isSelected) setForeground("Oui".equals(status) ? ACCENT_GREEN : ALERT_RED);
            return this;
        }
    }

    class ButtonRenderer extends JButton implements TableCellRenderer {
        public ButtonRenderer() {
            setOpaque(true);
            setFont(new Font("Segoe UI", Font.BOLD, 12));
            setBackground(THEME_WOOD);
            setForeground(Color.WHITE);
            setText("RÉSERVER");
        }
        @Override
        public Component getTableCellRendererComponent(JTable table, Object value, boolean isSel, boolean hasFocus, int row, int col) {
            if (isSel) setBackground(THEME_WOOD.darker()); else setBackground(THEME_WOOD);
            return this;
        }
    }

    class ButtonEditor extends DefaultCellEditor {
        private JButton button;
        private int currentRow;
        public ButtonEditor(JCheckBox checkBox) {
            super(checkBox);
            button = new JButton();
            button.setOpaque(true);
            button.setBackground(THEME_WOOD);
            button.setForeground(Color.WHITE);
            button.setFont(new Font("Segoe UI", Font.BOLD, 12));
            button.setText("RÉSERVER");
            button.addActionListener(e -> fireEditingStopped());
        }
        @Override
        public Component getTableCellEditorComponent(JTable table, Object value, boolean isSel, int row, int col) {
            currentRow = row;
            return button;
        }
        @Override
        public Object getCellEditorValue() {
            int chambreId = (int) tableModel.getValueAt(currentRow, 0);
            SwingUtilities.invokeLater(() -> traiterReservation(chambreId));
            return "RÉSERVER";
        }
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            try { new reserverChambres(1); } catch (Exception e) { e.printStackTrace(); }
        });
    }
}