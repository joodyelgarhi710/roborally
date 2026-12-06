package Network;

import Game.EnergySource;

public class EnergyBody extends MessageBody {
    private int clientID;
    private int count;
    private EnergySource source;

    public EnergyBody(int clientID, int count, EnergySource source) {
        this.clientID = clientID;
        this.count = count;
        this.source = source;
    }

    public int getClientID() {
        return clientID;
    }

    public void setClientID(int clientID) {
        this.clientID = clientID;
    }

    public int getCount() {
        return count;
    }

    public void setCount(int count) {
        this.count = count;
    }

    public EnergySource getSource() {
        return source;
    }

    public void setSource(EnergySource source) {
        this.source = source;
    }

}
