package Network;

public class SelectionFinishedBody extends MessageBody {
    private int clientID;

    public SelectionFinishedBody(int clientID) {
        this.clientID = clientID;
    }

    public int getClientID() {
        return clientID;
    }

    public void setClientID(int clientID) {
        this.clientID = clientID;
    }
}
