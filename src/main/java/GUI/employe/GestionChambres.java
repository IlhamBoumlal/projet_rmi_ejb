package GUI.employe;

import GUI.PageHome;
import models.Chambre;
import serveur.IGestionHotel;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.border.TitledBorder;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.DefaultTableModel;
import javax.swing.table.JTableHeader;
import javax.swing.table.TableCellRenderer;
import java.awt.*;
import java.awt.event.KeyAdapter;
import java.awt.event.KeyEvent;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.net.MalformedURLException;
import java.rmi.Naming;
import java.rmi.NotBoundException;
import java.rmi.RemoteException;
import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

public class GestionChambres extends JFrame {

    private JTable table;
    private DefaultTableModel tableModel;
    private JTextField txtType, txtPrix;
    private JTextField txtSearch;
    private JCheckBox checkDisponibilite;
    private JButton btnAjouter, btnHome, btnBack, btnRefresh;
    private int employeeId;

    private List<Chambre> currentChambresList;

    // AJOUT : Connexion RMI partagée
    private IGestionHotel hotel;

    // --- PALETTE DE COULEURS (THEME BOIS & SABLE) ---
    private final Color THEME_BROWN_DARK = new Color(60, 45, 35);
    private final Color THEME_SAND = new Color(230, 215, 195, 240);
    private final Color THEME_WOOD = new Color(139, 69, 19);
    private final Color THEME_CREAM = new Color(245, 235, 225);
    private final Color THEME_OVERLAY = new Color(0, 0, 0, 60);

    public GestionChambres(int employeeId) throws MalformedURLException, NotBoundException, RemoteException {
        this.employeeId = employeeId;

        // CORRECTION 1 : Initialiser la connexion RMI une seule fois
        try {
            this.hotel = (IGestionHotel) Naming.lookup("rmi://localhost:1099/gestionHotel");
            System.out.println("✓ Connexion RMI établie avec succès");
        } catch (Exception e) {
            e.printStackTrace();
            JOptionPane.showMessageDialog(null,
                    "Erreur de connexion au serveur RMI.\nAssurez-vous que le serveur est démarré.",
                    "Erreur", JOptionPane.ERROR_MESSAGE);
            System.exit(1);
        }

        setTitle("Système de Gestion Hôtelière - Chambres");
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
        headerPanel.setBackground(new Color(60, 45, 35, 220));
        headerPanel.setBorder(new EmptyBorder(15, 25, 15, 25));

        JLabel titleLabel = new JLabel("Gestion des Chambres");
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
        contentPanel.setBorder(new EmptyBorder(20, 20, 20, 20));

        // --- A. Formulaire d'Ajout (Gauche) ---
        JPanel formPanel = new JPanel(new GridBagLayout());
        formPanel.setBackground(THEME_SAND);

        TitledBorder titledBorder = BorderFactory.createTitledBorder(
                BorderFactory.createLineBorder(THEME_BROWN_DARK, 1),
                " Nouvelle Chambre ",
                TitledBorder.DEFAULT_JUSTIFICATION,
                TitledBorder.DEFAULT_POSITION,
                new Font("Segoe UI", Font.BOLD, 16),
                THEME_BROWN_DARK
        );
        formPanel.setBorder(BorderFactory.createCompoundBorder(titledBorder, new EmptyBorder(10, 10, 10, 10)));
        formPanel.setPreferredSize(new Dimension(340, 0));

        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(10, 15, 5, 15);
        gbc.fill = GridBagConstraints.HORIZONTAL;
        gbc.gridx = 0;

        txtType = addFormField(formPanel, "Type de chambre :", gbc, 0);
        txtPrix = addFormField(formPanel, "Prix par nuit (DH) :", gbc, 2);

        gbc.gridy = 4;
        gbc.insets = new Insets(20, 15, 5, 15);
        checkDisponibilite = new JCheckBox("Disponible immédiatement");
        checkDisponibilite.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        checkDisponibilite.setForeground(THEME_BROWN_DARK);
        checkDisponibilite.setOpaque(false);
        checkDisponibilite.setFocusPainted(false);
        checkDisponibilite.setSelected(true);
        formPanel.add(checkDisponibilite, gbc);

        gbc.gridy = 5;
        gbc.insets = new Insets(30, 15, 10, 15);
        btnAjouter = new JButton("Ajouter Chambre");
        btnAjouter.setFont(new Font("Segoe UI", Font.BOLD, 15));
        btnAjouter.setBackground(THEME_WOOD);
        btnAjouter.setForeground(Color.WHITE);
        btnAjouter.setFocusPainted(false);
        btnAjouter.setBorderPainted(false);
        btnAjouter.setCursor(new Cursor(Cursor.HAND_CURSOR));
        btnAjouter.setPreferredSize(new Dimension(200, 45));

        btnAjouter.addMouseListener(new MouseAdapter() {
            public void mouseEntered(MouseEvent e) { btnAjouter.setBackground(new Color(101, 67, 33)); }
            public void mouseExited(MouseEvent e) { btnAjouter.setBackground(THEME_WOOD); }
        });

        formPanel.add(btnAjouter, gbc);
        gbc.gridy = 6; gbc.weighty = 1.0; formPanel.add(new JLabel(), gbc);

        contentPanel.add(formPanel, BorderLayout.WEST);

        // --- B. Section Tableau (Centre) ---
        JPanel tableContainer = new JPanel(new BorderLayout(0, 10));
        tableContainer.setOpaque(false);

        // -- Barre de recherche et Refresh --
        JPanel searchPanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 10));
        searchPanel.setBackground(THEME_SAND);
        searchPanel.setBorder(BorderFactory.createLineBorder(THEME_BROWN_DARK, 1));

        JLabel lblSearch = new JLabel("Filtrer (Type) : ");
        lblSearch.setFont(new Font("Segoe UI", Font.BOLD, 14));
        lblSearch.setForeground(THEME_BROWN_DARK);

        txtSearch = new JTextField(15);
        styleTextField(txtSearch);

        JButton btnRechercher = new JButton("🔍");
        btnRechercher.setBackground(THEME_BROWN_DARK);
        btnRechercher.setForeground(Color.WHITE);
        btnRechercher.setFocusPainted(false);
        btnRechercher.setBorderPainted(false);
        btnRechercher.setPreferredSize(new Dimension(50, 35));
        btnRechercher.setCursor(new Cursor(Cursor.HAND_CURSOR));

        btnRefresh = new JButton("Actualiser");
        btnRefresh.setFont(new Font("Segoe UI", Font.BOLD, 12));
        btnRefresh.setBackground(new Color(93, 64, 55));
        btnRefresh.setForeground(Color.WHITE);
        btnRefresh.setFocusPainted(false);
        btnRefresh.setBorderPainted(false);
        btnRefresh.setPreferredSize(new Dimension(100, 35));
        btnRefresh.setCursor(new Cursor(Cursor.HAND_CURSOR));

        searchPanel.add(lblSearch);
        searchPanel.add(txtSearch);
        searchPanel.add(btnRechercher);
        searchPanel.add(btnRefresh);

        tableContainer.add(searchPanel, BorderLayout.NORTH);

        // -- Tableau --
        String[] columnNames = {"N°", "Type", "Prix", "Disponibilité", "Modifier", "Supprimer"};
        tableModel = new DefaultTableModel(columnNames, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return column >= 4;
            }
        };

        table = new JTable(tableModel);
        styleTable(table);

        // CORRECTION : Configurer les renderers APRÈS avoir ajouté des données
        // pour éviter les erreurs de colonnes introuvables

        JScrollPane scrollPane = new JScrollPane(table);
        scrollPane.setBorder(BorderFactory.createLineBorder(THEME_BROWN_DARK, 1));
        scrollPane.getViewport().setBackground(THEME_CREAM);
        scrollPane.setPreferredSize(new Dimension(650, 500)); // IMPORTANT : Taille minimale

        tableContainer.add(scrollPane, BorderLayout.CENTER);
        contentPanel.add(tableContainer, BorderLayout.CENTER);

        mainPanel.add(contentPanel, BorderLayout.CENTER);
        add(mainPanel);

        // =========================================================================
        // 4. LISTENERS
        // =========================================================================

        btnHome.addActionListener(e -> { new PageHome(); dispose(); });
        btnBack.addActionListener(e -> { new Fonctions(employeeId); dispose(); });

        btnAjouter.addActionListener(e -> ajouterChambre());

        btnRechercher.addActionListener(e -> filtrerChambres());
        txtSearch.addKeyListener(new KeyAdapter() {
            @Override
            public void keyPressed(KeyEvent e) {
                if(e.getKeyCode() == KeyEvent.VK_ENTER) filtrerChambres();
            }
        });

        btnRefresh.addActionListener(e -> {
            txtSearch.setText("");
            afficherChambres();
        });

        // CORRECTION : Chargement initial AVANT de rendre visible
        System.out.println("🚀 Démarrage de l'interface...");
        afficherChambres();

        // CORRECTION : Configurer les boutons APRÈS le chargement des données
        configurerBoutonsTableau();

        setVisible(true);
        System.out.println("✅ Interface prête");
    }

    // -------------------------------------------------------------------------
    // HELPERS STYLE
    // -------------------------------------------------------------------------

    private void styleTextField(JTextField tf) {
        tf.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        tf.setBackground(Color.WHITE);
        tf.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(new Color(160, 140, 120)),
                BorderFactory.createEmptyBorder(5, 5, 5, 5)
        ));
        tf.setPreferredSize(new Dimension(200, 35));
    }

    private JTextField addFormField(JPanel panel, String labelText, GridBagConstraints gbc, int yPos) {
        gbc.gridy = yPos;
        JLabel label = new JLabel(labelText);
        label.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        label.setForeground(THEME_BROWN_DARK);
        panel.add(label, gbc);
        gbc.gridy = yPos + 1;
        JTextField textField = new JTextField();
        styleTextField(textField);
        panel.add(textField, gbc);
        return textField;
    }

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

    private void styleTable(JTable table) {
        table.setRowHeight(40);
        table.setShowVerticalLines(false);
        table.setIntercellSpacing(new Dimension(0, 0));
        table.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        table.setSelectionBackground(new Color(230, 215, 195));
        table.setSelectionForeground(Color.BLACK);

        JTableHeader header = table.getTableHeader();
        header.setFont(new Font("Segoe UI", Font.BOLD, 14));
        header.setBackground(THEME_BROWN_DARK);
        header.setForeground(Color.WHITE);
        header.setOpaque(true);
        header.setBorder(BorderFactory.createMatteBorder(0, 0, 2, 0, THEME_WOOD));

        DefaultTableCellRenderer centerRenderer = new DefaultTableCellRenderer();
        centerRenderer.setHorizontalAlignment(JLabel.CENTER);
        for (int i = 0; i < 4; i++) {
            table.getColumnModel().getColumn(i).setCellRenderer(centerRenderer);
        }
    }

    // -------------------------------------------------------------------------
    // LOGIQUE MÉTIER - CORRECTIONS PRINCIPALES
    // -------------------------------------------------------------------------

    private void afficherChambres() {
        try {
            System.out.println("📋 Chargement des chambres...");

            // Vérifier la connexion
            if (hotel == null) {
                System.err.println("❌ Connexion RMI nulle!");
                JOptionPane.showMessageDialog(this,
                        "Erreur: Connexion au serveur perdue",
                        "Erreur", JOptionPane.ERROR_MESSAGE);
                return;
            }

            currentChambresList = hotel.listerChambres();

            if (currentChambresList == null) {
                System.err.println("❌ Liste retournée nulle!");
                currentChambresList = new ArrayList<>();
            }

            System.out.println("✓ " + currentChambresList.size() + " chambre(s) récupérée(s)");

            // Afficher les détails dans la console
            for (Chambre c : currentChambresList) {
                System.out.println("  - ID:" + c.getId() + " | Type:" + c.getType() +
                        " | Prix:" + c.getPrix() + " | Dispo:" + c.isDisponible());
            }

            remplirTable(currentChambresList);

        } catch (Exception e) {
            System.err.println("❌ ERREUR dans afficherChambres:");
            e.printStackTrace();
            JOptionPane.showMessageDialog(this,
                    "Erreur lors du chargement des chambres:\n" + e.getMessage(),
                    "Erreur", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void filtrerChambres() {
        if (currentChambresList == null) return;
        String keyword = txtSearch.getText().trim().toLowerCase();
        if (keyword.isEmpty()) {
            remplirTable(currentChambresList);
        } else {
            List<Chambre> filtered = currentChambresList.stream()
                    .filter(c -> c.getType().toLowerCase().contains(keyword))
                    .collect(Collectors.toList());
            remplirTable(filtered);
        }
    }

    private void remplirTable(List<Chambre> chambres) {
        // CORRECTION : Nettoyer complètement le modèle
        while (tableModel.getRowCount() > 0) {
            tableModel.removeRow(0);
        }

        System.out.println("📊 Remplissage du tableau avec " + chambres.size() + " chambre(s)");

        if (chambres.isEmpty()) {
            System.out.println("⚠️ Aucune chambre à afficher");
            return;
        }

        for (Chambre c : chambres) {
            Object[] row = new Object[]{
                    c.getId(),
                    c.getType(),
                    c.getPrix() + " DH",
                    c.isDisponible() ? "Oui" : "Non",
                    "MODIFIER",
                    "SUPPRIMER"
            };
            tableModel.addRow(row);
            System.out.println("  → Ajout ligne: ID=" + c.getId() + ", Type=" + c.getType());
        }

        // CORRECTION : Forcer le rafraîchissement complet
        tableModel.fireTableDataChanged();
        table.revalidate();
        table.repaint();

        System.out.println("✅ Tableau mis à jour : " + tableModel.getRowCount() + " ligne(s)");
    }

    // NOUVELLE MÉTHODE : Configurer les boutons après le chargement des données
    private void configurerBoutonsTableau() {
        try {
            table.getColumn("Modifier").setCellRenderer(new ButtonRenderer(true));
            table.getColumn("Supprimer").setCellRenderer(new ButtonRenderer(false));
            table.getColumn("Modifier").setCellEditor(new ButtonEditor(new JCheckBox(), true));
            table.getColumn("Supprimer").setCellEditor(new ButtonEditor(new JCheckBox(), false));
            System.out.println("✓ Boutons du tableau configurés");
        } catch (Exception e) {
            System.err.println("⚠️ Erreur lors de la configuration des boutons: " + e.getMessage());
        }
    }

    // CORRECTION 2 : Amélioration de la méthode ajouterChambre
    private void ajouterChambre() {
        String type = txtType.getText().trim();
        String prixStr = txtPrix.getText().trim();

        // Validation des champs
        if (type.isEmpty() || prixStr.isEmpty()) {
            JOptionPane.showMessageDialog(this,
                    "Veuillez remplir tous les champs.",
                    "Attention", JOptionPane.WARNING_MESSAGE);
            return;
        }

        try {
            double prix = Double.parseDouble(prixStr);

            if (prix <= 0) {
                JOptionPane.showMessageDialog(this,
                        "Le prix doit être supérieur à 0.",
                        "Erreur", JOptionPane.ERROR_MESSAGE);
                return;
            }

            boolean disponible = checkDisponibilite.isSelected();

            System.out.println("➕ Ajout de la chambre : Type=" + type + ", Prix=" + prix + ", Disponible=" + disponible);

            // CORRECTION : Utiliser la connexion RMI partagée
            Chambre nouvelleChambre = new Chambre(0, type, prix, disponible);
            Chambre chambreAjoutee = hotel.ajouterChambre(nouvelleChambre);

            if (chambreAjoutee != null && chambreAjoutee.getId() > 0) {
                System.out.println("✓ Chambre ajoutée avec ID: " + chambreAjoutee.getId());
                JOptionPane.showMessageDialog(this,
                        "Chambre ajoutée avec succès.\nID: " + chambreAjoutee.getId(),
                        "Succès", JOptionPane.INFORMATION_MESSAGE);

                // Recharger la liste
                afficherChambres();
                clearFields();
            } else {
                throw new Exception("L'ajout a échoué - ID non généré");
            }

        } catch (NumberFormatException e) {
            JOptionPane.showMessageDialog(this,
                    "Le prix doit être un nombre valide.",
                    "Erreur", JOptionPane.ERROR_MESSAGE);
        } catch (Exception e) {
            e.printStackTrace();
            JOptionPane.showMessageDialog(this,
                    "Erreur lors de l'ajout:\n" + e.getMessage(),
                    "Erreur", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void modifierChambre(int id) {
        try {
            Chambre chambreActuelle = hotel.findById(id);

            if (chambreActuelle == null) {
                JOptionPane.showMessageDialog(this,
                        "Chambre introuvable.",
                        "Erreur", JOptionPane.ERROR_MESSAGE);
                return;
            }

            JDialog dialog = new JDialog(this, "Modifier la chambre N°" + id, true);
            dialog.setSize(400, 350);
            dialog.setLocationRelativeTo(this);
            dialog.getContentPane().setBackground(THEME_CREAM);
            dialog.setLayout(new BorderLayout());

            JPanel formPanel = new JPanel(new GridLayout(4, 2, 10, 20));
            formPanel.setBorder(new EmptyBorder(20, 20, 20, 20));
            formPanel.setBackground(THEME_CREAM);

            JTextField editType = new JTextField(chambreActuelle.getType());
            JTextField editPrix = new JTextField(String.valueOf(chambreActuelle.getPrix()));
            JCheckBox editDispo = new JCheckBox("Disponible", chambreActuelle.isDisponible());
            editDispo.setBackground(THEME_CREAM);

            formPanel.add(new JLabel("Type :")); formPanel.add(editType);
            formPanel.add(new JLabel("Prix :")); formPanel.add(editPrix);
            formPanel.add(new JLabel("Statut :")); formPanel.add(editDispo);

            JPanel btnPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT));
            btnPanel.setBackground(THEME_CREAM);

            JButton btnSave = new JButton("Enregistrer");
            btnSave.setBackground(THEME_WOOD); btnSave.setForeground(Color.WHITE);
            JButton btnCancel = new JButton("Annuler");
            btnCancel.setBackground(Color.GRAY); btnCancel.setForeground(Color.WHITE);

            btnSave.addActionListener(e -> {
                try {
                    String newType = editType.getText().trim();
                    String newPrixStr = editPrix.getText().trim();

                    if (newType.isEmpty() || newPrixStr.isEmpty()) {
                        JOptionPane.showMessageDialog(dialog,
                                "Tous les champs sont requis.",
                                "Attention", JOptionPane.WARNING_MESSAGE);
                        return;
                    }

                    double newPrix = Double.parseDouble(newPrixStr);
                    boolean newStatut = editDispo.isSelected();

                    Chambre updatedChambre = new Chambre(id, newType, newPrix, newStatut);

                    if(hotel.modifierChambre(updatedChambre)) {
                        JOptionPane.showMessageDialog(dialog,
                                "Chambre modifiée avec succès !",
                                "Succès", JOptionPane.INFORMATION_MESSAGE);
                        afficherChambres();
                        dialog.dispose();
                    } else {
                        JOptionPane.showMessageDialog(dialog,
                                "Erreur lors de la modification.",
                                "Erreur", JOptionPane.ERROR_MESSAGE);
                    }
                } catch (NumberFormatException ex) {
                    JOptionPane.showMessageDialog(dialog,
                            "Le prix doit être un nombre valide.",
                            "Erreur", JOptionPane.ERROR_MESSAGE);
                } catch (Exception ex) {
                    ex.printStackTrace();
                    JOptionPane.showMessageDialog(dialog,
                            "Erreur: " + ex.getMessage(),
                            "Erreur", JOptionPane.ERROR_MESSAGE);
                }
            });

            btnCancel.addActionListener(e -> dialog.dispose());
            btnPanel.add(btnCancel); btnPanel.add(btnSave);
            dialog.add(formPanel, BorderLayout.CENTER); dialog.add(btnPanel, BorderLayout.SOUTH);
            dialog.setVisible(true);

        } catch (Exception e) {
            e.printStackTrace();
            JOptionPane.showMessageDialog(this,
                    "Erreur: " + e.getMessage(),
                    "Erreur", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void supprimerChambre(int numero) {
        int confirm = JOptionPane.showConfirmDialog(this,
                "Supprimer la chambre N°" + numero + " ?\nCette action est irréversible.",
                "Confirmation", JOptionPane.YES_NO_OPTION, JOptionPane.WARNING_MESSAGE);

        if (confirm != JOptionPane.YES_OPTION) return;

        try {
            if (hotel.supprimerChambre(numero)) {
                JOptionPane.showMessageDialog(this,
                        "Chambre supprimée avec succès.",
                        "Succès", JOptionPane.INFORMATION_MESSAGE);
                afficherChambres();
            } else {
                JOptionPane.showMessageDialog(this,
                        "Impossible de supprimer la chambre.\n(Réservations en cours ?)",
                        "Erreur", JOptionPane.ERROR_MESSAGE);
            }
        } catch (Exception e) {
            e.printStackTrace();
            JOptionPane.showMessageDialog(this,
                    "Erreur: " + e.getMessage(),
                    "Erreur", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void clearFields() {
        txtType.setText("");
        txtPrix.setText("");
        checkDisponibilite.setSelected(true);
    }

    // -------------------------------------------------------------------------
    // CLASSES INTERNES
    // -------------------------------------------------------------------------

    class ButtonRenderer extends JButton implements TableCellRenderer {
        private boolean isEdit;
        public ButtonRenderer(boolean isEdit) {
            setOpaque(true); this.isEdit = isEdit; setFont(new Font("Segoe UI", Font.BOLD, 12));
        }
        public Component getTableCellRendererComponent(JTable table, Object value, boolean isSelected, boolean hasFocus, int row, int column) {
            if (isEdit) {
                setText("Modifier");
                setBackground(new Color(184, 134, 11));
                setForeground(Color.WHITE);
            } else {
                setText("Supprimer");
                setBackground(new Color(165, 42, 42));
                setForeground(Color.WHITE);
            }
            return this;
        }
    }

    class ButtonEditor extends DefaultCellEditor {
        protected JButton button;
        private boolean isEdit;
        private int currentRow;

        public ButtonEditor(JCheckBox checkBox, boolean isEdit) {
            super(checkBox);
            this.isEdit = isEdit;
            button = new JButton();
            button.setOpaque(true);
            button.addActionListener(e -> fireEditingStopped());
        }

        public Component getTableCellEditorComponent(JTable table, Object value, boolean isSelected, int row, int column) {
            currentRow = row;
            if (isEdit) {
                button.setText("Modifier");
                button.setBackground(new Color(184, 134, 11));
            } else {
                button.setText("Supprimer");
                button.setBackground(new Color(165, 42, 42));
            }
            return button;
        }

        public Object getCellEditorValue() {
            int id = (int) tableModel.getValueAt(currentRow, 0);
            if (isEdit) {
                SwingUtilities.invokeLater(() -> modifierChambre(id));
            } else {
                SwingUtilities.invokeLater(() -> supprimerChambre(id));
            }
            return "";
        }
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            try {
                new GestionChambres(1);
            } catch (Exception e) {
                e.printStackTrace();
                JOptionPane.showMessageDialog(null,
                        "Erreur fatale:\n" + e.getMessage(),
                        "Erreur", JOptionPane.ERROR_MESSAGE);
            }
        });
    }
}