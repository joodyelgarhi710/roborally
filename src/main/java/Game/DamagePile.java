package Game;

/**
 * The DamagePile class represents a collection of damage cards that have a specific type and count.
 * It allows for tracking and decrementing the number of available cards in the pile.
 */
public class DamagePile {
    private String type;
    private int count;

    /**
     * Constructs a DamagePile with the specified type and count.
     *
     * @param type  The type of the damage pile (e.g., "SPAM", "WORM").
     * @param count The initial number of damage cards in the pile.
     */
    public DamagePile(String type, int count){
        this.type=type;
        this.count=count;
    }

    /**
     * Gets the type of the damage pile.
     *
     * @return The type of the damage pile (e.g., "SPAM", "WORM").
     */
    public String getType() {
        return type;
    }

    /**
     * Gets the current count of damage cards in the pile.
     *
     * @return The number of damage cards remaining in the pile.
     */
    public int getCount() {
        return count;
    }

    /**
     * Sets the count of damage cards in the pile.
     *
     * @param count The new count of damage cards.
     */
    public void setCount(int count) {
        this.count = count;
    }

    /**
     * Decrements the count of damage cards in the pile by one if there are any cards left.
     * If the count is greater than zero, it decreases the count by one.
     */
    public void decrementCount(){
        if(count >0){
            count--;
        }

    }
}
