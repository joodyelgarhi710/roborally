package Game;
/**
 * The {@code Field} class represents a generic field on the game board.
 * It holds information about the type of the field and provides methods to get and set its type.
 */
public class Field {
    private String type;


    public Field() {
    }


    public String getType() {
        return type;
    }

    public void setType(String t){
        type=t;
    }


    }
