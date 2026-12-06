package Game;

import java.util.ArrayList;
import java.util.List;

/**
 * Represents a Wall in the game, which extends the {@link Field} class.
 * A Wall has an orientation and a flag indicating whether it is on the game board.
 * The wall's orientations are represented as a list of strings.
 */
public class Wall extends Field{
    private String isOnBoard;
    private List<String> orientations;



    //Gear, 1 Wall, RestartPoint, Antenna
    /**
     * Constructs a Wall with a single orientation.
     *
     * @param isOnBoard A string indicating whether the wall is on the board (e.g., "on", "off").
     * @param orientation The orientation of the wall, represented as a string (e.g., "left", "right").
     */
    public Wall(String isOnBoard, String orientation) {
        orientations=new ArrayList<>();
        this.setType("Wall");
        this.isOnBoard = isOnBoard;
        orientations.add(orientation);
    }

    //2 Wall
    /**
     * Constructs a Wall with two orientations.
     *
     * @param isOnBoard A string indicating whether the wall is on the board (e.g., "on", "off").
     * @param firstSide The first orientation of the wall (e.g., "left").
     * @param secondSide The second orientation of the wall (e.g., "right").
     */
    public Wall(String isOnBoard, String firstSide, String secondSide) {
        orientations=new ArrayList<>();
        this.setType("Wall");
        this.isOnBoard = isOnBoard;
        orientations.add(firstSide);
        orientations.add(secondSide);
    }
    //3 Wall
    /**
     * Constructs a Wall with three orientations.
     *
     * @param isOnBoard A string indicating whether the wall is on the board (e.g., "on", "off").
     * @param firstSide The first orientation of the wall.
     * @param secondSide The second orientation of the wall.
     * @param thirdSide The third orientation of the wall.
     */
    public Wall(String isOnBoard, String firstSide, String secondSide, String thirdSide) {
        orientations=new ArrayList<>();
        this.setType("Wall");
        this.isOnBoard = isOnBoard;
        orientations.add(firstSide);
        orientations.add(secondSide);
        orientations.add(thirdSide);
    }
    //4 Wall
    /**
     * Constructs a Wall with four orientations.
     *
     * @param isOnBoard A string indicating whether the wall is on the board (e.g., "on", "off").
     * @param firstSide The first orientation of the wall.
     * @param secondSide The second orientation of the wall.
     * @param thirdSide The third orientation of the wall.
     * @param forthSide The fourth orientation of the wall.
     */
    public Wall(String isOnBoard, String firstSide, String secondSide, String thirdSide, String forthSide) {
        orientations=new ArrayList<>();
        this.setType("Wall");
        this.isOnBoard = isOnBoard;
        orientations.add(firstSide);
        orientations.add(secondSide);
        orientations.add(thirdSide);
    }

    /**
     * Returns whether the wall is on the board.
     *
     * @return A string indicating whether the wall is on the board (e.g., "on", "off").
     */
    public String getIsOnBoard() {
        return isOnBoard;
    }

    /**
     * Returns a list of orientations for the wall.
     * The orientations are represented as strings (e.g., "left", "right", "top", "bottom").
     *
     * @return A list of strings representing the orientations of the wall.
     */
    public List<String> getOrientations() {
        return orientations;
    }




}
