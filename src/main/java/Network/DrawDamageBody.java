package Network;

import java.util.List;

public class DrawDamageBody extends MessageBody {
    private int clientID;
    private List<String> cards;

    public DrawDamageBody(int clientID, List<String> cards) {
        this.clientID = clientID;
        this.cards = cards;
    }

    // Getter und Setter
    public int getClientID() {
        return clientID;
    }

    public void setClientID(int clientID) {
        this.clientID = clientID;
    }

    public List<String> getCards() {
        return cards;
    }

    public void setCards(List<String> cards) {
        this.cards = cards;
    }
}
