package EJBs;

public class Session implements ISession{

    int clientId ;
    int employeeId ;


    @Override
    public void seConnecter(int id ) {
        this.clientId = id;
    }


    @Override
    public void deconecter() {
        this.clientId = -1;
    }

    @Override
    public void seConnecter2(int id ) {
        this.employeeId = id;
    }


    @Override
    public void deconecter2() {
        this.employeeId = -1;
    }
}
