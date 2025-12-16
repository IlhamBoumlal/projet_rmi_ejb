package GUI.employe;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;

public class Fonctions extends JFrame {

    private int idEmploye;

    public Fonctions(int id) {
        this.idEmploye = id;

        setTitle("Espace Employé");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(1100, 700);
        setLocationRelativeTo(null);

        // 1. PANNEAU DE FOND (IMAGE)
        JPanel mainPanel = new JPanel() {
            @Override
            protected void paintComponent(Graphics g) {
                super.paintComponent(g);
                try {
                    ImageIcon bgImage = new ImageIcon(getClass().getResource("/img.jpg"));
                    g.drawImage(bgImage.getImage(), 0, 0, getWidth(), getHeight(), this);

                    // Overlay léger
                    g.setColor(new Color(0, 0, 0, 60));
                    g.fillRect(0, 0, getWidth(), getHeight());
                } catch (Exception e) {
                    g.setColor(Color.LIGHT_GRAY);
                    g.fillRect(0, 0, getWidth(), getHeight());
                }
            }
        };
        mainPanel.setLayout(new BorderLayout());

        // 2. BOUTON DÉCONNEXION (MODIFIÉ)
        JPanel topPanel = new JPanel(new FlowLayout(FlowLayout.LEFT));
        topPanel.setOpaque(false);
        topPanel.setBorder(new EmptyBorder(20, 20, 0, 0));

        JButton backButton = new JButton("← Déconnexion");
        backButton.setFont(new Font("Segoe UI", Font.BOLD, 14));

        // --- COULEURS DU BOUTON ---
        // Fond : Beige très clair / Crème (pour aller avec le marron sans être sombre)
        backButton.setBackground(new Color(245, 235, 225, 230));
        // Texte : Marron foncé (Coffee)
        backButton.setForeground(new Color(70, 50, 40));

        backButton.setPreferredSize(new Dimension(160, 45));
        backButton.setFocusPainted(false);
        backButton.setBorderPainted(false); // Retirer la bordure pour un look plus plat et moderne
        backButton.setCursor(new Cursor(Cursor.HAND_CURSOR));

        // Effet de survol pour le bouton retour
        backButton.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseEntered(MouseEvent e) {
                // Devient un peu plus foncé (Sable) au survol
                backButton.setBackground(new Color(220, 205, 190, 230));
            }

            @Override
            public void mouseExited(MouseEvent e) {
                // Revient à la couleur normale
                backButton.setBackground(new Color(245, 235, 225, 230));
            }
        });

        backButton.addActionListener(e -> {
            new AuthentificationEmployee();
            dispose();
        });
        topPanel.add(backButton);
        mainPanel.add(topPanel, BorderLayout.NORTH);

        // 3. CONTENEUR CENTRAL
        JPanel centerWrapper = new JPanel(new GridBagLayout());
        centerWrapper.setOpaque(false);

        JPanel contentPanel = new JPanel();

        // Fond du panel central : Marron clair / Sable
        contentPanel.setBackground(new Color(230, 215, 195, 240));

        contentPanel.setLayout(new BoxLayout(contentPanel, BoxLayout.Y_AXIS));
        contentPanel.setBorder(new EmptyBorder(40, 60, 40, 60));

        // Titre
        JLabel questionLabel = new JLabel("Que souhaitez-vous gérer ?", JLabel.CENTER);
        questionLabel.setFont(new Font("Segoe UI", Font.BOLD, 28));
        questionLabel.setForeground(new Color(70, 50, 40)); // Marron foncé
        questionLabel.setAlignmentX(Component.CENTER_ALIGNMENT);
        contentPanel.add(questionLabel);

        contentPanel.add(Box.createVerticalStrut(40)); // Espace

        // Grille des boutons
        JPanel buttonGrid = new JPanel(new GridLayout(1, 4, 30, 0));
        buttonGrid.setOpaque(false);

        // Création des boutons
        JButton btnClients = createMenuButton("Clients", "C:/gestionHotel_RMI_EJB/src/main/java/Makhloul/ilyas/resource/client.png");
        JButton btnReservations = createMenuButton("Réservations", "C:/gestionHotel_RMI_EJB/src/main/java/Makhloul/ilyas/resource/employee.png");
        JButton btnChambres = createMenuButton("Chambres", "C:/gestionHotel_RMI_EJB/src/main/java/Makhloul/ilyas/resource/chambre.PNG");
        JButton btnRapports = createMenuButton("Rapports", "C:/gestionHotel_RMI_EJB/src/main/java/Makhloul/ilyas/resource/rapport.png");

        // Actions
        btnClients.addActionListener(e -> ouvrirFenetre(() -> new GestionClients(id)));
        btnReservations.addActionListener(e -> ouvrirFenetre(() -> new GestionReservations(id)));
        btnChambres.addActionListener(e -> ouvrirFenetre(() -> new GestionChambres(id)));
        btnRapports.addActionListener(e -> {
            try {
                new Rapports(id);
                dispose();
            } catch (Exception ex) { ex.printStackTrace(); }
        });

        buttonGrid.add(btnClients);
        buttonGrid.add(btnReservations);
        buttonGrid.add(btnChambres);
        buttonGrid.add(btnRapports);

        contentPanel.add(buttonGrid);
        centerWrapper.add(contentPanel);
        mainPanel.add(centerWrapper, BorderLayout.CENTER);

        add(mainPanel);
        setVisible(true);
    }

    private JButton createMenuButton(String text, String iconPath) {
        JButton button = new JButton(text);
        button.setFont(new Font("Segoe UI", Font.BOLD, 15));
        button.setForeground(new Color(60, 45, 35)); // Texte marron

        try {
            ImageIcon icon = new ImageIcon(iconPath);
            Image img = icon.getImage().getScaledInstance(80, 80, Image.SCALE_SMOOTH);
            button.setIcon(new ImageIcon(img));
        } catch (Exception e) {
            System.err.println("Erreur image : " + iconPath);
        }

        button.setHorizontalTextPosition(SwingConstants.CENTER);
        button.setVerticalTextPosition(SwingConstants.BOTTOM);
        button.setFocusPainted(false);
        button.setContentAreaFilled(false);
        button.setBorderPainted(false);
        button.setCursor(new Cursor(Cursor.HAND_CURSOR));

        button.addMouseListener(new MouseAdapter() {
            public void mouseEntered(MouseEvent evt) {
                button.setForeground(new Color(139, 69, 19)); // Marron plus vif au survol
            }
            public void mouseExited(MouseEvent evt) {
                button.setForeground(new Color(60, 45, 35));
            }
        });

        return button;
    }

    @FunctionalInterface
    interface WindowCreator {
        JFrame create() throws Exception;
    }

    private void ouvrirFenetre(WindowCreator creator) {
        SwingUtilities.invokeLater(() -> {
            try {
                JFrame frame = creator.create();
                frame.setVisible(true);
            } catch (Exception ex) {
                ex.printStackTrace();
            }
        });
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> new Fonctions(1));
    }
}