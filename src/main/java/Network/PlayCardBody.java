package Network;

public class PlayCardBody extends MessageBody {
    private String card;

    public PlayCardBody(String card) {
        this.card = card;
    }

    public String getCard() {
        return card;
    }

    public void setCard(String card) {
        this.card = card;
    }
}
