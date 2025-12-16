package serveur;

import java.net.MalformedURLException;
import java.rmi.AlreadyBoundException;
import java.rmi.Naming;
import java.rmi.RemoteException;
import java.rmi.registry.LocateRegistry;

public class serveurRMI {
    public static void main(String[] args) {
        try {
            // Le port 1099 est le port standard RMI
            LocateRegistry.createRegistry(1099);
            System.out.println(">>> Registre RMI lancé sur le port 1099");

            // Instancier du service
            IGestionHotel hotel = new GestionHotel();

            // Publier l’objet RMI
            Naming.rebind("rmi://localhost:1099/gestionHotel", hotel);

            System.out.println(">>> Service 'gestionHotel' enregistré avec succès !");
            System.out.println("Serveur RMI prêt.");

        } catch (RemoteException | MalformedURLException e) {
            e.printStackTrace();
        }
    }

}
