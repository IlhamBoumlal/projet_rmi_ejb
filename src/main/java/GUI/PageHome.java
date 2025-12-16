package GUI;

import GUI.client.AuthentificationClient;
import GUI.employe.AuthentificationEmployee;

import javax.swing.*;
import java.awt.*;

public class PageHome extends JFrame {

    public PageHome() {
        setTitle("Système de Gestion Hôtelière");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(1200, 700);
        setLocationRelativeTo(null);

        // Panel principal avec image de fond
        JPanel mainPanel = new JPanel() {
            @Override
            protected void paintComponent(Graphics g) {
                super.paintComponent(g);
                try {
                    // Charger l'image depuis resources
                    ImageIcon bgImage = new ImageIcon(getClass().getResource("/img.jpg"));
                    g.drawImage(bgImage.getImage(), 0, 0, getWidth(), getHeight(), this);

                    // Overlay semi-transparent pour améliorer la lisibilité
                    g.setColor(new Color(0, 0, 0, 100));
                    g.fillRect(0, 0, getWidth(), getHeight());
                } catch (Exception e) {
                    // Si l'image n'est pas trouvée, fond noir
                    g.setColor(new Color(20, 20, 20));
                    g.fillRect(0, 0, getWidth(), getHeight());
                }
            }
        };
        mainPanel.setLayout(null);

        // Titre
        JLabel titleLabel = new JLabel("Gestion Hôtelière");
        titleLabel.setFont(new Font("Segoe UI", Font.BOLD, 48));
        titleLabel.setForeground(Color.WHITE);
        titleLabel.setBounds(0, 150, 1200, 60);
        titleLabel.setHorizontalAlignment(SwingConstants.CENTER);
        mainPanel.add(titleLabel);

        // Sous-titre
        JLabel subtitleLabel = new JLabel("Choisissez votre profil");
        subtitleLabel.setFont(new Font("Segoe UI", Font.PLAIN, 20));
        subtitleLabel.setForeground(Color.WHITE);
        subtitleLabel.setBounds(0, 220, 1200, 30);
        subtitleLabel.setHorizontalAlignment(SwingConstants.CENTER);
        mainPanel.add(subtitleLabel);

        // Bouton Client
        JButton clientButton = new JButton("Client");
        clientButton.setFont(new Font("Segoe UI", Font.BOLD, 20));
        clientButton.setBackground(Color.WHITE);
        clientButton.setForeground(Color.BLACK);
        clientButton.setBounds(400, 350, 180, 60);
        clientButton.setFocusPainted(false);
        clientButton.setCursor(new Cursor(Cursor.HAND_CURSOR));
        clientButton.addActionListener(e -> {
            new AuthentificationClient();
            dispose();
        });
        mainPanel.add(clientButton);

        // Bouton Employé
        JButton employeeButton = new JButton("Employé");
        employeeButton.setFont(new Font("Segoe UI", Font.BOLD, 20));
        employeeButton.setBackground(Color.WHITE);
        employeeButton.setForeground(Color.BLACK);
        employeeButton.setBounds(620, 350, 180, 60);
        employeeButton.setFocusPainted(false);
        employeeButton.setCursor(new Cursor(Cursor.HAND_CURSOR));
        employeeButton.addActionListener(e -> {
            new AuthentificationEmployee();
            dispose();
        });
        mainPanel.add(employeeButton);

        add(mainPanel);
        setVisible(true);
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            try {
                UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName());
            } catch (Exception e) {
                e.printStackTrace();
            }
            new PageHome();
        });
    }
}