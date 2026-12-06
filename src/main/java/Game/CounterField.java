package Game;
/**
 * The CounterField class represents a type of field that has a counter, such as an Energy field, Laser field,
 * or Checkpoint field. This field keeps track of how many times it has been interacted with or activated.
 */
public class CounterField extends Field{
    private String isOnBoard;
    private int count;

    /**
     * Constructs a CounterField with a specified type, board status, and counter value.
     *
     * @param type     The type of the counter field (e.g., Energy, Laser, Checkpoint).
     * @param isOnBoard A string indicating whether the field is placed on the board.
     * @param count    The initial counter value for this field.
     */
    //Energy, Laser, Checkpoint,
    public CounterField(String type, String isOnBoard, int count) {
        this.setType(type);
        this.isOnBoard = isOnBoard;
        this.count=count;
    }

    /**
     * Gets the board status of the field (whether it's placed on the board or not).
     *
     * @return A string indicating whether the field is on the board.
     */
    public String getIsOnBoard() {
        return isOnBoard;
    }

    /**
     * Gets the current count value of the field (e.g., how many times it has been activated).
     *
     * @return The current count value of the field.
     */
    public int getCount() {
        return count;
    }

    public void setCount(int count) {
        this.count = count;
    }

}
