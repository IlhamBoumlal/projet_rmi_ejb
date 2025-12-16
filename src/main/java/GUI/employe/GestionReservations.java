package GUI.employe;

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
import java.net.MalformedURLException;
import java.rmi.Naming;
import java.rmi.NotBoundException;
import java.rmi.RemoteException;
import java.time.LocalDate;
import java.util.List;

public class GestionReservations extends JFrame {

    private JTable table;
    private DefaultTableModel tableModel;
    private JScrollPane scrollPane; // Ajouté en attribut de classe
    private JPanel tableContainer;  // Conteneur pour le layout
    private JButton btnHome, btnBack, btnRefresh;
    private int employeeId;

    // --- PALETTE DE COULEURS ---
    private final Color THEME_BROWN_DARK = new Color(60, 45, 35);
    private final Color THEME_SAND = new Color(230, 215, 195, 240);
    private final Color THEME_WOOD = new Color(139, 69, 19);
    private final Color THEME_CREAM = new Color(245, 235, 225);
    private final Color THEME_OVERLAY = new Color(0, 0, 0, 60);

    public GestionReservations(int employeeId) throws MalformedURLException, NotBoundException, RemoteException {
        this.employeeId = employeeId;

        setTitle("Système de Gestion Hôtelière - Réservations");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(1200, 750);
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
        headerPanel.setBackground(new Color(60, 45, 35, 220));
        headerPanel.setBorder(new EmptyBorder(15, 25, 15, 25));

        JLabel titleLabel = new JLabel("Suivi des Réservations");
        titleLabel.setFont(new Font("Segoe UI", Font.BOLD, 26));
        titleLabel.setForeground(THEME_CREAM);

        JPanel navPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT, 15, 0));
        navPanel.setOpaque(false);

        btnHome = createNavButton("Accueil");
        btnBack = createNavButton("Retour");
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

        // --- Barre d'outils ---
        JPanel toolPanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 15, 10));
        toolPanel.setBackground(THEME_SAND);
        toolPanel.setBorder(BorderFactory.createLineBorder(THEME_BROWN_DARK, 1));

        JLabel lblInfo = new JLabel("Gestion des statuts : ");
        lblInfo.setFont(new Font("Segoe UI", Font.BOLD, 14));
        lblInfo.setForeground(THEME_BROWN_DARK);

        btnRefresh = new JButton("Actualiser la liste");
        btnRefresh.setFont(new Font("Segoe UI", Font.BOLD, 12));
        btnRefresh.setBackground(new Color(93, 64, 55));
        btnRefresh.setForeground(Color.WHITE);
        btnRefresh.setFocusPainted(false);
        btnRefresh.setBorderPainted(false);
        btnRefresh.setPreferredSize(new Dimension(140, 35));
        btnRefresh.setCursor(new Cursor(Cursor.HAND_CURSOR));

        toolPanel.add(lblInfo);
        toolPanel.add(btnRefresh);
        contentPanel.add(toolPanel, BorderLayout.NORTH);

        // --- Tableau ---
        String[] columnNames = {"ID", "Client", "Chambre", "Début", "Fin", "Statut", "Modifier", "Supprimer"};
        tableModel = new DefaultTableModel(columnNames, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return column >= 6;
            }
        };

        table = new JTable(tableModel);
        styleTable(table);

        table.getColumn("Modifier").setCellRenderer(new ButtonRenderer(true));
        table.getColumn("Supprimer").setCellRenderer(new ButtonRenderer(false));
        table.getColumn("Modifier").setCellEditor(new ButtonEditor(new JCheckBox(), true));
        table.getColumn("Supprimer").setCellEditor(new ButtonEditor(new JCheckBox(), false));

        // --- Configuration du ScrollPane et du Conteneur pour l'ajustement auto ---
        scrollPane = new JScrollPane(table);
        scrollPane.setBorder(BorderFactory.createLineBorder(THEME_BROWN_DARK, 1));
        scrollPane.getViewport().setBackground(THEME_CREAM);

        // MODIFICATION ICI : Utilisation de GridBagLayout pour aligner en haut (NORTH)
        // et permettre au tableau de ne prendre que la place nécessaire
        tableContainer = new JPanel(new GridBagLayout());
        tableContainer.setOpaque(false);

        GridBagConstraints gbc = new GridBagConstraints();
        gbc.gridx = 0;
        gbc.gridy = 0;
        gbc.weightx = 1.0;  // Prend toute la largeur
        gbc.weighty = 1.0;  // Pousse le contenu vers le haut
        gbc.fill = GridBagConstraints.HORIZONTAL; // Remplir horizontalement
        gbc.anchor = GridBagConstraints.NORTH;    // Ancrer en HAUT

        tableContainer.add(scrollPane, gbc);

        contentPanel.add(tableContainer, BorderLayout.CENTER);
        mainPanel.add(contentPanel, BorderLayout.CENTER);
        add(mainPanel);

        // Listeners
        btnHome.addActionListener(e -> { new Fonctions(employeeId); dispose(); });
        btnBack.addActionListener(e -> { new AuthentificationEmployee(); dispose(); });
        btnRefresh.addActionListener(e -> {
            try { afficherReservations(); } catch (Exception ex) { ex.printStackTrace(); }
        });

        // Chargement initial
        afficherReservations();
        setVisible(true);
    }

    private void styleTable(JTable table) {
        table.setRowHeight(40);
        table.setShowVerticalLines(false);
        table.setIntercellSpacing(new Dimension(0, 0));
        table.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        table.setSelectionBackground(new Color(230, 215, 195));
        table.setSelectionForeground(Color.BLACK);
        table.setFillsViewportHeight(true); // Remplit le fond si tableau petit

        table.getTableHeader().setFont(new Font("Segoe UI", Font.BOLD, 14));
        table.getTableHeader().setBackground(THEME_BROWN_DARK);
        table.getTableHeader().setForeground(Color.WHITE);
        table.getTableHeader().setBorder(BorderFactory.createMatteBorder(0, 0, 2, 0, THEME_WOOD));
        table.getTableHeader().setPreferredSize(new Dimension(0, 40)); // Hauteur header fixe

        DefaultTableCellRenderer centerRenderer = new DefaultTableCellRenderer();
        centerRenderer.setHorizontalAlignment(JLabel.CENTER);
        for (int i = 0; i < table.getColumnCount() - 2; i++) {
            table.getColumnModel().getColumn(i).setCellRenderer(centerRenderer);
        }
    }

    private void afficherReservations() throws MalformedURLException, NotBoundException, RemoteException {
        IGestionHotel hotel = (IGestionHotel) Naming.lookup("rmi://localhost:1099/gestionHotel");
        List<Reservation> reservations = hotel.listerReservations();

        tableModel.setRowCount(0);
        for (Reservation r : reservations) {
            tableModel.addRow(new Object[]{
                    r.getId(),
                    r.getIdClient(),
                    r.getIdChambre(),
                    r.getDateDebut() != null ? r.getDateDebut().toString() : "N/A",
                    r.getDateFin() != null ? r.getDateFin().toString() : "N/A",
                    r.getStatut() != null ? r.getStatut() : "En attente",
                    "MODIFIER",
                    "SUPPRIMER"
            });
        }

        // =================================================================
        // LOGIQUE D'AJUSTEMENT AUTOMATIQUE DE LA HAUTEUR
        // =================================================================
        int rowHeight = table.getRowHeight();
        int headerHeight = table.getTableHeader().getPreferredSize().height;
        int rowCount = tableModel.getRowCount();

        // Hauteur calculée : (Nb Lignes * 40px) + Header + petite marge
        int calculatedHeight = (rowCount * rowHeight) + headerHeight + 5;

        // Limites : Minimum 80px (pour voir le header), Maximum 500px (pour scroller si trop grand)
        int finalHeight = Math.max(80, Math.min(calculatedHeight, 500));

        // Application de la nouvelle taille au ScrollPane
        scrollPane.setPreferredSize(new Dimension(scrollPane.getPreferredSize().width, finalHeight));

        // Rafraîchir l'affichage
        tableContainer.revalidate();
        tableContainer.repaint();
    }

    // ... (Le reste des méthodes createNavButton, modifierReservation, supprimerReservation et les classes internes restent inchangés) ...

    private JButton createNavButton(String text) {
        JButton btn = new JButton(text);
        btn.setFont(new Font("Segoe UI", Font.BOLD, 14));
        btn.setBackground(new Color(245, 235, 225, 200));
        btn.setForeground(THEME_BROWN_DARK);
        btn.setFocusPainted(false);
        btn.setBorderPainted(false);
        btn.setCursor(new Cursor(Cursor.HAND_CURSOR));
        btn.setPreferredSize(new Dimension(100, 35));
        btn.addMouseListener(new MouseAdapter() {
            public void mouseEntered(MouseEvent e) { btn.setBackground(new Color(220, 205, 190, 230)); }
            public void mouseExited(MouseEvent e) { btn.setBackground(new Color(245, 235, 225, 200)); }
        });
        return btn;
    }

    private void modifierReservation(int reservationId) {
        try {
            IGestionHotel hotel = (IGestionHotel) Naming.lookup("rmi://localhost:1099/gestionHotel");
            Reservation res = hotel.rechercherReservation(reservationId);
            if (res == null) return;
            JDialog dialog = new JDialog(this, "Mise à jour Réservation #" + reservationId, true);
            dialog.setSize(400, 420);
            dialog.setLocationRelativeTo(this);
            dialog.getContentPane().setBackground(THEME_CREAM);
            dialog.setLayout(new BorderLayout());
            JPanel formPanel = new JPanel(new GridLayout(5, 2, 10, 15));
            formPanel.setBorder(new EmptyBorder(20, 20, 20, 20));
            formPanel.setBackground(THEME_CREAM);
            JTextField txtC = new JTextField(String.valueOf(res.getIdClient()));
            txtC.setEditable(false);
            txtC.setBackground(new Color(230, 230, 230));
            JTextField txtCh = new JTextField(String.valueOf(res.getIdChambre()));
            txtCh.setEditable(false);
            txtCh.setBackground(new Color(230, 230, 230));
            JTextField txtD = new JTextField(res.getDateDebut().toString());
            JTextField txtF = new JTextField(res.getDateFin().toString());
            String[] statusOptions = {"En attente", "Confirmée", "Payée", "Annulée"};
            JComboBox<String> comboS = new JComboBox<>(statusOptions);
            comboS.setSelectedItem(res.getStatut() != null ? res.getStatut() : "En attente");
            comboS.setBackground(Color.WHITE);
            formPanel.add(new JLabel("ID Client :")); formPanel.add(txtC);
            formPanel.add(new JLabel("ID Chambre :")); formPanel.add(txtCh);
            formPanel.add(new JLabel("Début :")); formPanel.add(txtD);
            formPanel.add(new JLabel("Fin :")); formPanel.add(txtF);
            formPanel.add(new JLabel("Statut :")); formPanel.add(comboS);
            JPanel btnPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT));
            btnPanel.setBackground(THEME_CREAM);
            JButton btnSave = new JButton("Enregistrer");
            btnSave.setBackground(THEME_WOOD); btnSave.setForeground(Color.WHITE);
            JButton btnCancel = new JButton("Annuler");
            btnCancel.setBackground(Color.GRAY); btnCancel.setForeground(Color.WHITE);
            btnSave.addActionListener(e -> {
                try {
                    int cId = Integer.parseInt(txtC.getText().trim());
                    int chId = Integer.parseInt(txtCh.getText().trim());
                    LocalDate dD = LocalDate.parse(txtD.getText().trim());
                    LocalDate dF = LocalDate.parse(txtF.getText().trim());
                    String newStatut = (String) comboS.getSelectedItem();
                    Reservation upRes = new Reservation(reservationId, cId, chId, dD, dF, newStatut);
                    if (hotel.modifierReservation(upRes)) {
                        JOptionPane.showMessageDialog(dialog, "Statut mis à jour avec succès.");
                        afficherReservations();
                        dialog.dispose();
                    } else {
                        JOptionPane.showMessageDialog(dialog, "Erreur lors de la mise à jour.", "Erreur", JOptionPane.ERROR_MESSAGE);
                    }
                } catch (Exception ex) {
                    JOptionPane.showMessageDialog(dialog, "Données invalides : " + ex.getMessage());
                }
            });
            btnCancel.addActionListener(e -> dialog.dispose());
            btnPanel.add(btnCancel); btnPanel.add(btnSave);
            dialog.add(formPanel, BorderLayout.CENTER); dialog.add(btnPanel, BorderLayout.SOUTH);
            dialog.setVisible(true);
        } catch (Exception e) { e.printStackTrace(); }
    }

    private void supprimerReservation(int reservationId) {
        int confirm = JOptionPane.showConfirmDialog(this, "Supprimer la réservation #" + reservationId + " ?", "Confirmation", JOptionPane.YES_NO_OPTION);
        if (confirm == JOptionPane.YES_OPTION) {
            try {
                IGestionHotel hotel = (IGestionHotel) Naming.lookup("rmi://localhost:1099/gestionHotel");
                if (hotel.supprimerReservation(reservationId)) {
                    JOptionPane.showMessageDialog(this, "Réservation supprimée.");
                    afficherReservations();
                } else {
                    JOptionPane.showMessageDialog(this, "Erreur lors de la suppression.");
                }
            } catch (Exception e) { e.printStackTrace(); }
        }
    }

    class ButtonRenderer extends JButton implements TableCellRenderer {
        private boolean isEdit;
        public ButtonRenderer(boolean isEdit) { setOpaque(true); this.isEdit = isEdit; setFont(new Font("Segoe UI", Font.BOLD, 12)); }
        public Component getTableCellRendererComponent(JTable table, Object value, boolean isSelected, boolean hasFocus, int row, int column) {
            if (isEdit) { setText("Modifier"); setBackground(new Color(184, 134, 11)); setForeground(Color.WHITE); }
            else { setText("Supprimer"); setBackground(new Color(165, 42, 42)); setForeground(Color.WHITE); }
            return this;
        }
    }

    class ButtonEditor extends DefaultCellEditor {
        protected JButton button; private boolean isEdit; private int currentRow;
        public ButtonEditor(JCheckBox checkBox, boolean isEdit) {
            super(checkBox); this.isEdit = isEdit; button = new JButton(); button.setOpaque(true);
            button.addActionListener(e -> fireEditingStopped());
        }
        public Component getTableCellEditorComponent(JTable table, Object value, boolean isSelected, int row, int column) {
            currentRow = row;
            if (isEdit) { button.setText("Modifier"); button.setBackground(new Color(184, 134, 11)); }
            else { button.setText("Supprimer"); button.setBackground(new Color(165, 42, 42)); }
            return button;
        }
        public Object getCellEditorValue() {
            int id = (int) tableModel.getValueAt(currentRow, 0);
            if (isEdit) SwingUtilities.invokeLater(() -> modifierReservation(id));
            else SwingUtilities.invokeLater(() -> supprimerReservation(id));
            return "";
        }
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            try { new GestionReservations(1); } catch (Exception e) { e.printStackTrace(); }
        });
    }
}