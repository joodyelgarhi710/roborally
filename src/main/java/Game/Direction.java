package Game;
/**
 * The {@code Direction} enum represents the four cardinal directions in the game.
 * These directions can be used for movement and orientation of objects such as robots.
 */
public enum Direction {
    TOP,
    RIGHT,
    BOTTOM,
    LEFT;

    @Override
    public String toString(){
        return this.name().toLowerCase();
    }
}
