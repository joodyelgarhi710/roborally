package Network;

public class PlayerAddedBody extends MessageBody {
    private int clientID;
    private String name;
    private int figure;

    public PlayerAddedBody(int ID, String name, int figure){
        this.clientID=ID;
        this.name=name;
        this.figure=figure;
    }

    public String getName() {
        return name;
    }

    public int getFigure() {
        return figure;
    }

    public int getClientID() {
        return clientID;
    }
}
