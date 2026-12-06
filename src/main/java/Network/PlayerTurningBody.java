package Network;

public class PlayerTurningBody extends MessageBody {

    public static final String CLOCKWISE= "clockwise";
    public static final String COUNTERCLOCKWISE= "counterclockwise";

    private int clientID;
    private String rotation;

    public PlayerTurningBody(int clientID, String rotation) {
        this.clientID = clientID;
        this.rotation = rotation;
    }

    public int getClientID() {
        return clientID;
    }

    public void setClientID(int clientID) {
        this.clientID = clientID;
    }

    public String getRotation() {
        return rotation;
    }

    public void setRotation(String rotation) {
        this.rotation = rotation;
    }



}
