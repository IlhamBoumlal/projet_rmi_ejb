package EJBs;

import jakarta.annotation.Resource;
import jakarta.ejb.Remote;
import jakarta.ejb.Stateless;
import javax.sql.DataSource;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;

@Stateless(name="AUTHENTIFICATION")
@Remote(IAuthentification.class)
public class Authentification implements IAuthentification {

    // Ce nom doit exister dans la configuration WildFly (Subsystems -> Datasources)
    @Resource(lookup = "java:/jdbc/hotelDS")
    private DataSource dataSource;

    @Override
    public int SauthentifierCl(String email, String password) {
        // Attention : Vérifiez bien que votre table s'appelle 'clients' ou 'client'
        String sql = "SELECT id FROM clients WHERE email = ? AND password = ?";

        try (Connection connection = dataSource.getConnection();
             PreparedStatement ps = connection.prepareStatement(sql)) {

            ps.setString(1, email);
            ps.setString(2, password);

            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return rs.getInt("id");
                }
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return -1; // Retourne -1 si user non trouvé
    }

    @Override
    public int SauthentifierEmp(String email, String password) {
        String sql = "SELECT id FROM employees WHERE email = ? AND password = ?";

        try (Connection connection = dataSource.getConnection();
             PreparedStatement ps = connection.prepareStatement(sql)) {

            ps.setString(1, email);
            ps.setString(2, password);

            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return rs.getInt("id");
                }
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return -1;
    }
}