package Network;

import java.util.List;

public class CardsYouGotNowBody extends MessageBody {
    private List<String> cards;

    public CardsYouGotNowBody(List<String> cards) {
        this.cards = cards;
    }

    public List<String> getCards() {
        return cards;
    }

    public void setCards(List<String> cards) {
        this.cards = cards;
    }
}
