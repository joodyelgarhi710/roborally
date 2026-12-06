package Network;

import java.util.List;

public class YourCardsBody extends MessageBody {
    private List<String> cardsInHand;

    public YourCardsBody(List<String> cardsInHand) {
        this.cardsInHand = cardsInHand;
    }

    public List<String> getCardsInHand() {
        return cardsInHand;
    }

    public void setCardsInHand(List<String> cardsInHand) {
        this.cardsInHand = cardsInHand;
    }
}
