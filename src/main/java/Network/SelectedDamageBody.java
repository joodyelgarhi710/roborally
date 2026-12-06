package Network;

import java.util.List;

public class SelectedDamageBody extends MessageBody {
    private List<String> cards;

    public SelectedDamageBody(List<String> cards) {
        this.cards = cards;
    }

    // Getter und Setter
    public List<String> getCards() {
        return cards;
    }

    public void setCards(List<String> cards) {
        this.cards = cards;
    }
}
