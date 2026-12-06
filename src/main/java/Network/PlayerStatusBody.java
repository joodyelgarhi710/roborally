package Network;

public class PlayerStatusBody extends MessageBody{
    private int clientID;
    private Boolean ready;

    public PlayerStatusBody (int ID, boolean ready) {
        this.clientID = ID;
        this.ready = ready;
    }
    public Boolean getReady() {
        return ready;
    }

    public void setReady(Boolean ready) {
        this.ready = ready;
    }

    public void setClientID(int clientID) {
        this.clientID = clientID;
    }

    public int getClientID() {
        return clientID;
    }
}
