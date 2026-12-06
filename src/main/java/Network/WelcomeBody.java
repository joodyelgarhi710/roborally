package Network;

public class WelcomeBody extends MessageBody{
    private int clientID;

    public WelcomeBody(int ID){
        setClientID(ID);
    }

    public int getClientID() {
        return clientID;
    }

    public void setClientID(int clientID) {
        this.clientID = clientID;
    }
}
