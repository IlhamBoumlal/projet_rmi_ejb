package serveur;

import models.*;

import java.rmi.Remote;
import java.rmi.RemoteException;
import java.util.List;

//L'interface RMI
//Remote :Les méthodes de cette interface peuvent être appelées à distance
public interface IGestionHotel extends Remote {
    //**************************Chambres******************************
    Chambre ajouterChambre(Chambre chambre) throws RemoteException;
    boolean modifierChambre(Chambre chambre) throws RemoteException;
    boolean supprimerChambre(int id) throws RemoteException;
    List<Chambre> listerChambres() throws RemoteException;
    Chambre findById(int id) throws RemoteException;

    //**************************Client******************************
    void ajouterClient(Client client) throws RemoteException;
    Client rechercherClient(int id) throws RemoteException;
    List<Client> listerClients() throws RemoteException;
    boolean modifierClient(Client client) throws RemoteException;
    boolean supprimerClient(int id) throws RemoteException;
    List<Client> rechercherClientsParNom(String motCle) throws RemoteException;

    //******************************Reservation******************************
    void ajouterReservation(Reservation reservation) throws RemoteException;
    // void annulerReservation(int id) throws RemoteException;
    List<Reservation> listerReservations() throws RemoteException;
    boolean modifierReservation(Reservation r) throws RemoteException;
    boolean supprimerReservation(int id) throws RemoteException;
    Reservation rechercherReservation(int id) throws RemoteException;
    boolean verifierDisponibilite(int idChambre, String dateDebut, String dateFin) throws RemoteException;

    //******************************Facture******************************
    List<Facture> listerFactures(int clientId) throws RemoteException;
    boolean PayerFacture(int factureId) throws RemoteException;

    //******************************Rapport******************************
    public Rapport consulterRapport() throws RemoteException ;
    List<Reservation> listerReservationsParClient(int clientId) throws RemoteException;
}

