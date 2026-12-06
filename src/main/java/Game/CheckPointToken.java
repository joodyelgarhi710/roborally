package Game;
/**
 * The {@code CheckPointToken} class represents a token associated with a checkpoint in the game.
 * Each token corresponds to a specific checkpoint number.
 */
public class CheckPointToken {
    private int checkpointNumber;

    public CheckPointToken(int checkpointNumber) {
        this.checkpointNumber = checkpointNumber;
    }

    public int getCheckpointNumber() {
        return checkpointNumber;
    }

    @Override
    public String toString() {
        return "CheckPointToken{" +
                "checkpointNumber=" + checkpointNumber +
                '}';
    }
}
