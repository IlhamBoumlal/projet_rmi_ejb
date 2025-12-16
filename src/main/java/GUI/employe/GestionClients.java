package GUI.employe;

import models.Client;
import models.Reservation; // Import nécessaire pour l'historique
import serveur.IGestionHotel;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.border.TitledBorder;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.DefaultTableModel;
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
import java.util.List;

public class GestionClients extends JFrame {

    private JTable table;
    private DefaultTableModel tableModel;
    private JScrollPane scrollPane;
    private JPanel tableWrapper;
    private JTextField txtNom, txtPrenom, txtEmail, txtTelephone, txtPassword;
    private JTextField txtSearch;
    private JButton btnAjouter, btnHome, btnBack, btnRefresh;
    private int employeeId;

    // --- PALETTE DE COULEURS ---
    private final Color THEME_BROWN_DARK = new Color(60, 45, 35);
    private final Color THEME_SAND = new Color(230, 215, 195, 240);
    private final Color THEME_WOOD = new Color(139, 69, 19);
    private final Color THEME_CREAM = new Color(245, 235, 225);
    private final Color THEME_OVERLAY = new Color(0, 0, 0, 60);
    private final Color THEME_INFO = new Color(41, 128, 185); // Bleu pour le bouton Historique

    public GestionClients(int employeeId) throws MalformedURLException, NotBoundException, RemoteException {
        this.employeeId = employeeId;

        setTitle("Système de Gestion Hôtelière - Clients");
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

        JLabel titleLabel = new JLabel("Gestion des Clients");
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
                BorderFactory.createLineBorder(THEME_BROWN_DARK, 1), " Nouveau Client ",
                TitledBorder.DEFAULT_JUSTIFICATION, TitledBorder.DEFAULT_POSITION,
                new Font("Segoe UI", Font.BOLD, 16), THEME_BROWN_DARK
        );
        formPanel.setBorder(BorderFactory.createCompoundBorder(titledBorder, new EmptyBorder(10, 10, 10, 10)));
        formPanel.setPreferredSize(new Dimension(340, 0));

        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(10, 15, 5, 15);
        gbc.fill = GridBagConstraints.HORIZONTAL;
        gbc.gridx = 0;

        txtNom = addFormField(formPanel, "Nom :", gbc, 0);
        txtPrenom = addFormField(formPanel, "Prénom :", gbc, 2);
        txtEmail = addFormField(formPanel, "Email :", gbc, 4);
        txtTelephone = addFormField(formPanel, "Téléphone :", gbc, 6);

        gbc.gridy = 8;
        JLabel lblPass = new JLabel("Mot de passe :");
        lblPass.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        lblPass.setForeground(THEME_BROWN_DARK);
        formPanel.add(lblPass, gbc);

        gbc.gridy = 9;
        txtPassword = new JPasswordField();
        styleTextField(txtPassword);
        formPanel.add(txtPassword, gbc);

        gbc.gridy = 10; gbc.insets = new Insets(30, 15, 10, 15);
        btnAjouter = new JButton("Enregistrer Client");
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
        gbc.gridy = 11; gbc.weighty = 1.0; formPanel.add(new JLabel(), gbc);

        contentPanel.add(formPanel, BorderLayout.WEST);

        // --- B. Section Tableau (Centre/Droite) ---
        JPanel rightPanel = new JPanel(new BorderLayout(0, 10));
        rightPanel.setOpaque(false);

        // -- Barre de recherche --
        JPanel searchPanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 10));
        searchPanel.setBackground(THEME_SAND);
        searchPanel.setBorder(BorderFactory.createLineBorder(THEME_BROWN_DARK, 1));
        JLabel lblSearch = new JLabel("Rechercher : ");
        lblSearch.setFont(new Font("Segoe UI", Font.BOLD, 14));
        lblSearch.setForeground(THEME_BROWN_DARK);
        txtSearch = new JTextField(15);
        styleTextField(txtSearch);
        JButton btnRechercher = new JButton("🔍");
        btnRechercher.setBackground(THEME_BROWN_DARK); btnRechercher.setForeground(Color.WHITE);
        btnRechercher.setPreferredSize(new Dimension(50, 35));
        btnRefresh = new JButton("Actualiser");
        btnRefresh.setFont(new Font("Segoe UI", Font.BOLD, 12));
        btnRefresh.setBackground(new Color(93, 64, 55));
        btnRefresh.setForeground(Color.WHITE);
        btnRefresh.setPreferredSize(new Dimension(100, 35));

        searchPanel.add(lblSearch); searchPanel.add(txtSearch);
        searchPanel.add(btnRechercher); searchPanel.add(btnRefresh);

        rightPanel.add(searchPanel, BorderLayout.NORTH);

        // --- NOUVEAU : Ajout de la colonne "Historique" ---
        String[] columnNames = {"ID", "Nom", "Prénom", "Email", "Téléphone", "Historique", "Modifier", "Supprimer"};
        tableModel = new DefaultTableModel(columnNames, 0) {
            @Override
            public boolean isCellEditable(int row, int column) { return column >= 5; } // Colonnes 5, 6, 7 éditables (Boutons)
        };

        table = new JTable(tableModel);
        styleTable(table);

        // --- NOUVEAU : Configuration du bouton Historique ---
        table.getColumn("Historique").setCellRenderer(new ButtonRenderer("Historique"));
        table.getColumn("Historique").setCellEditor(new ButtonEditor(new JCheckBox(), "Historique"));

        table.getColumn("Modifier").setCellRenderer(new ButtonRenderer("Modifier"));
        table.getColumn("Supprimer").setCellRenderer(new ButtonRenderer("Supprimer"));
        table.getColumn("Modifier").setCellEditor(new ButtonEditor(new JCheckBox(), "Modifier"));
        table.getColumn("Supprimer").setCellEditor(new ButtonEditor(new JCheckBox(), "Supprimer"));

        scrollPane = new JScrollPane(table);
        scrollPane.setBorder(BorderFactory.createLineBorder(THEME_BROWN_DARK, 1));
        scrollPane.getViewport().setBackground(THEME_CREAM);

        // Wrapper pour redimensionnement
        tableWrapper = new JPanel(new GridBagLayout());
        tableWrapper.setOpaque(false);
        GridBagConstraints gbTable = new GridBagConstraints();
        gbTable.gridx = 0; gbTable.gridy = 0;
        gbTable.weightx = 1.0; gbTable.weighty = 1.0;
        gbTable.fill = GridBagConstraints.HORIZONTAL;
        gbTable.anchor = GridBagConstraints.NORTH;

        tableWrapper.add(scrollPane, gbTable);
        rightPanel.add(tableWrapper, BorderLayout.CENTER);

        contentPanel.add(rightPanel, BorderLayout.CENTER);
        mainPanel.add(contentPanel, BorderLayout.CENTER);
        add(mainPanel);

        // Listeners
        btnHome.addActionListener(e -> { new Fonctions(employeeId); dispose(); });
        btnBack.addActionListener(e -> { new AuthentificationEmployee(); dispose(); });
        btnAjouter.addActionListener(e -> { try { ajouterClient(); } catch (Exception ex) { ex.printStackTrace(); } });
        btnRechercher.addActionListener(e -> rechercherClients());
        btnRefresh.addActionListener(e -> { txtSearch.setText(""); try { afficherClients(); } catch (Exception ex) { ex.printStackTrace(); } });
        txtSearch.addKeyListener(new KeyAdapter() { public void keyPressed(KeyEvent e) { if(e.getKeyCode() == KeyEvent.VK_ENTER) rechercherClients(); } });

        afficherClients();
        setVisible(true);
    }

    // --- NOUVEAU : Méthode pour afficher l'historique dans une fenêtre (JDialog) ---
    private void voirHistorique(int clientId) {
        try {
            IGestionHotel hotel = (IGestionHotel) Naming.lookup("rmi://localhost:1099/gestionHotel");

            // Récupérer le client pour le titre
            Client c = hotel.rechercherClient(clientId);
            List<Reservation> reservations = hotel.listerReservationsParClient(clientId);

            JDialog dialog = new JDialog(this, "Historique - " + c.getPrenom() + " " + c.getNom(), true);
            dialog.setSize(800, 500);
            dialog.setLocationRelativeTo(this);
            dialog.getContentPane().setBackground(THEME_CREAM);

            // En-tête de la popup
            JPanel header = new JPanel(new FlowLayout(FlowLayout.LEFT));
            header.setBackground(THEME_BROWN_DARK);
            JLabel lblTitre = new JLabel(" Historique des réservations");
            lblTitre.setForeground(Color.WHITE);
            lblTitre.setFont(new Font("Segoe UI", Font.BOLD, 18));
            header.add(lblTitre);

            // Tableau de l'historique
            String[] cols = {"N° Résa", "Chambre", "Date Début", "Date Fin", "Statut"};
            DefaultTableModel historyModel = new DefaultTableModel(cols, 0);
            JTable historyTable = new JTable(historyModel);

            // Style basique pour le tableau historique
            historyTable.setRowHeight(30);
            historyTable.getTableHeader().setBackground(THEME_WOOD);
            historyTable.getTableHeader().setForeground(Color.WHITE);

            // Remplissage
            if (reservations.isEmpty()) {
                historyModel.addRow(new Object[]{"-", "-", "Aucune réservation", "-", "-"});
            } else {
                for (Reservation r : reservations) {
                    historyModel.addRow(new Object[]{
                            r.getId(),
                            "Chambre " + r.getIdChambre(),
                            r.getDateDebut(),
                            r.getDateFin(),
                            r.getStatut()
                    });
                }
            }

            JScrollPane sp = new JScrollPane(historyTable);
            sp.getViewport().setBackground(THEME_CREAM);

            dialog.add(header, BorderLayout.NORTH);
            dialog.add(sp, BorderLayout.CENTER);

            // Bouton fermer
            JButton btnClose = new JButton("Fermer");
            btnClose.addActionListener(e -> dialog.dispose());
            JPanel btnPanel = new JPanel();
            btnPanel.setBackground(THEME_CREAM);
            btnPanel.add(btnClose);
            dialog.add(btnPanel, BorderLayout.SOUTH);

            dialog.setVisible(true);

        } catch (Exception e) {
            e.printStackTrace();
            JOptionPane.showMessageDialog(this, "Erreur lors du chargement de l'historique.");
        }
    }

    private void styleTextField(JTextField tf) {
        tf.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        tf.setBackground(Color.WHITE);
        tf.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(new Color(160, 140, 120)),
                BorderFactory.createEmptyBorder(5, 5, 5, 5)));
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
        table.setFillsViewportHeight(true);

        table.getTableHeader().setFont(new Font("Segoe UI", Font.BOLD, 14));
        table.getTableHeader().setBackground(THEME_BROWN_DARK);
        table.getTableHeader().setForeground(Color.WHITE);
        table.getTableHeader().setBorder(BorderFactory.createMatteBorder(0, 0, 2, 0, THEME_WOOD));

        DefaultTableCellRenderer centerRenderer = new DefaultTableCellRenderer();
        centerRenderer.setHorizontalAlignment(JLabel.CENTER);
        // Ajustement pour ne pas centrer les boutons (gérés par le renderer)
        for (int i = 0; i < table.getColumnCount() - 3; i++) {
            table.getColumnModel().getColumn(i).setCellRenderer(centerRenderer);
        }
    }

    private void rechercherClients() {
        String motCle = txtSearch.getText().trim();
        if(motCle.isEmpty()) { try { afficherClients(); } catch (Exception e) { e.printStackTrace(); } return; }
        try {
            IGestionHotel hotel = (IGestionHotel) Naming.lookup("rmi://localhost:1099/gestionHotel");
            List<Client> clients = hotel.rechercherClientsParNom(motCle);
            remplirTable(clients);
        } catch (Exception e) { e.printStackTrace(); JOptionPane.showMessageDialog(this, "Erreur recherche: " + e.getMessage()); }
    }

    private void afficherClients() throws MalformedURLException, NotBoundException, RemoteException {
        IGestionHotel hotel = (IGestionHotel) Naming.lookup("rmi://localhost:1099/gestionHotel");
        List<Client> clients = hotel.listerClients();
        remplirTable(clients);
    }

    private void remplirTable(List<Client> clients) {
        tableModel.setRowCount(0);
        for (Client c : clients) {
            tableModel.addRow(new Object[]{
                    c.getId(), c.getNom(), c.getPrenom(), c.getEmail(), c.getTelephone(),
                    "VOIR", "MODIFIER", "SUPPRIMER" // Ajout de "VOIR"
            });
        }

        int rowHeight = table.getRowHeight();
        int headerHeight = table.getTableHeader().getPreferredSize().height;
        int rowCount = tableModel.getRowCount();
        int calculatedHeight = (rowCount * rowHeight) + headerHeight + 5;
        int finalHeight = Math.max(80, Math.min(calculatedHeight, 500));
        scrollPane.setPreferredSize(new Dimension(scrollPane.getPreferredSize().width, finalHeight));

        if (tableWrapper != null) {
            tableWrapper.revalidate();
            tableWrapper.repaint();
        }
    }

    private void ajouterClient() throws MalformedURLException, NotBoundException, RemoteException {
        String nom = txtNom.getText().trim();
        String prenom = txtPrenom.getText().trim();
        String email = txtEmail.getText().trim();
        String telephone = txtTelephone.getText().trim();
        String password = new String(((JPasswordField)txtPassword).getPassword()).trim();

        if (nom.isEmpty() || email.isEmpty() || password.isEmpty() || telephone.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Veuillez remplir les champs obligatoires.", "Attention", JOptionPane.WARNING_MESSAGE);
            return;
        }

        IGestionHotel hotel = (IGestionHotel) Naming.lookup("rmi://localhost:1099/gestionHotel");
        Client newClient = new Client();
        newClient.setNom(nom); newClient.setPrenom(prenom); newClient.setEmail(email);
        newClient.setTelephone(telephone); newClient.setPassword(password);

        hotel.ajouterClient(newClient);
        JOptionPane.showMessageDialog(this, "Client ajouté avec succès.");
        afficherClients();
        clearFields();
    }

    private void modifierClient(int clientId) {
        try {
            IGestionHotel hotel = (IGestionHotel) Naming.lookup("rmi://localhost:1099/gestionHotel");
            Client clientActuel = hotel.rechercherClient(clientId);
            if (clientActuel == null) return;

            JDialog dialog = new JDialog(this, "Modifier Client", true);
            dialog.setSize(400, 450); dialog.setLocationRelativeTo(this);
            dialog.getContentPane().setBackground(THEME_CREAM); dialog.setLayout(new BorderLayout());

            JPanel formPanel = new JPanel(new GridLayout(6, 2, 10, 15));
            formPanel.setBorder(new EmptyBorder(20, 20, 20, 20)); formPanel.setBackground(THEME_CREAM);

            JTextField editNom = new JTextField(clientActuel.getNom());
            JTextField editPrenom = new JTextField(clientActuel.getPrenom());
            JTextField editEmail = new JTextField(clientActuel.getEmail());
            JTextField editTel = new JTextField(clientActuel.getTelephone());
            JTextField editPass = new JTextField();

            formPanel.add(new JLabel("Nom :")); formPanel.add(editNom);
            formPanel.add(new JLabel("Prénom :")); formPanel.add(editPrenom);
            formPanel.add(new JLabel("Email :")); formPanel.add(editEmail);
            formPanel.add(new JLabel("Téléphone :")); formPanel.add(editTel);
            formPanel.add(new JLabel("Nouveau MDP :")); formPanel.add(editPass);

            JPanel btnPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT));
            btnPanel.setBackground(THEME_CREAM);
            JButton btnSave = new JButton("Enregistrer"); btnSave.setBackground(THEME_WOOD); btnSave.setForeground(Color.WHITE);
            JButton btnCancel = new JButton("Annuler"); btnCancel.setBackground(Color.GRAY); btnCancel.setForeground(Color.WHITE);

            btnSave.addActionListener(e -> {
                try {
                    Client updated = new Client(); updated.setId(clientId);
                    updated.setNom(editNom.getText().trim()); updated.setPrenom(editPrenom.getText().trim());
                    updated.setEmail(editEmail.getText().trim()); updated.setTelephone(editTel.getText().trim());
                    String newPass = editPass.getText().trim();
                    if(!newPass.isEmpty()) updated.setPassword(newPass); else updated.setPassword(clientActuel.getPassword());

                    if (hotel.modifierClient(updated)) {
                        JOptionPane.showMessageDialog(dialog, "Client modifié.");
                        afficherClients(); dialog.dispose();
                    }
                } catch (Exception ex) { ex.printStackTrace(); }
            });
            btnCancel.addActionListener(e -> dialog.dispose());
            btnPanel.add(btnCancel); btnPanel.add(btnSave);
            dialog.add(formPanel, BorderLayout.CENTER); dialog.add(btnPanel, BorderLayout.SOUTH);
            dialog.setVisible(true);
        } catch (Exception e) { e.printStackTrace(); }
    }

    private void supprimerClient(int clientId) {
        int confirm = JOptionPane.showConfirmDialog(this, "Voulez-vous vraiment supprimer ce client ?", "Confirmation", JOptionPane.YES_NO_OPTION);
        if (confirm == JOptionPane.YES_OPTION) {
            try {
                IGestionHotel hotel = (IGestionHotel) Naming.lookup("rmi://localhost:1099/gestionHotel");
                if (hotel.supprimerClient(clientId)) {
                    JOptionPane.showMessageDialog(this, "Client supprimé."); afficherClients();
                } else { JOptionPane.showMessageDialog(this, "Impossible de supprimer (Réservations en cours ?)"); }
            } catch (Exception e) { e.printStackTrace(); }
        }
    }

    private void clearFields() { txtNom.setText(""); txtPrenom.setText(""); txtEmail.setText(""); txtTelephone.setText(""); txtPassword.setText(""); }

    // --- CLASSES INTERNES MISES À JOUR POUR GÉRER 3 BOUTONS ---

    class ButtonRenderer extends JButton implements TableCellRenderer {
        private String type;
        public ButtonRenderer(String type) {
            setOpaque(true);
            this.type = type;
            setFont(new Font("Segoe UI", Font.BOLD, 12));
        }
        public Component getTableCellRendererComponent(JTable table, Object value, boolean isSelected, boolean hasFocus, int row, int column) {
            setText(type);
            if ("Modifier".equals(type)) {
                setBackground(new Color(184, 134, 11)); // Or
                setForeground(Color.WHITE);
            } else if ("Supprimer".equals(type)) {
                setBackground(new Color(165, 42, 42)); // Rouge
                setForeground(Color.WHITE);
            } else if ("Historique".equals(type)) {
                setBackground(THEME_INFO); // Bleu
                setForeground(Color.WHITE);
            }
            return this;
        }
    }

    class ButtonEditor extends DefaultCellEditor {
        protected JButton button;
        private String type;
        private int currentRow;

        public ButtonEditor(JCheckBox checkBox, String type) {
            super(checkBox);
            this.type = type;
            button = new JButton();
            button.setOpaque(true);
            button.addActionListener(e -> fireEditingStopped());
        }

        public Component getTableCellEditorComponent(JTable table, Object value, boolean isSelected, int row, int column) {
            currentRow = row;
            button.setText(type);

            if ("Modifier".equals(type)) {
                button.setBackground(new Color(184, 134, 11));
            } else if ("Supprimer".equals(type)) {
                button.setBackground(new Color(165, 42, 42));
            } else if ("Historique".equals(type)) {
                button.setBackground(THEME_INFO);
            }
            return button;
        }

        public Object getCellEditorValue() {
            int id = (int) tableModel.getValueAt(currentRow, 0);

            if ("Modifier".equals(type)) {
                SwingUtilities.invokeLater(() -> modifierClient(id));
            } else if ("Supprimer".equals(type)) {
                SwingUtilities.invokeLater(() -> supprimerClient(id));
            } else if ("Historique".equals(type)) {
                SwingUtilities.invokeLater(() -> voirHistorique(id));
            }
            return "";
        }
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            try { new GestionClients(1); } catch (Exception e) { e.printStackTrace(); }
        });
    }
}