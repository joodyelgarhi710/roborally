package Network;

public class GameFinishedBody extends MessageBody {
    private int clientID;

    public GameFinishedBody(int clientID) {
        this.clientID = clientID;
    }

    public int getClientID() {
        return clientID;
    }

    public void setClientID(int clientID) {
        this.clientID = clientID;
    }

}
