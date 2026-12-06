package Network;

import java.util.List;

public class CurrentCardsBody extends MessageBody {
    private List<ActiveCard> activeCards;

    public CurrentCardsBody(List<ActiveCard> activeCards) {
        this.activeCards = activeCards;
    }

    public List<ActiveCard> getActiveCards() {
        return activeCards;
    }

    public static class ActiveCard {
        private int clientID;
        private String card;

        public ActiveCard(int clientID, String card) {
            this.clientID = clientID;
            this.card = card;
        }

        public int getClientID() {
            return clientID;
        }

        public String getCard() {
            return card;
        }
    }
}

