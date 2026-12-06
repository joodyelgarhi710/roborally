package Game;

import java.util.ArrayList;
import java.util.List;

/**
 * The Belt class represents a Conveyor Belt field in the game. A Belt field has orientations for the
 * direction it moves and a speed that defines how many cells it moves the player when interacted with.
 */
public class Belt extends Field{



        private String isOnBoard;
        private List<String> orientations;
        private int speed; // Nur für ConveyorBelts

    /**
     * Constructs a Belt with 1 orientation and a specific speed.
     *
     * @param isOnBoard   Indicates if the belt is on the board.
     * @param to          The direction the belt moves to.
     * @param from        The direction(s) from where the belt moves.
     * @param speed       The speed at which the conveyor belt moves.
     */
        public Belt(String isOnBoard, String to, String from, int speed) {
            orientations=new ArrayList<>();
            this.setType("ConveyorBelt");
            this.isOnBoard = isOnBoard;
            orientations.add(to);
            orientations.add(from);
            this.speed = speed;
        }

    /**
     * Constructs a Belt with 2 orientations and a specific speed.
     *
     * @param isOnBoard   Indicates if the belt is on the board.
     * @param to          The direction the belt moves to.
     * @param from1       The first direction the belt moves from.
     * @param from2       The second direction the belt moves from.
     * @param speed       The speed at which the conveyor belt moves.
     */
        public Belt(String isOnBoard, String to, String from1, String from2, int speed) {
            orientations=new ArrayList<>();
            this.setType("ConveyorBelt");
            this.isOnBoard = isOnBoard;
            orientations.add(to);
            orientations.add(from1);
            orientations.add(from2);
            this.speed = speed;
        }

    /**
     * Constructs a Belt with 3 orientations and a specific speed.
     *
     * @param isOnBoard   Indicates if the belt is on the board.
     * @param to          The direction the belt moves to.
     * @param from1       The first direction the belt moves from.
     * @param from2       The second direction the belt moves from.
     * @param from3       The third direction the belt moves from.
     * @param speed       The speed at which the conveyor belt moves.
     */
        public Belt(String isOnBoard, String to, String from1, String from2, String from3, int speed) {
            orientations=new ArrayList<>();
            this.setType("ConveyorBelt");
            this.isOnBoard = isOnBoard;
            orientations.add(to);
            orientations.add(from1);
            orientations.add(from2);
            orientations.add(from3);
            this.speed = speed;
        }

    /**
     * Gets whether the belt is on the board.
     *
     * @return A string indicating whether the belt is on the board.
     */
        public String getIsOnBoard() {
            return isOnBoard;
        }

    /**
     * Gets the list of directions the belt moves towards and from.
     *
     * @return A list of strings representing the orientations of the belt.
     */
        public List<String> getOrientations() {
            return orientations;
        }

    /**
     * Gets the speed of the conveyor belt, which determines how far it moves the player.
     *
     * @return The speed of the conveyor belt.
     */
        public int getSpeed() {
            return speed;
        }







}
