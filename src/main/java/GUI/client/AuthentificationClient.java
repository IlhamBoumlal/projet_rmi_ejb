package GUI.client;

import EJBs.IAuthentification;
import EJBs.ISession;
import EJBs.Session;
import GUI.PageHome;

import javax.naming.Context;
import javax.naming.InitialContext;
import javax.swing.*;
import java.awt.*;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.util.Properties;

public class AuthentificationClient extends JFrame {

    public AuthentificationClient() {
        setTitle("Connexion Client");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(1100, 700);
        setLocationRelativeTo(null);

        // Panel principal avec image de fond
        JPanel mainPanel = new JPanel() {
            @Override
            protected void paintComponent(Graphics g) {
                super.paintComponent(g);
                try {
                    ImageIcon bgImage = new ImageIcon(getClass().getResource("/img.jpg"));
                    g.drawImage(bgImage.getImage(), 0, 0, getWidth(), getHeight(), this);

                    // Overlay semi-transparent (clair)
                    g.setColor(new Color(0, 0, 0, 60));
                    g.fillRect(0, 0, getWidth(), getHeight());
                } catch (Exception e) {
                    g.setColor(new Color(20, 20, 20));
                    g.fillRect(0, 0, getWidth(), getHeight());
                }
            }
        };
        mainPanel.setLayout(null);

        // --- BOUTON RETOUR ---
        JButton backButton = new JButton("← Retour");
        backButton.setFont(new Font("Segoe UI", Font.BOLD, 14));
        backButton.setBackground(new Color(245, 235, 225, 200)); // Beige clair
        backButton.setForeground(new Color(70, 50, 40)); // Texte marron
        backButton.setBounds(30, 20, 120, 40);
        backButton.setFocusPainted(false);
        backButton.setBorderPainted(false);
        backButton.setCursor(new Cursor(Cursor.HAND_CURSOR));

        backButton.addMouseListener(new MouseAdapter() {
            public void mouseEntered(MouseEvent e) {
                backButton.setBackground(new Color(220, 205, 190, 230));
            }
            public void mouseExited(MouseEvent e) {
                backButton.setBackground(new Color(245, 235, 225, 200));
            }
        });

        backButton.addActionListener(e -> {
            new PageHome();
            dispose();
        });
        mainPanel.add(backButton);

        // --- CONTAINER FORMULAIRE ---
        JPanel formPanel = new JPanel();
        formPanel.setBackground(new Color(230, 215, 195, 240)); // Beige/Sable
        formPanel.setLayout(null);
        formPanel.setBounds(350, 150, 400, 400);

        // Titre
        JLabel titleLabel = new JLabel("Connexion Client", SwingConstants.CENTER);
        titleLabel.setFont(new Font("Segoe UI", Font.BOLD, 28));
        titleLabel.setForeground(new Color(60, 45, 35));
        titleLabel.setBounds(0, 30, 400, 40);
        formPanel.add(titleLabel);

        // Email label
        JLabel emailLabel = new JLabel("Email");
        emailLabel.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        emailLabel.setForeground(new Color(60, 45, 35));
        emailLabel.setBounds(50, 100, 300, 25);
        formPanel.add(emailLabel);

        // Email field
        JTextField emailField = new JTextField();
        emailField.setFont(new Font("Segoe UI", Font.PLAIN, 16));
        emailField.setBounds(50, 130, 300, 40);
        emailField.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(new Color(160, 140, 120), 1),
                BorderFactory.createEmptyBorder(5, 10, 5, 10)
        ));
        formPanel.add(emailField);

        // Password label
        JLabel passwordLabel = new JLabel("Mot de passe");
        passwordLabel.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        passwordLabel.setForeground(new Color(60, 45, 35));
        passwordLabel.setBounds(50, 190, 300, 25);
        formPanel.add(passwordLabel);

        // Password field
        JPasswordField passwordField = new JPasswordField();
        passwordField.setFont(new Font("Segoe UI", Font.PLAIN, 16));
        passwordField.setBounds(50, 220, 300, 40);
        passwordField.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(new Color(160, 140, 120), 1),
                BorderFactory.createEmptyBorder(5, 10, 5, 10)
        ));
        formPanel.add(passwordField);

        // --- BOUTON CONNEXION ---
        JButton loginButton = new JButton("Se connecter");
        loginButton.setFont(new Font("Segoe UI", Font.BOLD, 16));
        // Changement de couleur : Marron (plus de bleu)
        loginButton.setBackground(new Color(139, 69, 19));
        loginButton.setForeground(Color.WHITE);
        loginButton.setBounds(50, 290, 300, 50);
        loginButton.setFocusPainted(false);
        loginButton.setBorderPainted(false);
        loginButton.setCursor(new Cursor(Cursor.HAND_CURSOR));

        loginButton.addMouseListener(new MouseAdapter() {
            public void mouseEntered(MouseEvent e) {
                loginButton.setBackground(new Color(101, 67, 33)); // Plus foncé au survol
            }
            public void mouseExited(MouseEvent e) {
                loginButton.setBackground(new Color(139, 69, 19));
            }
        });

        loginButton.addActionListener(e -> {
            String email = emailField.getText().trim();
            String password = new String(passwordField.getPassword());

            if (email.isEmpty() || password.isEmpty()) {
                JOptionPane.showMessageDialog(this, "Veuillez remplir tous les champs!", "Erreur", JOptionPane.ERROR_MESSAGE);
                return;
            }

            try {
                Properties props = new Properties();
                props.put(Context.INITIAL_CONTEXT_FACTORY, "org.wildfly.naming.client.WildFlyInitialContextFactory");
                props.put(Context.PROVIDER_URL, "remote+http://localhost:8080");
                props.put(Context.SECURITY_PRINCIPAL, "ilham");
                props.put(Context.SECURITY_CREDENTIALS, "ilham");

                Context context = new InitialContext(props);

                IAuthentification clientBean = (IAuthentification) context.lookup(
                        "ejb:/Ilham_Boumlal-1.0-SNAPSHOT/AUTHENTIFICATION!EJBs.IAuthentification"
                );

                int clientId = clientBean.SauthentifierCl(email, password);

                if (clientId == 0) {
                    JOptionPane.showMessageDialog(this, "Impossible de contacter la base de données.", "Erreur", JOptionPane.ERROR_MESSAGE);
                } else if (clientId == -1) {
                    JOptionPane.showMessageDialog(this, "Email ou mot de passe incorrect!", "Erreur", JOptionPane.WARNING_MESSAGE);
                } else {
                    ISession userSession = new Session();
                    userSession.seConnecter(clientId);
                    JOptionPane.showMessageDialog(this, "Connexion réussie!", "Succès", JOptionPane.INFORMATION_MESSAGE);

                    // ATTENTION : Redirection adaptée (Fonctions est pour employée, assurez-vous que c'est bon pour client)
                    new Fonctions(clientId);
                    dispose();
                }

            } catch (Exception ex) {
                ex.printStackTrace();
                JOptionPane.showMessageDialog(this, "Erreur système: " + ex.getMessage(), "Erreur", JOptionPane.ERROR_MESSAGE);
            }
        });

        formPanel.add(loginButton);
        mainPanel.add(formPanel);

        add(mainPanel);
        setVisible(true);
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            new AuthentificationClient();
        });
    }
}