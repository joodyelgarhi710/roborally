package Game;

import java.util.ArrayList;
import java.util.List;
/**
 * The {@code OrientatedField} class represents a field on the game board that has a specific orientation.
 * It extends the {@code Field} class and includes additional attributes such as board status and orientations.
 * Examples of orientated fields include Gears, Restart Points, Antennas, and Push Panels.
 */
public class OrientatedField extends Field {

private String isOnBoard;
private List<String> orientations;

//Gear, RestartPoint, Antenna, Push
public OrientatedField(String type, String isOnBoard, String orientation) {
    orientations=new ArrayList<>();
    this.setType(type);
    this.isOnBoard = isOnBoard;
    orientations.add(orientation);
}



public String getIsOnBoard() {
    return isOnBoard;
}

public List<String> getOrientations() {
    return orientations;
}

}
