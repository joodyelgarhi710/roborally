package Game;

import java.util.ArrayList;
import java.util.LinkedList;
import java.util.List;

import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

/**
 * The {@code GameMap} class represents the game board and manages its layout and fields.
 * It provides methods to create predefined maps, initialize fields, and manage player positions.
 */
public class GameMap {
    private static final Logger LOGGER = LogManager.getLogger(GameMap.class);
    private LinkedList<List<List<Field>>> gameMap;
    private ArrayList<Player> players;

    /**
     * Constructs a new GameMap object and initializes the game map as an empty LinkedList.
     */
    public GameMap() {
        gameMap = new LinkedList<>();
    }

    /**
     * Creates a map based on the provided map name. Depending on the map name, it calls the corresponding method
     * to initialize the specific map layout.
     *
     * @param map the name of the map to be created (e.g., "DizzyHighway", "Extra Crispy", "Lost Bearings", "Death Trap").
     */
    public void createMap(String map) {
        if (map.equals("DizzyHighway")) {
            createDH();
        }
        else if (map.equals("Extra Crispy")) {
            createEC();
        }
        else if (map.equals("Lost Bearings")) {
            createLB();
        }
        else if (map.equals("Death Trap")) {
            createDT();
        }
        else {
            createDH();
        }
    }

    // Valide Feldtypen sind: Empty, StartPoint, ConveyorBelt, PushPanel, Gear, Pit, Energy-
    //Space, Wall, Laser, Antenna, CheckPoint, RestartPoint

    /**
     * Creates the "DizzyHighway" map layout. Initializes the game map with specific fields and places special fields
     * like "RestartPoint" and "StartPoint".
     */
    public void createDH() {
        initalize(13, 10, "A", "5B");
        createA();
        create5B();
        placeField(7, 3, new OrientatedField("RestartPoint", "A", "bottom"));
        for (int i = 0; i < 3; i++) {
            for (int j = 0; j < 10; j++) {
                if(gameMap.get(i).get(j).isEmpty()){
                    gameMap.get(i).get(j).add(new DefaultField("Empty", "A"));
                }
            }
        }
        for (int i = 3; i < 13; i++) {
            for (int j = 0; j < 10; j++) {
                if(gameMap.get(i).get(j).isEmpty()){
                    gameMap.get(i).get(j).add(new DefaultField("Empty", "5B"));
                }
            }
        }
    }

    /**
     * Creates the "Extra Crispy" map layout. Initializes the game map with specific fields and places special fields
     * like "RestartPoint" and "StartPoint".
     */
    public void createEC() {
        initalize(13, 10, "A", "A4");
        createA();
        create4A();
        placeField(0, 0, new OrientatedField("RestartPoint", "5B", "right"));
        for (int i = 0; i < 3; i++) {
            for (int j = 0; j < 10; j++) {
                if(gameMap.get(i).get(j).isEmpty()){
                    gameMap.get(i).get(j).add(new DefaultField("Empty", "A"));
                }
            }
        }
        for (int i = 3; i < 13; i++) {
            for (int j = 0; j < 10; j++) {
                if(gameMap.get(i).get(j).isEmpty()){
                    gameMap.get(i).get(j).add(new DefaultField("Empty", "A4"));
                }
            }
        }
    }

    /**
     * Creates the "Lost Bearings" map layout. Initializes the game map with specific fields and places special fields
     * like "RestartPoint" and "StartPoint".
     */
    public void createLB() {
        initalize(13, 10, "A", "1A");
        createA();
        create1A();
        placeField(0, 0, new OrientatedField("RestartPoint", "A", "right"));
        for (int i = 0; i < 3; i++) {
            for (int j = 0; j < 10; j++) {
                if(gameMap.get(i).get(j).isEmpty()){
                    gameMap.get(i).get(j).add(new DefaultField("Empty", "A"));
                }
            }
        }
        for (int i = 3; i < 13; i++) {
            for (int j = 0; j < 10; j++) {
                if(gameMap.get(i).get(j).isEmpty()){
                    gameMap.get(i).get(j).add(new DefaultField("Empty", "1A"));
                }
            }
        }
    }


    // Valide Feldtypen sind: Empty, StartPoint, ConveyorBelt, PushPanel, Gear, Pit, Energy-
    //Space, Wall, Laser, Antenna, CheckPoint, RestartPoint


    /**
     * Creates the "Death Trap" map layout. Initializes the game map with specific fields and places special fields
     * like "RestartPoint", "StartPoint", and various obstacles.
     */
    public void createDT() {
        for (int i = 0; i < 13; i++) {
            gameMap.add(new LinkedList<>());
            for (int j = 0; j < 10; j++) {
                gameMap.getLast().add(new LinkedList<>());
            }
        }
        placeField(2, 0, new Belt("2A","left","right",1));
        placeField(3, 0, new Belt("2A","left","right",1));
        placeField(4, 0, new Belt("2A","left","bottom",1));
        placeField(10, 0, new Belt("A","left","right",1));
        placeField(0,1, new CounterField("CheckPoint","2A",5));
        placeField(1,1, new PushPanel("2A","bottom", false));
        placeField(1, 1, new Wall("2A", "top"));
        placeField(3, 1, new Wall("2A", "bottom"));
        placeField(4, 1, new Belt("2A", "top","right",1));
        placeField(5, 1, new Belt("2A", "left","right",1));
        placeField(7, 1, new DefaultField("Pit","2A"));
        placeField(8, 1, new PushPanel("2A","left", false));
        placeField(8, 1, new Wall("2A", "right"));
        placeField(9, 1, new Belt("2A", "top","bottom",1));
        placeField(11,1, new DefaultField("StartPoint","A"));
        placeField(1, 2, new DefaultField("Pit","2A"));
        placeField(2,2, new PushPanel("2A","right", false));
        placeField(2, 2, new Wall("2A", "left"));
        placeField(3, 2, new DefaultField("Pit","2A"));
        placeField(4, 2, new CounterField("EnergySpace", "2A", 1));
        placeField(6, 2, new CounterField("EnergySpace", "2A", 1));
        placeField(7,2, new PushPanel("2A","bottom", false));
        placeField(7, 2, new Wall("2A", "top"));
        placeField(8,2, new CounterField("CheckPoint","2A",4));
        placeField(9, 2, new Belt("2A", "top","bottom",1));
        placeField(11, 2, new Wall("A", "top"));
        placeField(2, 3, new CounterField("EnergySpace", "2A", 1));
        placeField(4,3, new PushPanel("2A","top", false));
        placeField(4, 3, new Wall("2A", "bottom"));
        placeField(7, 3, new DefaultField("Pit","2A"));
        placeField(8, 3, new Wall("2A", "left"));
        placeField(9, 3, new Belt("2A", "top","bottom",1));
        placeField(12,3, new DefaultField("StartPoint","A"));
        placeField(1,4, new Belt("2A", "bottom","top",1));
        placeField(3, 4, new DefaultField("Pit","2A"));
        placeField(4,4, new CounterField("CheckPoint","2A",2));
        placeField(6,4, new PushPanel("2A","bottom", false));
        placeField(6, 4, new Wall("2A", "top"));
        placeField(8,4, new Belt("2A", "right","bottom",1));
        placeField(9,4, new Belt("2A", "top","left",1));
        placeField(10,4, new Wall("A", "left"));
        placeField(11,4, new DefaultField("StartPoint","A"));
        placeField(0, 5, new Belt("2A", "bottom", "right",1));
        placeField(1, 5, new Belt("2A", "left", "top",1));
        placeField(3,5, new PushPanel("2A","top", false));
        placeField(3, 5, new Wall("2A", "bottom"));
        placeField(4,5, new PushPanel("2A","bottom", false));
        placeField(4, 5, new Wall("2A", "top"));
        placeField(5, 5, new Wall("2A", "bottom"));
        placeField(6, 5, new DefaultField("Pit","2A"));
        placeField(8, 5, new Belt("2A", "top", "bottom",1));
        placeField(10,5, new Wall("A", "left"));
        placeField(11,5, new DefaultField("StartPoint","A"));
        placeField(12, 5, new OrientatedField("Antenna", "2", "bottom"));
        placeField(0, 6, new Belt("2A", "bottom","top",1));
        placeField(1, 6, new Wall("2A", "right"));
        placeField(2, 6, new DefaultField("Pit", "2A"));
        placeField(4, 6, new CounterField("EnergySpace", "2A", 1));
        placeField(7, 6, new CounterField("EnergySpace", "2A", 1));
        placeField(12,6, new DefaultField("StartPoint","A"));
        placeField(0, 7, new Belt("2A", "bottom","top",1));
        placeField(1, 7, new CounterField("CheckPoint","2A", 1));
        placeField(2, 7, new PushPanel("2A","top", false));
        placeField(2, 7, new Wall("2A", "bottom"));
        placeField(3, 7, new CounterField("EnergySpace", "2A", 1));
        placeField(6, 7, new DefaultField("Pit","2A"));
        placeField(7, 7, new PushPanel("2A","left", false));
        placeField(7, 7, new Wall("2A", "right"));
        placeField(8, 7, new DefaultField("Pit","2A"));
        placeField(11, 7, new Wall("A", "bottom"));
        placeField(0, 8, new Belt("2A", "bottom","top",1));
        placeField(1,8, new PushPanel("2A","right", false));
        placeField(1, 8, new Wall("2A", "left"));
        placeField(2, 8, new DefaultField("Pit", "2A"));
        placeField(4, 8, new Belt("2A", "right","left",1));
        placeField(5, 8, new Belt("2A", "bottom","left",1));
        placeField(6, 8, new Wall("2A", "top"));
        placeField(7, 8, new CounterField("CheckPoint","2A", 3));
        placeField(8,8, new PushPanel("2A","top", false));
        placeField(8, 8, new Wall("2A", "bottom"));
        placeField(11,8, new DefaultField("StartPoint","A"));
        placeField(5, 9, new Belt("2A", "right","top",1));
        placeField(6, 9, new Belt("2A", "right","left",1));
        placeField(7, 9, new Belt("2A", "right","left",1));
        placeField(8, 9, new Belt("2A", "right","left",1));
        placeField(10, 9, new Belt("A", "left","right",1));
        placeField(12, 9, new OrientatedField("RestartPoint", "A", "left"));
        for (int i = 0; i < 13; i++) {
            for (int j = 0; j < 10; j++) {
                if(gameMap.get(i).get(j).isEmpty()){
                    gameMap.get(i).get(j).add(new DefaultField("Empty", "ganzBöserError"));
                }
            }
        }
    }


    /**
     * Initializes the game map with specified dimensions and starting points.
     *
     * @param x the number of rows in the map.
     * @param y the number of columns in the map.
     * @param startBoard the identifier for the start board.
     * @param mainBoard the identifier for the main board.
     */
    public void initalize(int x, int y, String startBoard, String mainBoard) {
        for (int i = 0; i < x; i++) {
            gameMap.add(new LinkedList<>());
            for (int j = 0; j < y; j++) {
                gameMap.getLast().add(new LinkedList<>());
            }
        }
    }


    /**
     * Places a specific field at the given coordinates on the map.
     *
     * @param x the row index where the field should be placed.
     * @param y the column index where the field should be placed.
     * @param field the field to be placed at the specified coordinates.
     */
    public void placeField(int x, int y, Field field) {
        gameMap.get(x).get(y).add(field);

        // Log when a CheckPoint is placed
        if (field instanceof CounterField && field.getType().equals("CheckPoint")) {
            CounterField checkpoint = (CounterField) field;
            LOGGER.info("Placing Checkpoint {} at ({}, {})", checkpoint.getCount(), x, y);
        }
    }




    /**
     * Creates the layout for the 'A' field.
     * This method places various objects such as walls, belts, and fields on specific positions to create the layout for the 'A' field.
     */
    public void createA() {
        placeField(2, 0, new Belt("A", "right", "left", 1));
        placeField(1, 1, new DefaultField("StartPoint", "A"));
        placeField(1, 2, new Wall("A", "top"));
        placeField(0, 3, new DefaultField("StartPoint", "A"));
        placeField(1, 4, new DefaultField("StartPoint", "A"));
        placeField(1, 5, new DefaultField("StartPoint", "A"));
        placeField(0, 6, new DefaultField("StartPoint", "A"));
        placeField(1, 8, new DefaultField("StartPoint", "A"));
        placeField(1, 7, new Wall("A", "bottom"));
        placeField(2, 9, new Belt("A", "right", "left", 1));
        placeField(2, 4, new Wall("A", "right"));
        placeField(2, 5, new Wall("A", "right"));
        placeField(0, 4, new OrientatedField("Antenna", "A", "right"));
    }


    /**
     * Creates the layout for the '5B' field.
     * This method places various objects such as belts, energy spaces, lasers, walls, and counters on specific positions to create the layout for the '5B' field.
     */
    public void create5B() {
        placeField(3, 7, new Belt("5B", "right", "left", 2));
        placeField(3, 8, new Belt("5B", "right", "left", 2));
        placeField(3, 9, new CounterField("EnergySpace", "5B", 1));
        placeField(5, 2, new CounterField("EnergySpace", "5B", 1));
        placeField(7, 5, new CounterField("EnergySpace", "5B", 1));
        placeField(8, 4, new CounterField("EnergySpace", "5B", 1));
        placeField(10, 7, new CounterField("EnergySpace", "5B", 1));
        placeField(12, 0, new CounterField("EnergySpace", "5B", 1));
        placeField(6, 3, new Laser("5B", 1,"vertical"));
        placeField(6, 4, new Laser("5B", 1, "vertical"));
        placeField(6, 6, new Laser("5B", 1, "horizontal"));
        placeField(7, 6, new Laser("5B", 1, "horizontal"));
        placeField(8, 3, new Laser("5B", 1, "horizontal"));
        placeField(9, 3, new Laser("5B", 1, "horizontal"));
        placeField(9, 5, new Laser("5B", 1, "vertical"));
        placeField(9, 6, new Laser("5B", 1, "vertical"));
        placeField(6, 3, new Wall("5B", "top"));
        placeField(6, 4, new Wall("5B", "bottom"));
        placeField(6, 6, new Wall("5B", "left"));
        placeField(7, 6, new Wall("5B", "right"));
        placeField(9, 6, new Wall("5B", "bottom"));
        placeField(9, 5, new Wall("5B", "top"));
        placeField(9, 3, new Wall("5B", "right"));
        placeField(8, 3, new Wall("5B", "left"));
        placeField(4, 0, new Belt("5B", "bottom", "top", 2));
        placeField(5, 0, new Belt("5B", "bottom", "top", 2));
        placeField(4, 1, new Belt("5B", "bottom", "right", "top", 2));
        placeField(5, 1, new Belt("5B", "left", "top", "right", 2));
        placeField(12, 1, new Belt("5B", "left", "right", 2));
        placeField(12, 2, new Belt("5B", "left", "right", 2));
        placeField(11, 1, new Belt("5B", "left", "right", "bottom", 2));
        placeField(11, 2, new Belt("5B", "top", "right", "bottom", 2));
        placeField(10, 9, new Belt("5B", "top", "bottom", 2));
        placeField(11, 9, new Belt("5B", "top", "bottom", 2));
        placeField(10, 8, new Belt("5B", "right", "bottom", "left", 2));
        placeField(11, 8, new Belt("5B", "top", "bottom", "left", 2));
        placeField(4, 7, new Belt("5B", "bottom", "top", "left", 2));
        placeField(4, 8, new Belt("5B", "right", "top", "left", 2));

        for (int i = 0; i < 5; i++) {
            placeField(4, 2 + i, new Belt("5B", "bottom", "top", 2));
            placeField(6 + i, 1, new Belt("5B", "left", "right", 2));
            placeField(5 + i, 8, new Belt("5B", "right", "left", 2));
            placeField(11, 3 + i, new Belt("5B", "top", "bottom", 2));
        }
        placeField(12, 3, new CounterField("CheckPoint", "5B", 1));
    }

    // Valide Feldtypen sind: Empty, StartPoint, ConveyorBelt, PushPanel, Gear, Pit, Energy-
    //Space, Wall, Laser, Antenna, CheckPoint, RestartPoint
    /**
     * Creates the layout for the '4A' field.
     * This method places various objects such as walls, belts, lasers, counters, and pits on specific positions to create the layout for the '4A' field.
     */
    public void create4A() {
        placeField(3, 4, new Wall("4A", "top"));
        placeField(3, 4, new CounterField("EnergySpace", "4A", 1));
        placeField(3, 5, new Wall("4A", "bottom"));
        placeField(3, 9, new CounterField("EnergySpace", "4A", 1));
        placeField(4, 0, new Belt("4A", "bottom", "top", 2));
        placeField(4, 1, new Belt("4A", "bottom", "top", 2));
        placeField(4, 2, new Belt("4A", "bottom", "top", 2));
        placeField(4, 3, new Belt("4A", "top", "right", 2));
        placeField(4, 6, new Belt("4A", "right", "bottom", 2));
        placeField(4, 7, new Belt("4A", "top", "bottom", 2));
        placeField(4, 8, new Belt("4A", "top", "bottom", 2));
        placeField(4, 9, new Wall("4A", "left"));
        placeField(4, 9, new Laser("4A", 1, "horizontal"));
        placeField(5, 2, new CounterField("CheckPoint", "4A", 4));
        placeField(5, 2, new Wall("4A", "top"));
        placeField(5, 2, new Laser("4A", 1, "horizontal"));
        placeField(5, 3, new Laser("4A", 1, "horizontal"));
        placeField(5, 3, new Belt("4A", "right", "left", 2));
        placeField(5, 4, new Laser("4A", 1, "horizontal"));
        placeField(5, 5, new Laser("4A", 1, "horizontal"));
        placeField(5, 6, new Laser("4A", 1, "horizontal"));
        placeField(5, 6, new Belt("4A", "right", "left", 2));
        placeField(5, 7, new CounterField("CheckPoint", "4A", 2));
        placeField(5, 7, new Wall("4A", "bottom"));
        placeField(5, 7, new Laser("4A", 1, "horizontal"));
        placeField(5, 9, new Laser("4A", 1, "horizontal"));
        placeField(6, 1, new Belt("4A", "bottom", "right", 1));
        placeField(6, 2, new DefaultField("Pit", "4A"));
        placeField(6, 3, new DefaultField("Pit", "4A"));
        placeField(6, 4, new OrientatedField("Gear", "4A", "clockwise"));
        placeField(6, 5, new Wall("4A", "left"));
        placeField(6, 6, new DefaultField("Pit", "4A"));
        placeField(6, 7, new DefaultField("Pit", "4A"));
        placeField(6, 9, new Wall("4A", "right"));
        placeField(6, 9, new Laser("4A", 1, "horizontal"));
        placeField(7, 1, new Belt("4A", "left", "right", 1));
        placeField(7, 3, new Laser("4A", 1, "horizontal"));
        placeField(7, 3, new Wall("4A", "left"));
        placeField(7, 5, new CounterField("EnergySpace", "4A", 1));
        placeField(7, 6, new Laser("4A", 1, "horizontal"));
        placeField(7, 6, new Wall("4A", "left"));
        placeField(8, 0, new CounterField("EnergySpace", "4A", 1));
        placeField(8, 3, new Laser("4A", 1, "horizontal"));
        placeField(8, 3, new Wall("4A", "right"));
        placeField(8, 6, new Laser("4A", 1, "horizontal"));
        placeField(8, 6, new Wall("4A", "right"));
        placeField(8, 8, new Belt("4A", "right", "left", 1));
        placeField(9, 0, new Wall("4A", "left"));
        placeField(9, 0, new Laser("4A", 1, "horizontal"));
        placeField(9, 2, new DefaultField("Pit", "4A"));
        placeField(9, 3, new DefaultField("Pit", "4A"));
        placeField(9, 4, new Wall("4A", "right"));
        placeField(9, 5, new OrientatedField("Gear", "4A", "counterclockwise"));
        placeField(9, 6, new DefaultField("Pit", "4A"));
        placeField(9, 7, new DefaultField("Pit", "4A"));
        //
        placeField(9, 8, new Belt("4A", "top", "left", 1));
        placeField(10, 0, new Laser("4A", 1, "horizontal"));
        placeField(10, 2, new CounterField("CheckPoint", "4A", 1));
        placeField(10, 2, new Wall("4A", "top"));
        placeField(10, 2, new Laser("4A", 1, "horizontal"));
        placeField(10, 3, new Laser("4A", 1, "horizontal"));
        placeField(10, 3, new Belt("4A", "left", "right", 2));
        placeField(10, 4, new Laser("4A", 1, "horizontal"));
        placeField(10, 5, new Laser("4A", 1, "horizontal"));
        placeField(10, 6, new Laser("4A", 1, "horizontal"));
        placeField(10, 6, new Belt("4A", "left", "right", 2));
        placeField(10, 7, new CounterField("CheckPoint", "4A", 3));
        placeField(10, 7, new Wall("4A", "bottom"));
        placeField(10, 7, new Laser("4A", 1, "horizontal"));
        placeField(11, 0, new Wall("4A", "right"));
        placeField(11, 0, new Laser("4A", 1, "horizontal"));
        placeField(11, 1, new Belt("4A", "bottom", "top", 2));
        placeField(11, 2, new Belt("4A", "bottom", "top", 2));
        placeField(11, 3, new Belt("4A", "left", "top", 2));
        placeField(11, 4, new CounterField("EnergySpace", "4A", 1));
        placeField(11, 6, new Belt("4A", "left", "bottom", 2));
        placeField(11, 7, new Belt("4A", "top", "bottom", 2));
        placeField(11, 8, new Belt("4A", "top", "bottom", 2));
        placeField(11, 9, new Belt("4A", "top", "bottom", 2));
        placeField(12, 4, new Wall("4A", "top"));
        placeField(12, 5, new Wall("4A", "bottom"));
    }

    // Valide Feldtypen sind: Empty, StartPoint, ConveyorBelt, PushPanel, Gear, Pit, Energy-
    //Space, Wall, Laser, Antenna, CheckPoint, RestartPoint
    /**
     * Creates the specific field layout for "1A". The layout includes various types of fields such as belts, walls,
     * lasers, gears, energy spaces, pits, and checkpoints placed at specific coordinates on the game map.
     */
    public void create1A() {
        placeField(4, 0, new Belt("1A", "bottom", "top", 1));
        placeField(11, 0, new Belt("1A", "top", "bottom", 1));
        placeField(3, 1, new Belt("1A", "left", "right", 1));
        placeField(4, 1, new Belt("1A", "left", "top", 1));
        placeField(6, 1, new Belt("1A", "left", "right", 1));
        placeField(7, 1, new Belt("1A", "left", "right", 1));
        placeField(8, 1, new Belt("1A", "right", "left", 1));
        placeField(9, 1, new Belt("1A", "right", "left", 1));
        placeField(11, 1, new Belt("1A", "top", "right", 1));//?
        placeField(12, 1, new Belt("1A", "left", "right", 1));
        placeField(5, 2, new CounterField("EnergySpace", "1A", 1));
        placeField(6, 2, new DefaultField("Pit", "1A"));
        placeField(8, 2, new CounterField("CheckPoint", "1A", 3));
        placeField(9, 2, new DefaultField("Pit", "1A"));
        placeField(10, 2, new CounterField("EnergySpace", "1A", 1));
        placeField(5, 3, new Belt("1A", "bottom", "top", 2));
        placeField(6, 3, new Wall("1A", "left"));
        placeField(6, 3, new Laser("4A", 1, "horizontal"));
        placeField(7, 3, new Laser("4A", 1, "horizontal"));
        placeField(8, 3, new Laser("4A", 1, "horizontal"));
        placeField(9, 3, new Laser("4A", 1, "horizontal"));
        placeField(9, 3, new Wall("1A", "right"));
        placeField(10, 3, new Belt("1A", "bottom", "top", 2));
        placeField(5, 4, new OrientatedField("Gear", "1A", "counterclockwise"));
        placeField(7, 4, new CounterField("EnergySpace", "1A", 1));
        placeField(8, 4, new OrientatedField("Gear", "1A", "counterclockwise"));
        placeField(10, 4, new OrientatedField("Gear", "1A", "clockwise"));
        placeField(11, 4, new CounterField("CheckPoint", "1A", 1));
        placeField(4, 5, new CounterField("CheckPoint", "1A", 2));
        placeField(5, 5, new OrientatedField("Gear", "1A", "clockwise"));
        placeField(7, 5, new OrientatedField("Gear", "1A", "clockwise"));
        placeField(8, 5, new CounterField("EnergySpace", "1A", 1));
        placeField(10, 5, new OrientatedField("Gear", "1A", "counterclockwise"));
        placeField(5, 6, new Belt("1A", "top", "bottom", 2));
        placeField(6, 6, new Wall("1A", "left"));
        placeField(6, 6, new Laser("4A", 1, "horizontal"));
        placeField(7, 6, new Laser("4A", 1, "horizontal"));
        placeField(8, 6, new Laser("4A", 1, "horizontal"));
        placeField(9, 6, new Laser("4A", 1, "horizontal"));
        placeField(9, 6, new Wall("1A", "right"));
        placeField(10, 6, new Belt("1A", "top", "bottom", 2));
        placeField(5, 7, new CounterField("EnergySpace", "1A", 1));
        placeField(6, 7, new DefaultField("Pit", "1A"));
        placeField(8, 7, new CounterField("CheckPoint", "1A", 4));
        placeField(9, 7, new DefaultField("Pit", "1A"));
        placeField(10, 7, new CounterField("EnergySpace", "1A", 1));
        placeField(3, 8, new Belt("1A", "right", "left", 1));
        placeField(4, 8, new Belt("1A", "bottom", "left", 1));
        placeField(11, 8, new Belt("1A", "right", "bottom", 1));
        placeField(12, 8, new Belt("1A", "right", "left", 1));
        placeField(4, 9, new Belt("1A", "bottom", "top", 1));
        placeField(11, 9, new Belt("1A", "top", "bottom", 1));
    }



    /**
     * Returns the next position based on the current position and the specified direction.
     *
     * @param current The current position of the player or robot.
     * @param direction The direction to move (TOP, RIGHT, BOTTOM, LEFT).
     * @return The new position after moving in the specified direction.
     */
    public Position getNextPosition(Position current, Direction direction) {
        switch (direction) {
            case TOP:
                return new Position(current.getX(), current.getY() - 1);

            case RIGHT:
                return new Position(current.getX() + 1, current.getY());

            case BOTTOM:
                return new Position(current.getX(), current.getY() + 1);

            case LEFT:
                return new Position(current.getX() - 1, current.getY());

            default:
                return current;
        }

    }


//    /**
//     * Finds the first free starting position for a player. The starting positions are predefined and
//     * are checked to ensure they are not already occupied by another player.
//     *
//     * @return The first free starting position.
//     * @throws IllegalStateException If no free starting positions are available.
//     */
//    //todo move this out of here
//    public Position getFreeStartingPosition() {
//        List<Position> startingPositions = List.of(new Position(0, 0), new Position(1, 1), new Position(2, 2));
//
//        for (Position pos : startingPositions) {
//            boolean occupied = false;
//            for (Player player : players) {
//                if (player.getRobot().getPosition().equals(pos)) {
//                    occupied = true;
//                    break;
//                }
//            }
//            if (!occupied) {
//                return pos;
//            }
//
//        }
//        throw new IllegalStateException("No free starting positions available");
//    }

//    /**
//     * Checks if the specified position is free (i.e., not occupied by any player).
//     *
//     * @param position The position to check.
//     * @return true if the position is free, false otherwise.
//     */
//    //todo move this out of here
//    public boolean isPositionFree(Position position) {
//        for (Player player : players) {
//            if (player.getRobot().getPosition().equals(position)) {
//                return false;
//            }
//        }
//        return true;
//    }


    /**
     * Gets the field at the specified position on the game map. The game map consists of a list of fields,
     * and this method returns the first field at the given coordinates.
     *
     * @param position The position to retrieve the field from.
     * @return The field at the specified position.
     * @throws IllegalArgumentException If the position is invalid (outside the bounds of the game map).
     */
    public Field getFieldAt(Position position) {
        if (position.getX() >= 0 && position.getX() < gameMap.size()
                && position.getY() >= 0 && position.getY() < gameMap.get(position.getX()).size()) {
            List<Field> fields = gameMap.get(position.getX()).get(position.getY());
            if (!fields.isEmpty()) {
                LOGGER.debug(" FieldsAt methode:{} ",fields);
                return fields.get(0); // Assuming the first field in the list is the primary one
            }
        } else {
            Field offMap = new Field();
            offMap.setType("OffMap");
            return offMap;
        }
        throw new IllegalArgumentException("Invalid position: " + position);

    }





    /**
     * Gets the game map, which is represented as a list of lists of lists of fields.
     *
     * @return The game map.
     */
    public List<List<List<Field>>> getGameMap() {
        return gameMap;
    }





}
