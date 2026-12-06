package Game;

import Network.*;
import Server.GameServer;
import Server.PlayerHandler;

import java.util.ArrayList;
import java.util.LinkedList;
import java.util.List;

import javafx.scene.image.Image;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

import static Game.EnergySource.ENERGY_SPACE;
import static Server.GameServer.getActiveGame;
import static Server.GameServer.send2all;

/**
 * Represents the main game logic, including board management, player actions, and game state updates.
 */
public class Game {
    private static final Logger LOGGER = LogManager.getLogger(Game.class);
    private final GameMap board;
    private Deck upgradeDeck;
    private Deck programingDeck;
    private boolean gameFinished;
    private int totalCheckpoints;
    private ArrayList<PlayerHandler> connectedPlayers;
    private GameServer server;

    /**
     * Constructor to initialize a game with players, connected players, and a server.
     *
     * @param connectedPlayers the list of connected players
     * @param server           the game server instance
     */
    public Game(ArrayList<PlayerHandler> connectedPlayers, GameServer server) {
        this.board = new GameMap();
        //this.players = players;
        // this.connectedPlayers= new ArrayList<>();
        this.connectedPlayers = connectedPlayers;
        this.server = server;
    }


    /**
     * Constructor to initialize a game with a specified number of checkpoints.
     *
     * @param totalCheckpoints the total number of checkpoints in the game
     */
    public Game(int totalCheckpoints) {
        board = new GameMap();
        // players= new ArrayList<>();
        this.gameFinished = false;
        this.totalCheckpoints = totalCheckpoints;

    }

    /**
     * Retrieves the list of players in the game.
     *
     * @return the list of players
     */
    public ArrayList<Player> getPlayers() {
        // return players;
        ArrayList<Player> list = new ArrayList<>();
        for (PlayerHandler ph : connectedPlayers) {
            list.add(ph.getPlayer());
        }
        return list;
    }

    /**
     * Finds the first free starting position for a new player. The
     * 'startingPositions' list defines the positions we try in order.
     *
     * @return The first free starting position.
     * @throws IllegalStateException If no free starting positions are left.
     */
    public Position getFreeStartingPosition() {
        LOGGER.info("Attempting to find a free starting position...");

        ArrayList<Position> startingPositions = new ArrayList<>();
        List<List<List<Field>>> gameMap = board.getGameMap();

        for (int x = 0; x < gameMap.size(); x++) {
            for (int y = 0; y < gameMap.get(x).size(); y++) {
                List<Field> fieldsAtPosition = gameMap.get(x).get(y);
                for (Field field : fieldsAtPosition) {
                    if (field.getType().equals("StartPoint")) {
                        startingPositions.add(new Position(x, y));
                    }
                }
            }
        }
        for (Position pos : startingPositions) {
            LOGGER.debug("Checking position {} for availability...", pos);
            if (isPositionFree(pos)) {
                LOGGER.info("Found free starting position at {}", pos);
                return pos;
            }
        }
        LOGGER.error("No free starting positions available!");
        throw new IllegalStateException("No free starting positions available");
    }

    /**
     * Checks if the specified position is free (i.e., not occupied
     * by any existing player).
     *
     * @param position The position to check.
     * @return true if the position is free, false otherwise.
     */
    public boolean isPositionFree(Position position) {
        LOGGER.debug("Checking if position {} is free...", position);
        for (PlayerHandler ph : connectedPlayers) {
            if (ph.getPlayer().getRobot().getPosition().equals(position)) {
                LOGGER.debug("Position {} is occupied by player {}", position, ph.getClientID());
                return false;
            }
        }
        LOGGER.debug("Position {} is free.", position);
        return true;
    }

    /**
     * Searches the game board for the field whose type is "Antenna".
     *
     * @return The Position of the antenna if found.
     * @throws IllegalStateException if no antenna is found on the board.
     */
    public Position getAntennaPosition() {
        LOGGER.info("Searching for antenna on the board...");
        if (board == null) {
            LOGGER.error("Cannot find antenna: Game board is not initialized!");
            throw new IllegalStateException("Game board is not initialized.");
        }

        List<List<List<Field>>> map = board.getGameMap();

        for (int x = 0; x < map.size(); x++) {
            for (int y = 0; y < map.get(x).size(); y++) {
                List<Field> fieldsAt = map.get(x).get(y);
                for (Field field : fieldsAt) {
                    if ("Antenna".equals(field.getType())) {
                        LOGGER.info("Found antenna at Position({}, {})", x, y);
                        return new Position(x, y);
                    }
                }
            }
        }

        LOGGER.error("No antenna found on the board!");
        throw new IllegalStateException("No antenna found on the board.");
    }

    /**
     * Determines which players (PlayerHandlers) take their turn first based on
     * distance to the antenna, then breaks ties by a clockwise angle comparison.
     *
     * @return A sorted list of PlayerHandlers in ascending order of priority:
     * index 0 is highest priority, index 1 is next, and so on.
     */
    public List<PlayerHandler> getPriorityTurnOrder() {
        LOGGER.info("Determining priority turn order...");
        if (board == null) {
            LOGGER.error("Game board is not initialized. Cannot determine priority.");
            throw new IllegalStateException("Game board is not initialized. Cannot determine priority.");
        }


        Position antennaPos = getAntennaPosition();
        if (antennaPos == null) {
            LOGGER.error("Antenna position is not defined on the board.");
            throw new IllegalStateException("Antenna position is not defined on the board.");
        }


        List<PlayerHandler> sortedPlayers = new ArrayList<>(connectedPlayers);
        LOGGER.debug("Sorting players by distance and angle from antenna at {}", antennaPos);


        sortedPlayers.sort((ph1, ph2) -> {
            Position pos1 = ph1.getPlayer().getRobot().getPosition();
            Position pos2 = ph2.getPlayer().getRobot().getPosition();

            // Calculate grid distance to antenna.
            int dist1 = gridDistance(antennaPos, pos1);
            int dist2 = gridDistance(antennaPos, pos2);

            LOGGER.debug("Player {} is at distance {} from the antenna.", ph1.getClientID(), dist1);
            LOGGER.debug("Player {} is at distance {} from the antenna.", ph2.getClientID(), dist2);

            if (dist1 != dist2) {
                return Integer.compare(dist1, dist2);  // First compare by distance.
            } else {
                // If players are equidistant, compare by angle.
                double angle1 = clockwiseAngle(antennaPos, pos1);
                double angle2 = clockwiseAngle(antennaPos, pos2);

                LOGGER.debug("Player {} has an angle of {}°.", ph1.getClientID(), angle1);
                LOGGER.debug("Player {} has an angle of {}°.", ph2.getClientID(), angle2);

                return Double.compare(angle1, angle2);  // Then compare by angle.
            }
        });
        connectedPlayers.clear();
        connectedPlayers.addAll(sortedPlayers);


        LOGGER.debug("Final sorted turn order:");
        for (int i = 0; i < sortedPlayers.size(); i++) {
            LOGGER.debug("#{} -> Player {} at {}",
                    i + 1, sortedPlayers.get(i).getClientID(),
                    sortedPlayers.get(i).getPlayer().getRobot().getPosition());
        }

        return sortedPlayers;
    }

    /**
     * Calculates a "Manhattan" grid distance between two positions on the board:
     * row difference plus column difference. Handy for grid-based games.
     */
    private int gridDistance(Position a, Position b) {
        return Math.abs(a.getX() - b.getX()) + Math.abs(a.getY() - b.getY());

    }

    /**
     * Computes the angle in degrees from the antenna to a given position, measured
     * clockwise from the antenna’s "straight right" axis. The smaller the angle,
     * the earlier the player is in tie-breaking order.
     */
    private double clockwiseAngle(Position antenna, Position robotPos) {
        double dx = robotPos.getX() - antenna.getX();
        double dy = robotPos.getY() - antenna.getY();

        double angleRadians = Math.atan2(dy, dx);
        double angleDegrees = Math.toDegrees(angleRadians);

        if (angleDegrees < 0) {
            angleDegrees += 360;
        }
        LOGGER.debug("Player at {} has clockwise angle {}° from antenna {}",
                robotPos, angleDegrees, antenna);

        return angleDegrees;
    }


    /**
     * Starts the game by creating a map for the selected map name.
     *
     * @param selectedMap the name of the selected map
     * @return the generated game map
     */
    public LinkedList<List<List<Field>>> startGame(String selectedMap) {
        board.createMap(selectedMap);

        // Count the number of checkpoints
        int checkpointCount = countCheckpoints();
        this.totalCheckpoints = checkpointCount; // Store the correct total checkpoints

        LOGGER.info("DEBUG: Total Checkpoints on the board = {}", totalCheckpoints);

        return (LinkedList) board.getGameMap();
    }

    private int countCheckpoints() {
        int count = 0;
        List<List<List<Field>>> map = board.getGameMap();

        for (int x = 0; x < map.size(); x++) {
            for (int y = 0; y < map.get(x).size(); y++) {
                for (Field field : map.get(x).get(y)) {
                    if (field instanceof CounterField && field.getType().equals("CheckPoint")) {
                        CounterField checkpoint = (CounterField) field;
                        count++;
                        LOGGER.info("Detected Checkpoint {} at ({}, {})", checkpoint.getCount(), x, y);
                    }
                }
            }
        }

        LOGGER.info("Total Checkpoints found: {}", count);
        return count;
    }


    /**
     * Retrieves a player by their unique ID.
     *
     * @param id the player's ID
     * @return the player instance if found, otherwise {@code null}
     */
//    public Player getPlayerByID(int id){
//        for (PlayerHandler ph : connectedPlayers){
//
//        }
//        if (players == null || players.isEmpty()) {
//            LOGGER.error("No players available to search for ID: {}" , id);
//            return null;
//        }
//       for (Player player: players){
//           if (player.getID()==id){
//               return player;
//           }
//
//       }
//       return null;
//    }
    public Player getPlayerByID(int id) {
        for (PlayerHandler ph : connectedPlayers) {
            if (ph.getPlayer().getID() == id) {
                return ph.getPlayer();
            }
        }
        LOGGER.error("No player found with ID: {}", id);
        return null;
    }
//    /**
//     * Checks if the game has finished.
//     *
//     * @return {@code true} if the game is finished, otherwise {@code false}
//     */
//    public boolean isGameFinished() {
//        if (gameFinished)
//            return true;
//        for (Player player : players) {
//            if (player.hasReachedAllCheckpoints(totalCheckpoints)) {
//                gameFinished = true;
//                LOGGER.info("Game Finished");
//                return true;
//            }
//        }
//        long activePlayers= players.stream().filter(p -> p.getRobot().getDamage() < 10).count();
//        if (activePlayers <=1){
//            gameFinished=true;
//            LOGGER.info("Game Finished");
//            return true;
//        }
//        return false;
//    }

    /**
     * Marks the game as finished.
     */
    public void finishGame() {
        gameFinished = true;
    }


    /**
     * Determines if the given player has won the game by checking if they have
     * reached all required checkpoints. Uses connectedPlayers instead of players.
     *
     * @param player the Player object to check
     * @return true if the player has won, false otherwise
     */
    public boolean hasPlayerWon(Player player) {
        if (player.getCheckpoints().size() == totalCheckpoints) {// Player has reached all checkpoints
            LOGGER.warn("DEBUG: totalCheckpoints = {}, Player {} has collected = {}",
                    totalCheckpoints, player.getID(), player.getCheckpoints().size());

            boolean allCheckpointsReached = true;

            LOGGER.info("Checking win condition for Player {}: Checkpoints collected = {}, Total required = {}, Result = {}",
                    player.getID(), player.getCheckpoints().size(), totalCheckpoints, allCheckpointsReached);

            if (server.allPlayersHaveExecutedCurrentRegister()) {
                LOGGER.info("All players have finished register {}. Declaring Player {} as the winner!", server.getCurrentRegister(), player.getID());
                server.send2all(new Message<>("GameFinished", new GameFinishedBody(player.getID())));
                server.getActiveGame().finishGame();
                return allCheckpointsReached;
            } else {
                LOGGER.info("Player {} has reached all checkpoints, but must wait for others to finish register {}.", player.getID(), server.getCurrentRegister());
            }
        }
        return false;
    }





    /**
     * Retrieves the game board.
     *
     * @return the game board instance
     */
    public GameMap getBoard() {
        return board;
    }

    public int getTotalCheckpoints() {
        return totalCheckpoints;
    }


//    /**
//     * Checks if a player has collided with a pit and handles the reboot process if necessary.
//     *
//     * @param player the player to check
//     */
//    public void checkForPitCollision(Player player) {
//        Position robotPosition = player.getRobot().getPosition();
//        Field currentField = board.getFieldAt(robotPosition);
//
//        if (currentField.getType().equals("Pit")) {
//            LOGGER.info("Player {} has fallen into a pit!",  player.getID());
//            server.handleReboot(player);
//            LOGGER.info("Player {} has rebooted.", player.getID() );
//        }
//    }

    /**
     * Moves the player based on the card drawn.
     * The movement is applied in the direction the player is currently facing.
     * If the player hits a wall or moves off the board, the player will be rebooted.
     *
     * @param playerID         The ID of the player to move.
     * @param card             The card that dictates the movement.
     * @param connectedPlayers The list of all connected players.
     * @param player           The player to be moved.
     */
    public void movePlayer(int playerID, String card, ArrayList<PlayerHandler> connectedPlayers, Player player, Direction direction) {
        synchronized (connectedPlayers) {
            if (connectedPlayers == null || connectedPlayers.isEmpty()) {
                LOGGER.error("ConnectedPlayers is null or empty. Cannot move player.");
                return;
            }

            PlayerHandler playerHandler = null;
            for (PlayerHandler handler : connectedPlayers) {
                if (handler.getClientID() == playerID) {
                    playerHandler = handler;
                    break;
                }
            }
            if (playerHandler == null) {
                LOGGER.warn("Player with ID {} not found.", playerID);
                return;
            }
            int moveDistance = 0;

            switch (card) {
                case "Move 1":
                    moveDistance = 1;
                    break;
                case "Move 2":
                    moveDistance = 2;
                    break;
                case "Move 3":
                    moveDistance = 3;
                    break;
                case "Backup":
                    moveDistance = -1;
                    break;
                default:
                    return;
            }
            LOGGER.debug("The gameplayer is {} ", player.getID());
            LOGGER.debug("The gameplayer is on x: {} ", player.getRobot().getPosition().getX());
            LOGGER.debug("The gameplayer is on y: {} ", player.getRobot().getPosition().getY());
            LOGGER.debug("The gameplayer moves: {}", moveDistance);
            Position position = player.getRobot().getPosition();


            //implementation for backup
            if (moveDistance==-1) {
                moveDistance=1;
                direction = server.invertDirection(direction);
            }

            LOGGER.debug("The gameplayer moves: {}", direction.toString());

            for (int i = 0; i < moveDistance; i++) {
                //check if a wall is in front of the robot on its current field
                List<List<List<Field>>> map = getBoard().getGameMap();
                for (int j = 0; j < map.get(position.getX()).get(position.getY()).size(); j++) {
                    if (map.get(position.getX()).get(position.getY()).get(j).getType().contains("Wall")) {
                        Field currentField = map.get(position.getX()).get(position.getY()).get(j);
                        Wall wall = (Wall) currentField;
                        if (wall.getOrientations().toString().contains(direction.toString().toLowerCase())) {
                            return;
                        }
                    }
                }

                Position hypotheticalPosition = new Position(position.getX(), position.getY());

                switch (direction.toString().toLowerCase()) {
                    case "top":
                        hypotheticalPosition.setY(position.getY() - 1);
                        break;
                    case "bottom":
                        hypotheticalPosition.setY(position.getY() + 1);
                        break;
                    case "left":
                        hypotheticalPosition.setX(position.getX() - 1);
                        break;
                    case "right":
                        hypotheticalPosition.setX(position.getX() + 1);
                        break;
                }

                if (!server.checkFieldWhileMoving(player, hypotheticalPosition, direction)) {
                    return;
                }
                position = hypotheticalPosition;
                LOGGER.debug("Moving player");

                if (positionOnBoard(position)) {
                    player.getRobot().setPosition(position);
                    LOGGER.info("Player moved to ({}, {}) facing {}", position.getX(), position.getY(), direction);
                    //server.checkCheckpoint(playerHandler);
                } else {
                    server.handleReboot(player);
                }

            }

            if (positionOnBoard(position)) {
                //player.getRobot().setPosition(position);
                LOGGER.info("Player moved to ({}, {}) facing {}", position.getX(), position.getY(), direction);
               server.checkCheckpoint(playerHandler);
            } else {
                server.handleReboot(player);
            }
            server.send2all(new Message("Movement", new MovementBody(playerID, position.getX(), position.getY())));
        }
    }

    /**
     * Checks if a position is valid on the board.
     *
     * @param position The position to check.
     * @return True if the position is valid, false otherwise.
     */
    public Boolean positionOnBoard(Position position) {
        int maxX = board.getGameMap().size();
        int maxY = (maxX > 0) ? board.getGameMap().get(0).size() : 0;

        if (position.getX() < 0 || position.getY() < 0|| position.getX() >= maxX || position.getY() >= maxY) {
            LOGGER.warn("Position ({},{}) is out of bounds (max: {}, {}) ", position.getX(), position.getY(), maxX-1, maxY-1);
            return false;
        } else if (board.getGameMap().get(position.getX()).get(position.getY()).isEmpty()) {
            return false;
        }
        return true;
    }

    /**
     * Applies effects based on the type of field the player lands on.
     * Different field types (Laser, Gear, CheckPoint, etc.) trigger different effects.
     *
     * @param player The player who is moving and landing on a field.
     */
    public void applyFieldEffects(Player player) {
        Field currentField = board.getFieldAt(player.getRobot().getPosition());
        LOGGER.debug("Apply effect of this field:{} ", currentField);
        switch (currentField.getType()) {
            case "Laser":
                server.handleDrawDamage(2, player);
                break;
            case "Pit":
                server.handleReboot(player);
                break;
            case "Gear":
                rotatePlayersOnGear();
                break;
            case "CheckPoint":
                updatePlayerCheckPoints();
                break;
            case "EnergySpace":
                applyEnergySpaceEffects(player);
                break;
            default:
                break;
        }
    }

    public void handlePanel(Player player) {
        Field currentField = board.getFieldAt(player.getRobot().getPosition());
        Position position = player.getRobot().getPosition();
        LOGGER.debug("handling pushpanel for {}", player);
        PushPanel pushPanel = (PushPanel) currentField;
        int currentRegister = server.getCurrentRegister();
        for (int register : pushPanel.getRegisters()) {
            if (register == currentRegister) {
                //todo use moveplayer instead?
                switch (pushPanel.getOrientations().toString().toLowerCase()) {
                    case "top":
                        position.setY(position.getY() - 1);
                        break;
                    case "bottom":
                        position.setY(position.getY() + 1);
                        break;
                    case "left":
                        position.setX(position.getX() - 1);
                        break;
                    case "right":
                        position.setX(position.getX() + 1);
                        break;
                }
                server.send2all(new Message("Movement", new MovementBody(player.getID(), player.getRobot().getPosition().getX(), player.getRobot().getPosition().getY())));

            }
        }
    }

//    public void handleBelt(Player player) {
//        Field currentField = board.getFieldAt(player.getRobot().getPosition());
//        Position position = player.getRobot().getPosition();
//        LOGGER.debug("handling belt movement for {}", player);
//        Belt belt = (Belt) currentField;
//        List<String> orientations = belt.getOrientations();
//        String toDirection = orientations.get(0);
//        int moveDistance = belt.getSpeed();
//        //todo use moveplayer instead?
//        switch (toDirection) {
//            case "top":
//                position.setY(position.getY() - moveDistance);
//                break;
//            case "bottom":
//                position.setY(position.getY() + moveDistance);
//                break;
//            case "left":
//                position.setX(position.getX() - moveDistance);
//                break;
//            case "right":
//                position.setX(position.getX() + moveDistance);
//                break;
//        }
//        server.send2all(new Message("Movement", new MovementBody(player.getID(), player.getRobot().getPosition().getX(),player.getRobot().getPosition().getY())));
//
//    }

    public void handleBelt(Player player){
        Robot robot= player.getRobot();
        Position position= robot.getPosition();
        Direction directionFacing= robot.getDirection();

        Field field= board.getFieldAt(position);
        if (!(field instanceof Belt)){
            return;
        }
        Belt belt= (Belt) field;
        int stepsToTake= belt.getSpeed();

        for (int i=0; i <stepsToTake; i++){

            field = board.getFieldAt(robot.getPosition());
            if (!(field instanceof Belt)){
                break;
            }
            belt= (Belt) field;
            List <String> orientations= belt.getOrientations();
            if(orientations.isEmpty()){
                break;
            }
            String toDirection= orientations.get(0);
            switch (toDirection.toLowerCase()) {
                case "top":
                    position.setY(position.getY() - 1);
                    break;
                case "bottom":
                    position.setY(position.getY() + 1);
                    break;
                case "left":
                    position.setX(position.getX() - 1);
                    break;
                case "right":
                    position.setX(position.getX() + 1);
                    break;
            }
            directionFacing= convertStringToDirection(toDirection);
//            robot.setDirection(directionFacing);
        }
        server.send2all(new Message("Movement", new MovementBody(player.getID(), position.getX(),position.getY())));
    }

private Direction convertStringToDirection(String direction){
        switch (direction){
            case "top":
                return Direction.TOP;
            case "bottom":
                return Direction.BOTTOM;
            case "left":
                return Direction.LEFT;
            case "right":
                return Direction.RIGHT;
            default:
                return Direction.TOP;
        }
}


    /**
     * Updates the checkpoints for all players who have reached new checkpoints.
     */
    public void updatePlayerCheckPoints() {
        for (PlayerHandler playerHandler : connectedPlayers) {
            Player player = playerHandler.getPlayer();
            Position playerPos = player.getRobot().getPosition();

            List<Field> fieldsAtPosition = board.getGameMap().get(playerPos.getX()).get(playerPos.getY());

            for (Field field : fieldsAtPosition) {
                if (field instanceof CounterField && field.getType().equals("CheckPoint")) {
                    CounterField checkpointField = (CounterField) field;
                    int checkpointNumber = checkpointField.getCount(); // Retrieve the checkpoint number

                    LOGGER.debug("Player {} is at ({}, {}) - Detected CheckPoint {}",
                            player.getID(), playerPos.getX(), playerPos.getY(), checkpointNumber);

                    if (checkpointNumber == player.getNextCheckpointNumber()) { // Ensure correct order
                            CheckPoint checkpoint = new CheckPoint(checkpointNumber, playerPos);
                            LOGGER.debug("Player {} is completing CheckPoint {}", player.getID(), checkpointNumber);

                            player.completeCheckpoint(checkpoint); // This should now work
                            server.send2all(new Message<>("CheckPointReached", new CheckPointReachedBody(player.getID(), checkpointNumber)));

                            LOGGER.info("Player {} reached checkpoint {} at position ({}, {})",
                                    player.getID(), checkpointNumber, playerPos.getX(), playerPos.getY());

                        if (getActiveGame().hasPlayerWon(player)) {
                            LOGGER.info("Player {} has collected all checkpoints. Waiting for all players to finish register {} before declaring victory.",
                                    player.getID(), server.getCurrentRegister());
                        }
                    } else {
                        LOGGER.warn("Player {} attempted to complete checkpoint {} but is not eligible yet. Next required: {}",
                                player.getID(), checkpointNumber, player.getNextCheckpointNumber());
                    }
                }
            }
        }
    }






    /**
     * Rotates the player's direction based on the card played.
     *
     * @param currentDirection The current direction of the player.
     * @param card             The card played by the player that affects the direction.
     * @return The new direction after the rotation.
     */
    public Direction rotatePlayerDirection(Direction currentDirection, Card card) {
        if (card.getType() == CardType.TURN) {
            switch (card.getValue()) {
                case "Turn Right":
                    return currentDirection = rotateClockwise(currentDirection);
                case "Turn Left":
                    return currentDirection = rotateCounterClockwise(currentDirection);
                case "U-Turn":
                    return currentDirection = uTurn(currentDirection);
                default:
                    return currentDirection;
            }
        }
        return currentDirection; // Return the same direction if no turn
    }

    /**
     * Rotates the player in the specified direction.
     *
     * @param player The player whose direction needs to be rotated.
     * @param card   The card dictating the direction of the turn.
     */
    public void rotatePlayer(Player player, String card) {
        if (connectedPlayers == null) {
            LOGGER.info("Connected players list is not initialized.");
            return;
        }

        if (player == null) {
            LOGGER.warn("Player with ID {} not found.", player.getID());
            return;
        }

        Direction currentDirection = player.getRobot().getDirection();
        if (currentDirection == null) {
            LOGGER.error("Player's {} robot direction is null. Cannot rotate.", player.getID());
            return;
        }

        switch (card) {
            case "Turn Left":
                currentDirection = rotateCounterClockwise(currentDirection);
                break;
            case "Turn Right":
                currentDirection = rotateClockwise(currentDirection);
                break;
            case "U-Turn":
                currentDirection = uTurn(currentDirection);
                break;
            default:
                LOGGER.error("Invalid turning card: {}", card);
                return;
        }


        player.getRobot().setDirection(currentDirection);
        LOGGER.info("Player {} turned to face {}", player.getID(), currentDirection);
        LOGGER.debug("{} ", player.getRobot().getDirection());
    }

    /**
     * Handles the shooting action for each player, checking if they hit another player.
     */
    public void processPlayerShooting(){
            for(PlayerHandler ph: connectedPlayers){
                Direction shootingDirection= ph.getPlayer().getRobot().getDirection();
                Position currentPosition= ph.getPlayer().getRobot().getPosition();
                Position targetPosition= board.getNextPosition(currentPosition, shootingDirection);

                while (isPositionFree(targetPosition)){
                    Field targetField= board.getFieldAt(targetPosition);
                    if(targetField.getType().equals("Wall"))break;

                    for (PlayerHandler targetPH: connectedPlayers){
                        if(targetPH.getPlayer().getRobot().getPosition().equals(targetPosition)){
                            targetPH.getPlayer().getRobot().takeDamage(1);
                            break;
                        }
                    }
                    targetPosition=board.getNextPosition(targetPosition, shootingDirection);
                }
                LOGGER.info("Player {}  is shooting",ph.getPlayer().getID());
            }
        }


//    public void processWallShooting(){
//       for (int x=0; x<board.getGameMap().size(); x++){
//           for (int y=0; y<board.getGameMap().get(x).size(); y++){
//               Field field= board.getFieldAt(new Position(x,y));
//               if(field.getType().equals("Wall") && field.hasLaser()){
//                   Direction shootingDirection= field.getDirection();
//                   Position targetPosition= board.getNextPosition(new Position(x,y), shootingDirection);
//
//                   while (board.isPositionFree(targetPosition)){
//                       Field targetField=board.getFieldAt(targetPosition);
//                       if(targetField.getType().equals("Wall"))break;
//
//                       for (Player targetPlayer: players){
//                           if(targetPlayer.getRobot().getPosition().equals(targetPosition)){
//                               targetPlayer.getRobot().takeDamage(1);
//                               System.out.println("Player "+ targetPlayer.getID()+ " was hit by a wall laser!");
//                           }
//                       }
//                   }
//               }
//           }
//       }
//    }

    /**
     * Applies effects when a player lands on an "EnergySpace."
     */
    public void applyEnergySpaceEffects(Player player) {
        CounterField energyField = (CounterField) board.getFieldAt(player.getRobot().getPosition());
        int energyFieldCount = energyField.getCount();
        if (energyField.getCount() >= 1) {
            player.gainEnergy(1, ENERGY_SPACE);
            energyField.setCount(energyFieldCount - 1);
            server.send2all(new Message("Energy", new EnergyBody(player.getID(), player.getEnergy(), EnergySource.ENERGY_SPACE)));
        } else if (server.getCurrentRegister() == 4) {
            player.gainEnergy(1, ENERGY_SPACE);
            energyField.setCount(energyFieldCount - 1);
            server.send2all(new Message("Energy", new EnergyBody(player.getID(), player.getEnergy(), EnergySource.ENERGY_SPACE)));
        }


//        for (PlayerHandler playerHandler : connectedPlayers){
//           Player player= playerHandler.getPlayer();
//           String[] playerRegisters = playerHandler.getRegisters();
//
//           for(int i= 0; i < playerRegisters.length; i++){
//               if (playerRegisters[i] != null && i == 4){
//                   Position currentPosition = player.getRobot().getPosition();
//                   Field currentField = board.getFieldAt(currentPosition);
//
//
//                   if (currentField.getType().equals("EnergySpace")){
//                       playerHandler.handleEnergyEffect(ENERGY_SPACE);
//                       LOGGER.info("Player {}  gained energy. Total:{} ",player.getID(),player.getEnergy());
//                      playerHandler.sendEnergyUpdateMessage(player);
//                     }
//                 }
//
//
//           }
//       }

    }

    /**
     * Handles the effects of the Power-Up card, which grants the player extra energy.
     *
     * @param player The player using the Power-Up card.
     */
    public void handlePowerUpCard(Player player) {
        player.gainEnergy(1, EnergySource.POWER_UP_CARD);
        LOGGER.info("Player {}  used a Power-Up card and gained energy. Total energy:{} ", player.getID(), player.getEnergy());
    }

    /**
     * Rotates all players based on the gear they land on.
     * If the player lands on a gear, their direction will be rotated either clockwise or counterclockwise
     * based on the gear's orientation.
     */
    public void rotatePlayersOnGear() {
        for (PlayerHandler ph: connectedPlayers){
            Position currentPosition = ph.getPlayer().getRobot().getPosition();
            Field currentField = board.getFieldAt(currentPosition);

            if (currentField.getType().equals("Gear")) {
                OrientatedField gear = (OrientatedField) currentField;
                String rotation= String.valueOf(gear.getOrientations());
                Direction currentDirection= ph.getPlayer().getRobot().getDirection();

                if("clockwise".equals(rotation)){
                    ph.getPlayer().setDirection(rotateClockwise(currentDirection));
                }
                else if("counterclockwise".equals(rotation)){
                    ph.getPlayer().setDirection(rotateCounterClockwise(currentDirection));
                }
               LOGGER.info("rotated player {}", ph.getPlayer().getID());
            }
        }
    }

    /**
     * Rotates the given direction clockwise.
     *
     * @param direction The current direction of the player.
     * @return The new direction after the clockwise rotation.
     */
    public Direction rotateClockwise(Direction direction) {
        if (direction == null) {
            LOGGER.error("Cannot rotate null direction.");
            return null;
        }
        switch (direction) {
            case TOP:
                return Direction.RIGHT;

            case RIGHT:
                return Direction.BOTTOM;

            case BOTTOM:
                return Direction.LEFT;

            case LEFT:
                return Direction.TOP;

            default:
                return direction;

        }
    }

    /**
     * Rotates the given direction counterclockwise.
     *
     * @param direction The current direction of the player.
     * @return The new direction after the counterclockwise rotation.
     */
    public Direction rotateCounterClockwise(Direction direction) {
        if (direction == null) {
            LOGGER.error("Cannot rotate null direction.");
            return null;
        }
        switch (direction) {
            case TOP:
                return Direction.LEFT;

            case RIGHT:
                return Direction.TOP;

            case BOTTOM:
                return Direction.RIGHT;


            case LEFT:
                return Direction.BOTTOM;


            default:
                return direction;

        }
    }

    /**
     * Executes a U-Turn on the given direction, rotating it 180 degrees.
     *
     * @param direction The current direction of the player.
     * @return The new direction after the U-turn.
     */
    public Direction uTurn(Direction direction) {
        switch (direction) {
            case TOP:
                return Direction.BOTTOM;

            case RIGHT:
                return Direction.LEFT;

            case BOTTOM:
                return Direction.TOP;


            case LEFT:
                return Direction.RIGHT;


            default:
                return direction;

        }
    }

    public void robotShootLaser(){
        LOGGER.info("All robots are firing their lasers...");
        for (PlayerHandler playerHandler : connectedPlayers){
            Robot shooterRobot= playerHandler.getPlayer().getRobot();
            Direction shootDirection= shooterRobot.getDirection();
            Position currentPosition= new Position(shooterRobot.getPosition().getX(), shooterRobot.getPosition().getY());

            LOGGER.debug("Robot {} at ( {}, {} ) shooting {}... ", playerHandler.getPlayer().getID(), currentPosition.getX(), currentPosition.getY(),shootDirection);

            while (true){
                Position nextPosition= board.getNextPosition(currentPosition,shootDirection);
                currentPosition= board.getNextPosition(currentPosition, shootDirection);

                if (!positionOnBoard(currentPosition)){
                    LOGGER.debug("Laser from Robot {} goes off the board.", playerHandler.getPlayer().getID());
                    break;
                }
                currentPosition = nextPosition;
                List <Field> fieldsHere= board.getGameMap().get(currentPosition.getX()).get(currentPosition.getY());

                if (fieldsHere.isEmpty()) {
                    LOGGER.warn("No fields found at position ({}, {}). Skipping laser check.", currentPosition.getX(), currentPosition.getY());
                    break;
                }

                boolean blocked= false;

                for (Field f: fieldsHere){
                    String fieldType= f.getType();
                    if ("Wall".equalsIgnoreCase(fieldType) || "Antenna".equalsIgnoreCase(fieldType)){
                        LOGGER.debug("Laser from Robot {} blocked by {} at {}",playerHandler.getPlayer().getID(), fieldType, currentPosition );
                        blocked= true;
                        break;
                    }
                }
                if (blocked){
                    break;
                }
                Player hitPlayer= findPlayerAtPosition(currentPosition);
                if (hitPlayer!=null){
                    LOGGER.info("Robot {} is hit by Robot {}'s laser!", hitPlayer.getID(), playerHandler.getPlayer().getID());
                    server.handleDrawDamage(1, hitPlayer);
                    AnimationBody ab=new AnimationBody("Laser");
                    ab.setPosition(currentPosition);
                    send2all(new Message("Animation",ab));
                    break;
                }
            }
            AnimationBody ab=new AnimationBody("Laser");
            ab.setPosition(currentPosition);
            send2all(new Message("Animation",ab));
        }
    }

    private Player findPlayerAtPosition(Position pos){
        for (PlayerHandler playerHandler : connectedPlayers){
            Player player = playerHandler.getPlayer();
            if (player.getRobot().getPosition().equals(pos)){
                return player;

            }

        }
        LOGGER.debug("No Robot found");
        return null;
    }

}
