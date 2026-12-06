package Game;
/**
 * The {@code DefaultField} class represents a standard field on the game board.
 * It extends the {@code Field} class and includes additional information about
 * whether the field is part of the active game board.
 */
public class DefaultField extends Field{
    private String isOnBoard;

    //Empty, StartPoint, Pit,
    public DefaultField(String type, String isOnBoard) {
        this.setType(type);
        this.isOnBoard = isOnBoard;
    }



    public String getIsOnBoard() {
        return isOnBoard;
    }

}


