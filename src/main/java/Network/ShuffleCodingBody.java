package Network;

public class ShuffleCodingBody extends MessageBody {
    private int clientID;

    public ShuffleCodingBody(int clientID) {
        this.clientID = clientID;
    }

    public int getClientID() {
        return clientID;
    }

    public void setClientID(int clientID) {
        this.clientID = clientID;
    }
}
