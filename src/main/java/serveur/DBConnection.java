package serveur;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

public class DBConnection {
    private static final String URL = "jdbc:mysql://localhost:3306/hotel_db";
    private static final String USER = "root";
    private static final String PASSWORD = "PHW#84#jeor"; // mets ton mot de passe

    public static Connection getConnection() {
        Connection conn = null; // Initialisation de la connexion à null
        try {
            conn = DriverManager.getConnection(URL, USER, PASSWORD);
            System.out.println("La connexion se passe avec succes !");

        } catch (SQLException e) {
            System.err.println("Erreur de connexion a la base de donnees.");
            e.printStackTrace();
        }
        return conn;
    }


}
