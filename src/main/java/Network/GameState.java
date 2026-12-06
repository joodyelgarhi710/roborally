package Network;

public class GameState {
    //public Data
    private int[] handcards;

    public GameState(int playernumber) {
        handcards = new int[playernumber-1];
    }


    public int[] getHandcards() {
        return handcards;
    }

}
