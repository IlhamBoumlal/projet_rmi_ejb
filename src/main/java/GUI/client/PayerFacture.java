package GUI.client;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.DefaultTableModel;
import javax.swing.table.TableCellRenderer;
import java.awt.*;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.rmi.Naming;
import java.util.List;
import models.Facture;
import serveur.IGestionHotel;

public class PayerFacture extends JFrame {

    private JTable table;
    private DefaultTableModel tableModel;
    private JLabel lblTotalRestant;
    // Ajout des attributs pour le redimensionnement
    private JScrollPane scrollPane;
    private JPanel tableWrapper;

    private JButton btnHome, btnBack;
    private int clientId;

    // --- PALETTE DE COULEURS ---
    private final Color THEME_BROWN_DARK = new Color(60, 45, 35);
    private final Color THEME_CREAM = new Color(245, 235, 225);
    private final Color THEME_OVERLAY = new Color(0, 0, 0, 60);
    private final Color ACCENT_GREEN = new Color(39, 174, 96);
    private final Color ALERT_RED = new Color(192, 57, 43);

    public PayerFacture(int clientId) {
        this.clientId = clientId;

        setTitle("Espace Client - Mes Factures");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(1100, 700);
        setLocationRelativeTo(null);

        // =========================================================================
        // 1. MAIN PANEL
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
        // 2. EN-TÊTE
        // =========================================================================
        JPanel headerPanel = new JPanel(new BorderLayout());
        headerPanel.setBackground(new Color(60, 45, 35, 200));
        headerPanel.setBorder(new EmptyBorder(20, 30, 20, 30));

        JLabel titleLabel = new JLabel("Mes Factures");
        titleLabel.setFont(new Font("Segoe UI", Font.BOLD, 28));
        titleLabel.setForeground(THEME_CREAM);

        JPanel navPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT, 15, 0));
        navPanel.setOpaque(false);
        btnHome = createNavButton("Accueil");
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
        contentPanel.setBorder(new EmptyBorder(30, 50, 30, 50));

        // --- A. Carte d'information ---
        JPanel infoPanel = new JPanel(new BorderLayout());
        infoPanel.setBackground(THEME_CREAM);
        infoPanel.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(THEME_BROWN_DARK, 1),
                new EmptyBorder(15, 20, 15, 20)
        ));

        JLabel lblInfoTitle = new JLabel("Montant total impayé :");
        lblInfoTitle.setFont(new Font("Segoe UI", Font.BOLD, 16));
        lblInfoTitle.setForeground(THEME_BROWN_DARK);

        lblTotalRestant = new JLabel("0.00 MAD");
        lblTotalRestant.setFont(new Font("Segoe UI", Font.BOLD, 32));
        lblTotalRestant.setForeground(ALERT_RED);

        infoPanel.add(lblInfoTitle, BorderLayout.NORTH);
        infoPanel.add(lblTotalRestant, BorderLayout.CENTER);
        contentPanel.add(infoPanel, BorderLayout.NORTH);

        // --- B. Tableau des Factures ---
        String[] columnNames = {"N° Facture", "Date", "Séjour (Nuits)", "Prix/Nuit", "Total", "Statut", "Action"};
        tableModel = new DefaultTableModel(columnNames, 0) {
            @Override
            public boolean isCellEditable(int row, int column) { return column == 6; }
        };

        table = new JTable(tableModel);
        styleTable(table);

        table.getColumn("Statut").setCellRenderer(new StatusCellRenderer());
        table.getColumn("Action").setCellRenderer(new ButtonRenderer());
        table.getColumn("Action").setCellEditor(new ButtonEditor(new JCheckBox()));

        scrollPane = new JScrollPane(table);
        scrollPane.setBorder(BorderFactory.createLineBorder(THEME_BROWN_DARK, 1));
        scrollPane.getViewport().setBackground(THEME_CREAM);

        // Conteneur global du tableau (Titre + Tableau)
        JPanel tableContainer = new JPanel(new BorderLayout());
        tableContainer.setOpaque(false);
        tableContainer.setBorder(new EmptyBorder(10, 0, 0, 0));

        JLabel lblListTitle = new JLabel("Historique des paiements");
        lblListTitle.setFont(new Font("Segoe UI", Font.BOLD, 18));
        lblListTitle.setForeground(THEME_CREAM);
        lblListTitle.setBorder(new EmptyBorder(0, 0, 10, 0));

        // --- MODIFICATION POUR AJUSTEMENT DE HAUTEUR (WRAPPER) ---
        tableWrapper = new JPanel(new GridBagLayout());
        tableWrapper.setOpaque(false);

        GridBagConstraints gbc = new GridBagConstraints();
        gbc.gridx = 0; gbc.gridy = 0;
        gbc.weightx = 1.0;
        gbc.weighty = 1.0;
        gbc.fill = GridBagConstraints.HORIZONTAL;
        gbc.anchor = GridBagConstraints.NORTH;

        tableWrapper.add(scrollPane, gbc);
        // ---------------------------------------------------------

        tableContainer.add(lblListTitle, BorderLayout.NORTH);
        tableContainer.add(tableWrapper, BorderLayout.CENTER); // Ajout du wrapper au lieu du scrollPane direct

        contentPanel.add(tableContainer, BorderLayout.CENTER);
        mainPanel.add(contentPanel, BorderLayout.CENTER);
        add(mainPanel);

        // =========================================================================
        // 4. ACTIONS
        // =========================================================================
        btnHome.addActionListener(e -> { new Fonctions(clientId); dispose(); });
        btnBack.addActionListener(e -> { new AuthentificationClient(); dispose(); });

        chargerDonnees();
        setVisible(true);
    }

    // --- Logique Métier ---

    private void chargerDonnees() {
        try {
            IGestionHotel hotel = (IGestionHotel) Naming.lookup("rmi://localhost:1099/gestionHotel");
            List<Facture> factures = hotel.listerFactures(clientId);

            tableModel.setRowCount(0);
            double totalImpaye = 0;

            for (Facture f : factures) {
                if ("Non Payée".equalsIgnoreCase(f.getStatut())) {
                    totalImpaye += f.getMontantTotal();
                }

                tableModel.addRow(new Object[]{
                        f.getId(),
                        f.getDateFacture(),
                        f.getNombreJours(),
                        f.getPrixParNuit() + " MAD",
                        f.getMontantTotal() + " MAD",
                        f.getStatut(),
                        "PAYER"
                });
            }

            // Mise à jour du label Total
            lblTotalRestant.setText(String.format("%.2f MAD", totalImpaye));
            if(totalImpaye == 0) {
                lblTotalRestant.setForeground(ACCENT_GREEN);
                lblTotalRestant.setText("Tout est réglé ✅");
            } else {
                lblTotalRestant.setForeground(ALERT_RED);
            }

            // =================================================================
            // LOGIQUE D'AJUSTEMENT AUTOMATIQUE DE LA HAUTEUR
            // =================================================================
            int rowHeight = table.getRowHeight();
            int headerHeight = table.getTableHeader().getPreferredSize().height;
            int rowCount = tableModel.getRowCount();

            // Calcul: (Nb Lignes * Hauteur Ligne) + Header + petite marge
            int calculatedHeight = (rowCount * rowHeight) + headerHeight + 5;

            // Limites : Minimum 80px (pour voir le header), Maximum 400px (scroll si trop grand)
            int finalHeight = Math.max(80, Math.min(calculatedHeight, 400));

            // Appliquer la hauteur
            scrollPane.setPreferredSize(new Dimension(scrollPane.getPreferredSize().width, finalHeight));

            // Rafraîchir l'affichage du wrapper
            tableWrapper.revalidate();
            tableWrapper.repaint();

        } catch (Exception e) {
            e.printStackTrace();
            JOptionPane.showMessageDialog(this, "Erreur de connexion : " + e.getMessage());
        }
    }

    private void payerFacture(int factureId) {
        try {
            IGestionHotel hotel = (IGestionHotel) Naming.lookup("rmi://localhost:1099/gestionHotel");
            boolean succes = hotel.PayerFacture(factureId);

            if (succes) {
                JOptionPane.showMessageDialog(this, "Paiement effectué avec succès ! 💳", "Succès", JOptionPane.INFORMATION_MESSAGE);
                chargerDonnees();
            } else {
                JOptionPane.showMessageDialog(this, "Échec du paiement.", "Erreur", JOptionPane.ERROR_MESSAGE);
            }
        } catch (Exception e) {
            e.printStackTrace();
            JOptionPane.showMessageDialog(this, "Erreur technique : " + e.getMessage());
        }
    }

    // --- Styles ---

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

    private void styleTable(JTable table) {
        table.setRowHeight(40);
        table.setShowVerticalLines(false);
        table.setIntercellSpacing(new Dimension(0, 0));
        table.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        table.setSelectionBackground(new Color(230, 215, 195));
        table.setSelectionForeground(Color.BLACK);
        table.setFillsViewportHeight(true); // Important pour le fond

        table.getTableHeader().setFont(new Font("Segoe UI", Font.BOLD, 14));
        table.getTableHeader().setBackground(THEME_BROWN_DARK);
        table.getTableHeader().setForeground(Color.WHITE);
        table.getTableHeader().setBorder(BorderFactory.createMatteBorder(0, 0, 2, 0, new Color(139, 69, 19)));
        table.getTableHeader().setPreferredSize(new Dimension(0, 40));

        DefaultTableCellRenderer centerRenderer = new DefaultTableCellRenderer();
        centerRenderer.setHorizontalAlignment(JLabel.CENTER);
        for (int i = 0; i < 5; i++) {
            table.getColumnModel().getColumn(i).setCellRenderer(centerRenderer);
        }
    }

    // =========================================================
    // RENDERERS & EDITORS
    // =========================================================

    class StatusCellRenderer extends DefaultTableCellRenderer {
        @Override
        public Component getTableCellRendererComponent(JTable table, Object value, boolean isSelected, boolean hasFocus, int row, int column) {
            super.getTableCellRendererComponent(table, value, isSelected, hasFocus, row, column);
            setHorizontalAlignment(JLabel.CENTER);
            setFont(new Font("Segoe UI", Font.BOLD, 12));
            String statut = (String) value;
            if ("Payée".equalsIgnoreCase(statut)) {
                setForeground(ACCENT_GREEN); setText("PAYÉE");
            } else {
                setForeground(ALERT_RED); setText("À PAYER");
            }
            return this;
        }
    }

    class ButtonRenderer extends JButton implements TableCellRenderer {
        public ButtonRenderer() {
            setOpaque(true); setFont(new Font("Segoe UI", Font.BOLD, 12));
        }
        @Override
        public Component getTableCellRendererComponent(JTable table, Object value, boolean isSelected, boolean hasFocus, int row, int column) {
            String statut = (String) table.getValueAt(row, 5);
            if ("Payée".equalsIgnoreCase(statut)) {
                setText("Reçu"); setBackground(Color.LIGHT_GRAY); setForeground(Color.DARK_GRAY); setEnabled(false);
            } else {
                setText("Payer 💳"); setBackground(ACCENT_GREEN); setForeground(Color.WHITE); setEnabled(true);
            }
            if (isSelected && isEnabled()) setBackground(ACCENT_GREEN.darker());
            return this;
        }
    }

    class ButtonEditor extends DefaultCellEditor {
        private JButton button;
        private int currentRow;
        private boolean isPayable = false;
        public ButtonEditor(JCheckBox checkBox) {
            super(checkBox);
            button = new JButton(); button.setOpaque(true); button.setFont(new Font("Segoe UI", Font.BOLD, 12));
            button.addActionListener(e -> {
                fireEditingStopped();
                if(isPayable) {
                    int idFacture = (int) tableModel.getValueAt(currentRow, 0);
                    SwingUtilities.invokeLater(() -> payerFacture(idFacture));
                }
            });
        }
        @Override
        public Component getTableCellEditorComponent(JTable table, Object value, boolean isSelected, int row, int column) {
            currentRow = row;
            String statut = (String) table.getValueAt(row, 5);
            isPayable = !"Payée".equalsIgnoreCase(statut);
            if (!isPayable) {
                button.setText("Reçu"); button.setBackground(Color.LIGHT_GRAY); button.setForeground(Color.DARK_GRAY);
            } else {
                button.setText("Payer 💳"); button.setBackground(ACCENT_GREEN); button.setForeground(Color.WHITE);
            }
            return button;
        }
        @Override
        public Object getCellEditorValue() { return "PAYER"; }
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            try { new PayerFacture(1); } catch (Exception e) { e.printStackTrace(); }
        });
    }
}