package Network;

public class CurrentPlayerBody extends MessageBody {
    private int clientID;

    public CurrentPlayerBody(int clientID) {

        this.clientID = clientID;
    }

    public int getClientID() {

        return clientID;
    }

    public void setClientID(int clientID) {

        this.clientID = clientID;
    }
}
