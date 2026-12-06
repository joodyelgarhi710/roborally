package Client;

import Game.*;
import Network.GsonConfigurator;
import com.google.gson.Gson;
import javafx.animation.FadeTransition;
import javafx.application.Platform;
import javafx.geometry.Pos;
import javafx.scene.SnapshotParameters;
import javafx.scene.control.Label;
import javafx.scene.control.Tooltip;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.image.WritableImage;
import javafx.scene.layout.GridPane;

import java.util.HashMap;
import java.util.LinkedList;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.ConcurrentMap;

import javafx.scene.layout.StackPane;
import javafx.scene.layout.VBox;
import javafx.util.Duration;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

/**
 * MapView represents the visual map of the game displayed on the client side. It handles the rendering
 * of the game fields, robots, and provides various methods for interacting with the game map.
 */
public class MapView extends GridPane {
    private static final Logger LOGGER = LogManager.getLogger(MapView.class);
    private final int rows;
    private final int cols;
    private final double cellWidth;
    private final double cellHeight;
    private final Image cellImage;
    private int degrees = 0;
    private Gson gson;
    private ImageView robot;
    private Map<Integer, ImageView> robots;

    /**
     * Constructor to initialize the map view.
     *
     * @param rows       The number of rows in the map.
     * @param cols       The number of columns in the map.
     * @param cellWidth  The width of each cell.
     * @param cellHeight The height of each cell.
     * @param cellImage  The default image for each cell.
     */
    public MapView(int rows, int cols, double cellWidth, double cellHeight, Image cellImage) {
        this.rows = rows;
        this.cols = cols;
        this.cellWidth = cellWidth;
        this.cellHeight = cellHeight;
        this.cellImage = cellImage;
        gson = GsonConfigurator.getConfiguredGson();
        robots = new ConcurrentHashMap<Integer, ImageView>() {
        };

        initializeMap();


        this.sceneProperty().addListener((obs, oldScene, newScene) -> {
            if (newScene != null) {
                newScene.getStylesheets().add(getClass().getResource("/styles.css").toExternalForm());
            }
        });

        this.setHgap(2);
        this.setVgap(2);
    }

    /**
     * Initializes the map with the specified dimensions and adds "Neutral" fields to every position.
     */
    private void initializeMap() {
        //this.setStyle("-fx-background-color: #333333;");
        for (int row = 0; row < rows; row++) {
            for (int col = 0; col < cols; col++) {
                ImageView cellView = new ImageView(cellImage);
                cellView.setFitWidth(cellWidth);
                cellView.setFitHeight(cellHeight);
                cellView.setPreserveRatio(true);
                cellView.setSmooth(true);
                this.add(cellView, col, row);
                addField(row, col, "Neutral");
            }
        }
    }

    /**
     * Initializes the Dizzy Highway game logic by adding specific fields to the map.
     */
    public void initializeDH() {
        // Clear any existing children
        //this.getChildren().clear();

        // Simulate `createDH` logic for A() and 5B()
        addField(0, 2, "Belt_east");
        addField(1, 1, "StartPoint");
        addField(2, 1, "Wall");
        addField(3, 0, "StartPoint");
        addField(4, 1, "StartPoint");
        addField(5, 1, "StartPoint");
        addField(6, 0, "StartPoint");
        addField(8, 1, "StartPoint");
        addField(7, 1, "Wall");
        addField(9, 2, "Belt_east");
        addField(4, 2, "Wall");
        addField(5, 2, "Wall");
        addField(5, 0, "Antenna");
        addField(7, 3, "Belt_east");
        addField(8, 3, "Belt_east");
        addField(3, 8, "Wall");
        addField(9, 3, "EnergySpace");
        addField(2, 5, "EnergySpace");
        addField(5, 7, "EnergySpace");
        addField(4, 8, "EnergySpace");
        addField(7, 10, "EnergySpace");
        addField(0, 12, "EnergySpace");
        addField(3, 6, "OneLaserVertical");
        addField(4, 6, "OneLaserVertical");
        addField(6, 6, "OneLaserHorizontal");
        addField(6, 7, "OneLaserHorizontal");
        addField(3, 8, "OneLaserHorizontal");
        addField(3, 9, "OneLaserHorizontal");
        addField(5, 9, "OneLaserVertical");
        addField(6, 9, "OneLaserVertical");
        addField(6, 9, "OneLaserVertical");
        for (int i = 0; i < 5; i++) {
            // Place Belt fields with directions based on the original logic
            addField(2 + i, 4, "Belt2south"); // Field moving from bottom to top
            addField(1, 6 + i, "Belt2west"); // Field moving from left to right
            addField(8, 5 + i, "Belt2east"); // Field moving from right to left
            addField(3 + i, 11, "Belt2north"); // Field moving from top to bottom
        }
        addField(0, 4, "Belt2south");
        addField(0, 5, "Belt2south");
        addField(1, 4, "Belt_east2south");
        addField(1, 5, "Belt_north2west");

        addField(1, 12, "Belt2west");
        addField(2, 12, "Belt2west");
        addField(1, 11, "Belt_south2west");
        addField(2, 11, "Belt_east2north");

        addField(9, 10, "Belt2north");
        addField(9, 11, "Belt2north");
        addField(8, 10, "Belt_south2east");
        addField(8, 11, "Belt_west2north");

        addField(7, 4, "Belt_west2south");
        addField(8, 4, "Belt_north2east");
    }

    /**
     * Adds a field to the map at the specified row and column with the given field type.
     *
     * @param row       The row of the field.
     * @param col       The column of the field.
     * @param fieldType The type of the field.
     */
    private void addField(int row, int col, String fieldType) {
        // Load image based on field type
        ImageView cellView = new ImageView(getImageForFieldType(fieldType));
        cellView.getStyleClass().add("map-cell");
        cellView.setFitWidth(cellWidth);
        cellView.setFitHeight(cellHeight);
        cellView.setPreserveRatio(true);

        // Add the image to the GridPane at the specified position
        this.add(cellView, col, row);
    }

    /**
     * Gets the image for a given field type.
     *
     * @param fieldType The type of the field.
     * @return The corresponding image for the field type.
     */
    public Image getImageForFieldType(String fieldType) {
        try {
            return new Image("/assets/boardelements/" + fieldType + ".png");
        } catch (Exception e) {
            LOGGER.error("Error loading image for field type: {} ", fieldType);
            return new Image("/assets/boardelements/Empty.png"); // Fallback image
        }
    }

    /**
     * Adds an image at the specified position on the map.
     *
     * @param x     The x position of the image.
     * @param y     The y position of the image.
     * @param image The image to add.
     */
    public void addImages(int x, int y, Image image) {
        ImageView cellView = new ImageView(image);
        cellView.setFitWidth(cellWidth);
        cellView.setFitHeight(cellHeight);
        cellView.setPreserveRatio(true);
        this.add(cellView, x, y);
    }

    /**
     * Retrieves the corresponding image for the specified field.
     *
     * @param field The field for which the image should be retrieved.
     * @return The image corresponding to the field type.
     */
    public Image getImages(Field field) {
        try {
            //Empty, StartPoint, ConveyorBelt, PushPanel, Gear, Pit, EnergySpace, Wall, Laser, Antenna, CheckPoint, RestartPoint
            LOGGER.debug("Fieldtype in switch case:{} ", field.getType());
            switch (field.getType()) {
                case "Empty":
                    return new Image("/assets/boardelements/Empty.png");
                case "StartPoint":
                    return new Image("/assets/boardelements/StartPoint.png");
                case "ConveyorBelt":
                    // Beispiel Objekt
                    Belt belt = (Belt) field;
                    List<String> orientations = belt.getOrientations();

// Annahme: orientations enthält die Richtungen in der Reihenfolge: [to, from1, from2, ...]
                    String toDirection = orientations.get(0); // Die erste Richtung ist 'to'
                    List<String> fromDirections = orientations.subList(1, orientations.size()); // Alle weiteren Richtungen sind 'from'

// Die Liste `fromDirections` enthält jetzt alle möglichen `from`-Richtungen, die überprüft werden müssen
                    //to top
                    if (toDirection.equals("top")) {
                        // Hier behandeln wir die Kombinationen von "from" abhängig von den anderen "from"s
                        if (fromDirections.contains("bottom") && fromDirections.contains("left") && fromDirections.contains("right")) {
                            // from: bottom[left][right], to: top
                            // Beispiel: Wenn bottom, left und right als "from" vorhanden sind, tue dies...
                            //???
                            return new Image("/assets/boardelements/Conveyor1_north.png");

                        } else if (fromDirections.contains("bottom") && fromDirections.contains("left")) {
                            // from: bottom[left], to: top
                            // Beispiel: Wenn nur bottom und left als "from" vorhanden sind, tue dies...
                            if (belt.getSpeed() == 2) {
                                return new Image("/assets/boardelements/Belt_west2north.png");
                            }

                        } else if (fromDirections.contains("bottom") && fromDirections.contains("right")) {
                            // from: bottom[right], to: top
                            // Beispiel: Wenn nur bottom und right als "from" vorhanden sind, tue dies...
                            if (belt.getSpeed() == 2) {
                                return new Image("/assets/boardelements/Belt_east2north.png");
                            }

                        } else if (fromDirections.contains("left") && fromDirections.contains("right")) {
                            // from: left[right], to: top
                            // Beispiel: Wenn nur left und right als "from" vorhanden sind, tue dies...
                            //???
                            return new Image("/assets/boardelements/Conveyor1_north.png");

                        } else if (fromDirections.contains("bottom")) {
                            // from: bottom, to: top
                            // Beispiel: Wenn nur bottom als "from" vorhanden ist, tue dies...
                            if (belt.getSpeed() == 2) {
                                return new Image("/assets/boardelements/Belt2north.png");
                            } else {
                                return new Image("/assets/boardelements/Belt_north.png");
                            }

                        } else if (fromDirections.contains("left")) {
                            // from: left, to: top
                            // Beispiel: Wenn nur left als "from" vorhanden ist, tue dies...
                            if (belt.getSpeed() == 2) {
                                return new Image("/assets/boardelements/Conveyor2_left2top.png");
                            } else {
                                return new Image("/assets/boardelements/Belt_left2top.png");
                            }

                        } else if (fromDirections.contains("right")) {
                            // from: right, to: top
                            // Beispiel: Wenn nur right als "from" vorhanden ist, tue dies...
                            if (belt.getSpeed() == 2) {
                                return new Image("/assets/boardelements/Conveyor2_right2top.png");
                            }
                            if (belt.getSpeed() == 1) {
                                return new Image("/assets/boardelements/Belt_right2top.png");
                            }
                        }

                        //to bottom
                    } else if (toDirection.equals("bottom")) {
                        // Hier behandeln wir die Kombinationen für "bottom"
                        if (fromDirections.contains("top") && fromDirections.contains("left") && fromDirections.contains("right")) {
                            // from: top[left][right], to: bottom
                            // Beispiel: Wenn top, left und right als "from" vorhanden sind, tue dies...
                            return new Image("/assets/boardelements/Belt_south.png");
                        } else if (fromDirections.contains("top") && fromDirections.contains("left")) {
                            // from: top[left], to: bottom
                            // Beispiel: Wenn nur top und left als "from" vorhanden sind, tue dies...
                            if (belt.getSpeed() == 2) {
                                return new Image("/assets/boardelements/Belt_west2south.png");
                            } else {
                                //todo change
                                return new Image("/assets/boardelements/Belt_left2bottom.png");
                            }
                        } else if (fromDirections.contains("top") && fromDirections.contains("right")) {
                            // from: top[right], to: bottom
                            // Beispiel: Wenn nur top und right als "from" vorhanden sind, tue dies...
                            if (belt.getSpeed() == 2) {
                                return new Image("/assets/boardelements/Belt_east2south.png");
                            } else {
                                return new Image("/assets/boardelements/Belt_right2bottom.png");
                            }
                        } else if (fromDirections.contains("left") && fromDirections.contains("right")) {
                            // from: left[right], to: bottom
                            // Beispiel: Wenn nur left und right als "from" vorhanden sind, tue dies...
                            return new Image("/assets/boardelements/Conveyor1_north.png");
                            //speed2?
                        } else if (fromDirections.contains("top")) {
                            // from: top, to: bottom
                            // Beispiel: Wenn nur top als "from" vorhanden ist, tue dies...
                            if (belt.getSpeed() == 2) {
                                return new Image("/assets/boardelements/Belt2south.png");
                            } else {
                                //todo change
                                return new Image("/assets/boardelements/Belt_south.png");
                            }
                        } else if (fromDirections.contains("left")) {
                            // from: left, to: bottom
                            // Beispiel: Wenn nur left als "from" vorhanden ist, tue dies...
                            if (belt.getSpeed() == 2) {
                                return new Image("/assets/boardelements/Conveyor2_left2bottom.png");
                            } else {
                                return new Image("/assets/boardelements/Belt_left2bottom.png");
                            }
                        } else if (fromDirections.contains("right")) {
                            // from: right, to: bottom
                            // Beispiel: Wenn nur right als "from" vorhanden ist, tue dies...
                            if (belt.getSpeed() == 2) {
                                return new Image("/assets/boardelements/Conveyor2_right2bottom.png");
                            } else {
                                return new Image("/assets/boardelements/Belt_right2bottom.png");
                            }
                        }


                        // to left
                    } else if (toDirection.equals("left")) {
                        // Hier behandeln wir die Kombinationen für "left"
                        if (fromDirections.contains("top") && fromDirections.contains("bottom") && fromDirections.contains("right")) {
                            // from: top[bottom][right], to: left
                            // Beispiel: Wenn top, bottom und right als "from" vorhanden sind, tue dies...
                            //???
                            return new Image("/assets/boardelements/Conveyor1_north.png");

                        } else if (fromDirections.contains("top") && fromDirections.contains("bottom")) {
                            // from: top[bottom], to: left
                            // Beispiel: Wenn nur top und bottom als "from" vorhanden sind, tue dies...
                            //???
                            return new Image("/assets/boardelements/Conveyor1_north.png");

                        } else if (fromDirections.contains("top") && fromDirections.contains("right")) {
                            // from: top[right], to: left
                            // Beispiel: Wenn nur top und right als "from" vorhanden sind, tue dies...
                            if (belt.getSpeed() == 2) {
                                return new Image("/assets/boardelements/Belt_north2west.png");
                            }
                        } else if (fromDirections.contains("bottom") && fromDirections.contains("right")) {
                            // from: bottom[right], to: left
                            // Beispiel: Wenn nur bottom und right als "from" vorhanden sind, tue dies...
                            if (belt.getSpeed() == 2) {
                                return new Image("/assets/boardelements/Belt_south2west.png");
                            }
                        } else if (fromDirections.contains("top")) {
                            // from: top, to: left
                            // Beispiel: Wenn nur top als "from" vorhanden ist, tue dies...
                            if (belt.getSpeed() == 2) {
                                return new Image("/assets/boardelements/Conveyor2_top2left.png");
                            } else {
                                return new Image("/assets/boardelements/Belt_top2left.png");
                            }

                        } else if (fromDirections.contains("bottom")) {
                            // from: bottom, to: left
                            // Beispiel: Wenn nur bottom als "from" vorhanden ist, tue dies...
                            if (belt.getSpeed() == 2) {
                                return new Image("/assets/boardelements/Conveyor2_turnLeft.png");
                            } else {
                                return new Image("/assets/boardelements/Belt_turnLeft.png");
                            }

                        } else if (fromDirections.contains("right")) {
                            // from: right, to: left
                            // Beispiel: Wenn nur right als "from" vorhanden ist, tue dies...
                            if (belt.getSpeed() == 2) {
                                return new Image("/assets/boardelements/Belt2west.png");
                            } else {
                                return new Image("/assets/boardelements/Belt_west.png");
                            }
                        }

                        //to right
                    } else if (toDirection.equals("right")) {
                        // Hier behandeln wir die Kombinationen für "right"
                        if (fromDirections.contains("top") && fromDirections.contains("bottom") && fromDirections.contains("left")) {
                            // from: top[bottom][left], to: right
                            // Beispiel: Wenn top, bottom und left als "from" vorhanden sind, tue dies...
                            //???
                            return new Image("/assets/boardelements/Conveyor1_north.png");
                        } else if (fromDirections.contains("top") && fromDirections.contains("bottom")) {
                            // from: top[bottom], to: right
                            // Beispiel: Wenn nur top und bottom als "from" vorhanden sind, tue dies...
                            //???
                            return new Image("/assets/boardelements/Conveyor1_north.png");

                        } else if (fromDirections.contains("top") && fromDirections.contains("left")) {
                            // from: top[left], to: right
                            // Beispiel: Wenn nur top und left als "from" vorhanden sind, tue dies...
                            if (belt.getSpeed() == 2) {
                                return new Image("/assets/boardelements/Belt_north2east.png");
                            }

                        } else if (fromDirections.contains("bottom") && fromDirections.contains("left")) {
                            // from: bottom[left], to: right
                            // Beispiel: Wenn nur bottom und left als "from" vorhanden sind, tue dies...
                            if (belt.getSpeed() == 2) {
                                return new Image("/assets/boardelements/Belt_south2east.png");
                            }

                        } else if (fromDirections.contains("top")) {
                            // from: top, to: right
                            // Beispiel: Wenn nur top als "from" vorhanden ist, tue dies...
                            if (belt.getSpeed() == 2) {
                                return new Image("/assets/boardelements/Conveyor2_top2right.png");
                            } else {
                                return new Image("/assets/boardelements/Belt_top2right.png");
                            }

                        } else if (fromDirections.contains("bottom")) {
                            // from: bottom, to: right
                            // Beispiel: Wenn nur bottom als "from" vorhanden ist, tue dies...
                            if (belt.getSpeed() == 2) {
                                return new Image("/assets/boardelements/Conveyor2_turnRight.png");
                            } else {
                                return new Image("/assets/boardelements/Belt_turnRight.png");
                            }

                        } else if (fromDirections.contains("left")) {
                            // from: left, to: right
                            // Beispiel: Wenn nur left als "from" vorhanden ist, tue dies...
                            if (belt.getSpeed() == 2) {
                                return new Image("/assets/boardelements/Belt2east.png");
                            } else {
                                return new Image("/assets/boardelements/Belt_east.png");
                            }
                        }
                    }
                    LOGGER.debug("Couldn't handle belt");
                    return new Image("/assets/Blitzcrank.png");
                case "PushPanel":
                    //toDo um Logik kümmern und zweites Push panel 135
                    PushPanel pushPanel = (PushPanel) field;
                    for (int i = 0; i < pushPanel.getOrientations().size(); i++) {
                        String ori = pushPanel.getOrientations().remove(0);
                        if (ori.equals("top")) {
                            return new Image("/assets/boardelements/Push_24_Top.png");
                        } else if (ori.equals("bottom")) {
                            return new Image("/assets/boardelements/Push_24_Bottom.png");
                        } else if (ori.equals("left")) {
                            return new Image("/assets/boardelements/Push_24_Left.png");
                        } else if (ori.equals("right")) {
                            return new Image("/assets/boardelements/Push_24_Right.png");
                        }
                    }
                    return new Image("/assets/boardelements/Push_24_Bottom.png");

                case "Gear":
                    OrientatedField oField = (OrientatedField) field;
                    if (oField.getOrientations().get(0).equals("clockwise")) {
                        return new Image("/assets/boardelements/Gear_clockwise.png");
                    } else if (oField.getOrientations().get(0).equals("counterclockwise")) {
                        return new Image("/assets/boardelements/Gear_counterclockwise.png");
                    }
                    return new Image("/assets/boardelements/Gear_counterclockwise.png");
                case "Pit":
                    return new Image("/assets/boardelements/Trap.png");
                case "EnergySpace":
                    return new Image("/assets/boardelements/EnergySpace.png");
                case "Wall":
                    Wall wall = (Wall) field;
                    for (int i = 0; i < wall.getOrientations().size(); i++) {
                        String ori = wall.getOrientations().remove(0);
                        if (ori.equals("top")) {
                            return new Image("/assets/boardelements/Wall_Top.png");
                        } else if (ori.equals("bottom")) {
                            return new Image("/assets/boardelements/Wall_Bottom.png");
                        } else if (ori.equals("left")) {
                            return new Image("/assets/boardelements/Wall_Left.png");
                        } else if (ori.equals("right")) {
                            return new Image("/assets/boardelements/Wall_Right.png");
                        }
                    }
                    return new Image("/assets/boardelements/Wall_Top.png");

                case "Laser":
                    Laser laser = (Laser) field;
                    if (laser.getCount() == 1) {
                        if (laser.getOrientation().equals("horizontal")) {
                            //todo change orientation
                            return new Image("/assets/boardelements/Transparent Objects/OneLaserHorizontal.png");
                        } else {
                            return new Image("/assets/boardelements/Transparent Objects/OneLaserVertical.png");
                        }
                    } else if (laser.getCount() == 2) {
                        if (laser.getOrientation().equals("horizontal")) {
                            //todo change orientation
                            return new Image("/assets/boardelements/Transparent Objects/TwoLaserHorizontal.png");
                        } else {
                            return new Image("/assets/boardelements/Transparent Objects/TwoLaserVertical.png");
                        }
                    } else if (laser.getCount() == 3) {
                        if (laser.getOrientation().equals("horizontal")) {
                            //todo change orientation
                            return new Image("/assets/boardelements/Transparent Objects/ThreeLaserHorizontal.png");
                        } else {
                            return new Image("/assets/boardelements/Transparent Objects/ThreeLaserVertical.png");
                        }
                    }
                    LOGGER.debug("Display laser");

                case "Antenna":
                    return new Image("/assets/boardelements/Antenna.png");
                case "CheckPoint":
                    CounterField cfield = (CounterField) field;
                    if (cfield.getCount() == 1) {
                        return new Image("/assets/boardelements/Checkpoint_1.png");
                    } else if (cfield.getCount() == 2) {
                        return new Image("/assets/boardelements/Checkpoint_2.png");
                    } else if (cfield.getCount() == 3) {
                        return new Image("/assets/boardelements/Checkpoint_3.png");
                    } else if (cfield.getCount() == 4) {
                        return new Image("/assets/boardelements/Checkpoint_4.png");
                    } else if (cfield.getCount() == 5) {
                        return new Image("/assets/boardelements/Checkpoint_5.png");
                    } else {
                        LOGGER.debug("Invalid checkpoint number");
                    }
                    break;
                case "RestartPoint":
                    oField = (OrientatedField) field;
                    for (int i = 0; i < oField.getOrientations().size(); i++) {
                        String ori = oField.getOrientations().remove(0);
                        if (ori.equals("top")) {
                            return new Image("/assets/boardelements/RestartPoint_bottom.png");
                        } else if (ori.equals("bottom")) {
                            return new Image("/assets/boardelements/RestartPoint_bottom.png");
                        } else if (ori.equals("left")) {
                            return new Image("/assets/boardelements/RestartPoint_Left.png");
                        } else if (ori.equals("right")) {
                            return new Image("/assets/boardelements/RestartPoint_Right.png");
                        }

                    }
                    return new Image("/assets/boardelements/RestartPoint_bottom.png");
                default:
                    LOGGER.debug("No type for image {} ", field.getType());
                    return new Image("/assets/boardelements/2005_TilesetBoard.png");

            }

        } catch (Exception e) {
            LOGGER.error(e.getMessage());
            LOGGER.error("Here is an error loading image for field type: {}", field.getType());
            return new Image("/assets/boardelements/Empty.png"); // Fallback image
        }
        return null;
    }


    /**
     * Adds a robot to the map at the specified position.
     *
     * @param robotType  The type of the robot.
     * @param initialCol The initial column of the robot.
     * @param initialRow The initial row of the robot.
     * @param playerId   The player ID associated with the robot.
     */
    public void addRobot(String robotType, int initialCol, int initialRow, int playerId, String map) {
        // check if the player already contains a robot
        if (robots.containsKey(playerId)) {
            // delete the old one
            Platform.runLater(() -> this.getChildren().remove(robots.get(playerId)));
        }

        String imagePath = "/assets/" + robotType + ".png";
        Image robotImage;
        try {
            robotImage = new Image(getClass().getResource(imagePath).toExternalForm());
        } catch (Exception e) {
            LOGGER.error("Error loading robot image: {}", imagePath);
            robotImage = new Image(getClass().getResource("/assets/robots/default.png").toExternalForm());
        }

        ImageView robotView = new ImageView(robotImage);
        robotView.setFitWidth(cellWidth);
        robotView.setFitHeight(cellHeight);
        robotView.setPreserveRatio(true);
        robotView.getStyleClass().add("glow-effect");

//        String playerName = getPlayerNameById(playerId);
//        Tooltip playerNameTooltip = new Tooltip("Player Name: " + playerName);
//        Tooltip.install(robotView, playerNameTooltip);
//        playerNameTooltip.getStyleClass().add("tooltip");

        robots.put(playerId, robotView);
        if (map==null || !map.equalsIgnoreCase("death trap")) {
            rotateRobot(playerId, "counterclockwise");
        } else {
            rotateRobot(playerId, "clockwise");
        }
        // put robot at initial position
        Platform.runLater(() -> this.add(robotView, initialCol, initialRow));

        LOGGER.info("Added robot for ClientID: {} wit type {} ", playerId, robotType);


    }


    /**
     * Moves a robot to a new position on the map.
     *
     * @param id     The ID of the robot.
     * @param newCol The new column to move the robot to.
     * @param newRow The new row to move the robot to.
     */
    public void moveRobot(int id, int newCol, int newRow) {
        ImageView robot = robots.get(id);
        double rotate = robot.getRotate();
        if (robot != null) {
            Platform.runLater(() -> {
                this.getChildren().remove(robot);
                this.add(robot, newCol, newRow);
                robot.setRotate(rotate);
            });
        } else {
            LOGGER.error("No robot found with ID:{} ", id);
        }
    }

    /**
     * Rotates a robot to a specified direction.
     *
     * @param id        The ID of the robot.
     * @param direction The direction to rotate the robot to (clockwise or counterclockwise).
     */
    public void rotateRobot(int id, String direction) {
        ImageView robot = robots.get(id);
        if (robot == null) {
            LOGGER.error("No robot found with ID: {} ", id);
            return;
        }

        double angle = robot.getRotate();
        switch (direction.toLowerCase()) {
            case "clockwise":
                angle = angle + 90;
                LOGGER.debug("Robot rotated clockwise");
                break;
            case "counterclockwise":
                angle = angle + 270;
                LOGGER.debug("Robot rotated counterclockwise");
                break;
            case "top":
                angle = 180;
                LOGGER.debug("Set rebooting robot to direction top");
                break;
        }
        LOGGER.debug("Setting roation to {} degrees", angle % 360);
        robot.setRotate(angle);
    }

    /**
     * Creates the map by iterating through the game map and adding the appropriate field images.
     *
     * @param gameMap The game map to create.
     */
    public void createMap(LinkedList<List<List<Field>>> gameMap) {
        for (int x = 0; x < gameMap.size(); x++) {
            for (int y = 0; y < gameMap.get(x).size(); y++) {
                List<Field> fieldsAtPosition = gameMap.get(x).get(y);
                for (Field field : fieldsAtPosition) {
                    //call createMap bzw. Get Images
                    LOGGER.info("Field at ( {} , {} ) : {}", x, y, field.getClass().getSimpleName());
                    Image image = getImages(field);
                    addImages(x, y, image);

                }
            }
        }


    }

    public Map<Integer, ImageView> getRobots() {
        return robots;
    }

    public void showLaser(int x, int y, String direction) {
        Platform.runLater(() -> {
            // Select the laser start image
            String laserStartImgPath = direction.equals("horizontal")
                    ? "/assets/boardelements/OneLaserStartHorizontal.png"
                    : "/assets/boardelements/OneLaserStartVertical.png";

            // Select the continuous laser image
            String laserImgPath = direction.equals("horizontal")
                    ? "/assets/boardelements/OneLaserHorizontal.png"
                    : "/assets/boardelements/OneLaserVertical.png";

            try {
                // Load and configure the laser start image
                ImageView laserStartView = new ImageView(new Image(getClass().getResource(laserStartImgPath).toExternalForm()));
                laserStartView.setFitWidth(cellWidth);
                laserStartView.setFitHeight(cellHeight);
                laserStartView.setPreserveRatio(true);

                // Add the laser start image to the grid at (x, y)
                this.add(laserStartView, x, y);
                laserStartView.toFront(); // Ensure it appears on top
                laserStartView.setViewOrder(-2);
                LOGGER.debug("Added laser start at ( {} , {} ) ", x, y);

                fadeOutAndRemove(laserStartView);
            }catch (Exception e) {
                LOGGER.error("Failed to load laser start image: {}", laserStartImgPath);
            }

            // Determine the laser propagation direction
            int dx = direction.equals("horizontal") ? 1 : 0;
            int dy = direction.equals("vertical") ? 1 : 0;

            int currentX = x + dx;
            int currentY = y + dy;

            // Continue drawing `oneLaserImg` until reaching the grid boundary
            while (isOnMap(currentX, currentY)) {
                try {
                    ImageView laserView = new ImageView(new Image(getClass().getResource(laserImgPath).toExternalForm()));
                    laserView.setFitWidth(cellWidth);
                    laserView.setFitHeight(cellHeight);
                    laserView.setPreserveRatio(true);

                    // Add the laser to the grid
                    this.add(laserView, currentX, currentY);
                    laserView.toFront();
                    laserView.setViewOrder(-2);
                    LOGGER.debug("Added laser at ({}, {})", currentX, currentY);

                    fadeOutAndRemove(laserView);
                }catch (Exception e) {
                    LOGGER.error("Failed to load laser image: {}", laserImgPath);
                    break;
                }

                // Move to the next grid cell in the chosen direction
                currentX += dx;
                currentY += dy;
            }
            LOGGER.info("Finished drawing laser from ({}, {}) in direction {}", currentX, currentY, direction);
        });
    }

    public Boolean isOnMap(int x, int y) {
        if(rows>y||y<0||cols>x||x<0){
            return false;
        }
        return true;
    }

    private void fadeOutAndRemove(ImageView laserView) {
        FadeTransition fade = new FadeTransition(Duration.seconds(1), laserView);
        fade.setDelay(Duration.seconds(2)); // fade out after 2 seconds
        fade.setFromValue(1.0);
        fade.setToValue(0.0);
        fade.setOnFinished(e -> this.getChildren().remove(laserView)); // remove laser
        fade.play();
    }


}


