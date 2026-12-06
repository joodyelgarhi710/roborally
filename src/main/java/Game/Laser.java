package Game;

import java.util.List;

/**
 * The Laser class represents a special type of counter field, specifically for lasers.
 * It extends the CounterField class, adding an orientation attribute that defines the direction of the laser.
 */
public class Laser extends CounterField{
    private String orientation;
    /**
     * Constructs a Laser with the specified board position and count.
     * The orientation is set to null by default.
     *
     * @param type     The type of the field, always "Laser".
     * @param isOnBoard The location on the board where the laser is placed.
     * @param count    The number of lasers in the field.
     */
    public Laser(String type, String isOnBoard, int count) {
        super("Laser", isOnBoard, count);
    }

    /**
     * Constructs a Laser with the specified board position, count, and orientation.
     * This constructor initializes both the laser count and orientation (horizontal or vertical).
     *
     * @param isOnBoard The location on the board where the laser is placed.
     * @param count     The number of lasers in the field.
     * @param orientation The orientation of the laser (e.g., "horizontal", "vertical").
     */
    public Laser(String isOnBoard, int count, String orientation) {
        super("Laser", isOnBoard, count);
        this.orientation = orientation;
    }

    /**
     * Gets the orientation of the laser.
     *
     * @return The direction of the laser (e.g., "horizontal", "vertical").
     */
    public String getOrientation() {
        return orientation;
    }
}
