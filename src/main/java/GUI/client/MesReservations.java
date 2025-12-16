package GUI.client;

import models.Reservation;
import serveur.IGestionHotel;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.DefaultTableModel;
import javax.swing.table.TableCellRenderer;
import java.awt.*;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.rmi.Naming;
import java.time.temporal.ChronoUnit;
import java.util.List;

public class MesReservations extends JFrame {

    private JTable table;
    private DefaultTableModel tableModel;
    // Ajout de ces variables en attributs pour pouvoir les modifier après le chargement
    private JScrollPane scrollPane;
    private JPanel tableWrapper;
    private int clientId;

    // --- PALETTE DE COULEURS ---
    private final Color THEME_BROWN_DARK = new Color(60, 45, 35);
    private final Color THEME_CREAM = new Color(245, 235, 225);
    private final Color THEME_OVERLAY = new Color(0, 0, 0, 60);
    private final Color ALERT_COLOR = new Color(192, 57, 43);

    public MesReservations(int clientId) {
        this.clientId = clientId;

        setTitle("Espace Client - Historique des Réservations");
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

        JLabel titleLabel = new JLabel("Mes Réservations");
        titleLabel.setFont(new Font("Segoe UI", Font.BOLD, 28));
        titleLabel.setForeground(THEME_CREAM);

        JPanel navPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT, 15, 0));
        navPanel.setOpaque(false);
        JButton btnHome = createNavButton("Retour"); // Changé en "Accueil" pour cohérence
        JButton btnBack = createNavButton("Déconnexion");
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

        JLabel lblListTitle = new JLabel("Historique de vos séjours");
        lblListTitle.setFont(new Font("Segoe UI", Font.BOLD, 18));
        lblListTitle.setForeground(THEME_CREAM);
        lblListTitle.setBorder(new EmptyBorder(0, 0, 10, 0));
        contentPanel.add(lblListTitle, BorderLayout.NORTH);

        // Tableau configuration
        String[] columnNames = {"N° Réservation", "N° Chambre", "Arrivée", "Départ", "Durée", "Statut", "Action"};
        tableModel = new DefaultTableModel(columnNames, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return column == 6;
            }
        };

        table = new JTable(tableModel);
        styleTable(table);

        table.getColumn("Action").setCellRenderer(new ButtonRenderer());
        table.getColumn("Action").setCellEditor(new ButtonEditor(new JCheckBox()));

        scrollPane = new JScrollPane(table);
        scrollPane.setBorder(BorderFactory.createLineBorder(THEME_BROWN_DARK, 1));
        scrollPane.getViewport().setBackground(THEME_CREAM);

        // --- MODIFICATION POUR AJUSTEMENT DE HAUTEUR ---
        // Utilisation d'un wrapper avec GridBagLayout pour que le tableau ne prenne que la place nécessaire
        tableWrapper = new JPanel(new GridBagLayout());
        tableWrapper.setOpaque(false);

        GridBagConstraints gbc = new GridBagConstraints();
        gbc.gridx = 0;
        gbc.gridy = 0;
        gbc.weightx = 1.0; // Prend toute la largeur
        gbc.weighty = 1.0; // Pousse vers le haut
        gbc.fill = GridBagConstraints.HORIZONTAL;
        gbc.anchor = GridBagConstraints.NORTH; // Ancrer en haut

        tableWrapper.add(scrollPane, gbc);

        contentPanel.add(tableWrapper, BorderLayout.CENTER);
        mainPanel.add(contentPanel, BorderLayout.CENTER);
        add(mainPanel);

        // =========================================================================
        // 4. LISTENERS
        // =========================================================================
        btnHome.addActionListener(e -> { new Fonctions(clientId); dispose(); });
        btnBack.addActionListener(e -> { new AuthentificationClient(); dispose(); });

        chargerReservations();
        setVisible(true);
    }

    private void chargerReservations() {
        try {
            IGestionHotel hotel = (IGestionHotel) Naming.lookup("rmi://localhost:1099/gestionHotel");
            List<Reservation> reservations = hotel.listerReservationsParClient(clientId);

            tableModel.setRowCount(0);
            for (Reservation r : reservations) {
                long duree = ChronoUnit.DAYS.between(r.getDateDebut(), r.getDateFin());
                if(duree == 0) duree = 1;

                tableModel.addRow(new Object[]{
                        r.getId(),
                        r.getIdChambre(),
                        r.getDateDebut(),
                        r.getDateFin(),
                        duree + " Nuits",
                        r.getStatut() != null ? r.getStatut() : "En attente",
                        "ANNULER"
                });
            }

            // =================================================================
            // LOGIQUE D'AJUSTEMENT AUTOMATIQUE DE LA HAUTEUR
            // =================================================================
            int rowHeight = table.getRowHeight();
            int headerHeight = table.getTableHeader().getPreferredSize().height;
            int rowCount = tableModel.getRowCount();

            // Calcul: (Nb Lignes * Hauteur Ligne) + Header + petite marge
            int calculatedHeight = (rowCount * rowHeight) + headerHeight + 5;

            // Limites : Minimum 80px (pour voir le header), Maximum 450px (scroll si trop grand)
            int finalHeight = Math.max(80, Math.min(calculatedHeight, 450));

            // Appliquer la hauteur
            scrollPane.setPreferredSize(new Dimension(scrollPane.getPreferredSize().width, finalHeight));

            // Rafraîchir l'affichage du wrapper
            tableWrapper.revalidate();
            tableWrapper.repaint();

        } catch (Exception e) {
            e.printStackTrace();
            JOptionPane.showMessageDialog(this, "Erreur chargement : " + e.getMessage());
        }
    }

    private void annulerReservation(int idReservation) {
        int confirm = JOptionPane.showConfirmDialog(this,
                "Voulez-vous vraiment annuler cette réservation ?",
                "Confirmation", JOptionPane.YES_NO_OPTION);

        if (confirm == JOptionPane.YES_OPTION) {
            try {
                IGestionHotel hotel = (IGestionHotel) Naming.lookup("rmi://localhost:1099/gestionHotel");
                if (hotel.supprimerReservation(idReservation)) {
                    JOptionPane.showMessageDialog(this, "Réservation annulée.");
                    chargerReservations();
                } else {
                    JOptionPane.showMessageDialog(this, "Impossible d'annuler.", "Erreur", JOptionPane.ERROR_MESSAGE);
                }
            } catch (Exception e) {
                e.printStackTrace();
            }
        }
    }

    // --- Styles & Helpers ---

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

        // Style du Header
        table.getTableHeader().setFont(new Font("Segoe UI", Font.BOLD, 14));
        table.getTableHeader().setBackground(THEME_BROWN_DARK);
        table.getTableHeader().setForeground(Color.WHITE);
        table.getTableHeader().setBorder(BorderFactory.createMatteBorder(0, 0, 2, 0, new Color(139, 69, 19)));
        table.getTableHeader().setPreferredSize(new Dimension(0, 40)); // Force la hauteur du header

        DefaultTableCellRenderer centerRenderer = new DefaultTableCellRenderer();
        centerRenderer.setHorizontalAlignment(JLabel.CENTER);
        for (int i = 0; i < 6; i++) {
            table.getColumnModel().getColumn(i).setCellRenderer(centerRenderer);
        }
    }

    // --- Renderers Bouton ---

    class ButtonRenderer extends JButton implements TableCellRenderer {
        public ButtonRenderer() {
            setOpaque(true);
            setFont(new Font("Segoe UI", Font.BOLD, 12));
            setBackground(ALERT_COLOR);
            setForeground(Color.WHITE);
            setText("ANNULER");
        }
        public Component getTableCellRendererComponent(JTable table, Object value, boolean isSel, boolean hasFocus, int row, int col) {
            if (isSel) setBackground(ALERT_COLOR.darker()); else setBackground(ALERT_COLOR);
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
            button.setBackground(ALERT_COLOR);
            button.setForeground(Color.WHITE);
            button.setText("ANNULER");
            button.addActionListener(e -> fireEditingStopped());
        }
        public Component getTableCellEditorComponent(JTable table, Object value, boolean isSel, int row, int col) {
            currentRow = row;
            return button;
        }
        public Object getCellEditorValue() {
            int id = (int) tableModel.getValueAt(currentRow, 0);
            SwingUtilities.invokeLater(() -> annulerReservation(id));
            return "ANNULER";
        }
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            try { new MesReservations(1); } catch (Exception e) { e.printStackTrace(); }
        });
    }
}