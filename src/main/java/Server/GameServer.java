package Server;

import Game.*;
import Network.GameStartedBody;
import com.google.gson.Gson;
import Network.*;
import com.google.gson.reflect.TypeToken;
import Game.Player;

import java.io.IOException;
import java.io.PrintWriter;
import java.lang.reflect.Type;
import java.net.*;
import java.util.*;
import java.util.concurrent.BlockingQueue;
import java.util.concurrent.LinkedBlockingQueue;

import javafx.beans.property.IntegerProperty;
import javafx.beans.property.SimpleIntegerProperty;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import java.util.concurrent.CopyOnWriteArrayList;
/**
 * The GameServer class is responsible for managing the game logic and player connections.
 * It handles player communication, game phases, and interactions.
 */


public class GameServer {
    private static final Logger LOGGER = LogManager.getLogger(GameServer.class);
    private static Game activeGame;
    private final String PROTOCOL = "Version 1.0";
    public static ArrayList<PlayerHandler> connectedPlayers;
    //private static List<PlayerHandler> connectedPlayers = new CopyOnWriteArrayList<>();
    private ServerSocket serverSocket;
    private BlockingQueue<Message<MessageBody>> incoming;
    private int currentPlayerIndex = 0;
    private int currentPhase;
    private static List<DamagePile> damagePiles = new ArrayList<>();
    private List<Position> takenStartingPoints = new ArrayList<>();
    private boolean isMapInitialized = false;
    private Gson gson;
    private String selectedMap;
    private Thread timer;
    private static int currentRegister = 0;
    private int roundPlayerIndex = 0;
    private static List<String> alreadyDrawnCards = new ArrayList<>();
    private int requiredPlayers = 0;
    private boolean isPlayerCountSet = false;
    private IntegerProperty winner;
    private boolean isGameActive = true;
    private boolean startAfterMapSelction = false;


    /**
     * Constructor for GameServer. Initializes necessary components such as players, damage piles, and the active game.
     */
    public GameServer() {
        connectedPlayers = new ArrayList<PlayerHandler>();
        gson = GsonConfigurator.getConfiguredGson();
        incoming = new LinkedBlockingQueue<>();
        activeGame = new Game((ArrayList<PlayerHandler>) connectedPlayers, this);
        winner = new SimpleIntegerProperty(-1);
        initializeDamagePile();
        LOGGER.info("GameServer initialized.");
    }

    /**
     * Main entry point for the server. Prompts for the number of players and starts the game server.
     *
     * @param args Command-line arguments (not used).
     * @throws InterruptedException if the server process is interrupted.
     */
    public static void main(String args[]) throws InterruptedException {
        GameServer Server = new GameServer();

        Scanner scanner = new Scanner(System.in);
        int playerCount = 0;

        while (playerCount < 2 || playerCount > 6) {
            System.out.println("Enter the number of players (2 to 6):");
            try {
                playerCount = scanner.nextInt();
                if (playerCount < 2 || playerCount > 6) {
                    System.out.println("Invalid number of players. Please enter a number between 2 and 6.");
                }
            } catch (InputMismatchException e) {
                System.out.println("Invalid input. Please enter a number.");
                scanner.next(); // Clear the invalid input
            }
        }
        Server.handlePlayerCount(playerCount);
        LOGGER.info("The game will start with {} players.", playerCount);

        try {
            Server.start();
            Server.process();
        } catch (Exception e) {
            LOGGER.error("An error occurred in the main method: ", e);
        }
    }


    /**
     * Handles setting the required player count for the game.
     *
     * @param count The number of players.
     */
    public void handlePlayerCount(int count) {
        if (count < 2 || count > 6) {
            LOGGER.warn("Invalid player count {} selected. Please  select a number between 2 and 6", count);
            return;
        }
        requiredPlayers = count;
        isPlayerCountSet = true;
        LOGGER.info("Player count set to {}. Waiting for players to connect.", requiredPlayers);
    }

    /**
     * Starts the game server and continuously awaits client connections.
     */
    private synchronized void start() {
        Thread clientThread = new Thread(() -> {
            while (true) {
                try {
                    awaitingClients();
                } catch (Exception e) {
                    LOGGER.error("Error while awaiting clients: ", e);
                }
            }
        }, "ClientAcceptorThread");
        clientThread.start();
        LOGGER.info("Client thread started.");
    }

    /**
     * Accepts incoming client connections and creates PlayerHandler instances for them.
     *
     * @throws IOException if an I/O error occurs when waiting for a connection.
     */
    private void awaitingClients() throws IOException {
        serverSocket = new ServerSocket(8080);
        while (true) {
            Socket clientSocket = serverSocket.accept();  // Always accept connection first
            if (connectedPlayers.size() < requiredPlayers) {

                // If there's space, accept the connection and create a PlayerHandler
                PlayerHandler playerHandler = new PlayerHandler(clientSocket, this);
                connectedPlayers.add(playerHandler);
                new Thread(playerHandler).start();

                LOGGER.info("New player connected. Total players: {}", connectedPlayers.size());
            } else {
                // If server is full, reject the connection immediately
                PrintWriter writer = new PrintWriter(clientSocket.getOutputStream(), true);

                // Send a JSON-formatted error message
                Gson gson = new Gson();
                String jsonError = gson.toJson(new Message<>("Error", new ErrorBody("Server is full. Unable to join the game.")));
                writer.println(jsonError);

                clientSocket.close();  // Close rejected player's connection immediately
                LOGGER.warn("Rejected a connection as the player limit has been reached.");
            }
        }
    }


    /**
     * Processes incoming messages from clients. Handles various game-related message types.
     *
     * @throws InterruptedException if the message processing thread is interrupted.
     */
    private void process() throws InterruptedException {
        LOGGER.info("Message processing started.");
        while (true) {
            Message tempMess = incoming.take();
            LOGGER.debug("Received message: {}", tempMess);

            switch (tempMess.getMessageType()) {
                case "SelectionFinished":
                    LOGGER.info("Selection Finished message received.");
                    break;
                case "PlayerAdded":
                    PlayerAddedBody playerAddedBody = (PlayerAddedBody) tempMess.getMessageBody();
                    LOGGER.info("Player added: {}", tempMess.getMessageBody());

                    // Find the appropriate PlayerHandler in connectedPlayers and set up the Player instance
                    for (PlayerHandler handler : connectedPlayers) {
                        if (handler.getClientID() == playerAddedBody.getClientID()) {
                            handler.player = new Player(playerAddedBody.getClientID(), new Robot(playerAddedBody.getFigure()));
                            LOGGER.debug("Player added to connectedPlayers with ID: {}", playerAddedBody.getClientID());
                            break;
                        }
                    }
                    //send2all(tempMess);

                    LOGGER.debug("Checking other players for ClientID: {}", playerAddedBody.getClientID());
                    for (PlayerHandler currentHandler : connectedPlayers) {
                        LOGGER.debug("handler id {}", currentHandler.getID());
                        for (PlayerHandler handler : connectedPlayers) {
                            if (!(getHandlerFromId(playerAddedBody.getClientID()) == null) && !(handler.getUsername() == null)) {
                                currentHandler.send2Client(new Message<MessageBody>("PlayerAdded",
                                        new PlayerAddedBody(handler.getClientID(), handler.getUsername(), handler.getFigure())));
                                if (!(selectedMap == null)) {
                                    getHandlerFromId(playerAddedBody.getClientID()).send2Client(new Message("MapSelected", new MapSelectedBody(selectedMap)));
                                }
                                LOGGER.debug("Client ID: {}, Username: {}, Figure: {} has been assigned to the new client", handler.getClientID(), handler.getUsername(), handler.getFigure());
                            }
                        }
                    }
                    break;

                case "MapSelected":
                    MapSelectedBody mapSelectedBody = (MapSelectedBody) tempMess.getMessageBody();
                    selectedMap = mapSelectedBody.getMap();
                    send2all(tempMess);
                    LOGGER.info("Map selected: {}", tempMess.getMessageBody());
                    LOGGER.debug("should start game: {}", startAfterMapSelction);
                    if (startAfterMapSelction) {
                        LOGGER.info("All players already ready, starting game now");
                        LinkedList<List<List<Field>>> map = activeGame.startGame(selectedMap);

                        if (map != null && !map.isEmpty()) {
                            isMapInitialized = true;

                            // Notify all players that the game has started
                            GameStartedBody body = new GameStartedBody(5, map);

                            Type messageType = new TypeToken<Message<GameStartedBody>>() {
                            }.getType();
                            String json = gson.toJson(new Message<>("GameStarted", body), messageType);
                            LOGGER.debug("Serialized gameMap: {}", json);
                            sendMap2all(json);

                            // Transition to active phase since map is initialized
                            LOGGER.info("Map initialized. Transitioning to the active phase...");
                            transitionToActivePhase();
                        }
                    }
                    break;
                case "Movement":
                    send2all(tempMess);
                    break;
                case "PlayerTurning":
                    send2all(tempMess);
                    break;
                case "Animation":
                    send2all(tempMess);
                    break;
                case "Reboot":
                    send2all(tempMess);
                    break;
                case "RebootDirection":
                    send2all(tempMess);
                    break;
                case "Energy":
                    send2all(tempMess);
                    break;
                case "CheckPointReached":
                    send2all(tempMess);
                    break;
                case "GameFinished":
                    send2all(tempMess);
                    break;
                default:
                    LOGGER.warn("Unhandled message type: {}", tempMess.getMessageType());
                    break;


            }
        }
    }

    /**
     * Handles the process of setting a starting point for a player's robot on the game board.
     * Validates the selected starting point coordinates and marks it as taken if valid.
     *
     * @param message       The message containing the player's selected starting point coordinates.
     * @param playerHandler The PlayerHandler object representing the player making the selection.
     */
    private void handleSetStartingPoint(Message message, PlayerHandler playerHandler) {
        SetStartingPointBody body = (SetStartingPointBody) message.getMessageBody();
        int x = body.getX();
        int y = body.getY();

        // Validate the starting point
        if (!isValidStartingPoint(x, y)) {
            playerHandler.send2Client(new Message("Error", new ErrorBody("Starting point is invalid or already taken.")));
            return;
        }

        // Mark the starting point as taken
        markStartingPointAsTaken(x, y, playerHandler);
    }

    /**
     * Marks a starting point as taken for a player, calls checkAllStartingPointsSet() and nextPlayer()
     *
     * @param x             The x-coordinate of the starting point.
     * @param y             The y-coordinate of the starting point.
     * @param playerHandler The player who selected the starting point.
     */
    public void markStartingPointAsTaken(int x, int y, PlayerHandler playerHandler) {
        Position position = new Position(x, y);
        if (takenStartingPoints.contains(position)) {
            LOGGER.warn("Attempt to mark already taken starting point: ({}, {})", x, y);
            playerHandler.send2Client(new Message("Error", new ErrorBody("Starting point is invalid or already taken.")));
            return;
        }

        takenStartingPoints.add(position);
        LOGGER.info("Marked starting point as taken at ({}, {})", x, y);
        playerHandler.setStartingPoint(true);
        playerHandler.setStartingpoint(new Position(x, y));
        LOGGER.debug("Debug: Map " + selectedMap);
        if (selectedMap.equals("Death Trap")) {
            playerHandler.getPlayer().getRobot().setDirection(Direction.LEFT);
            send2all(new Message("StartingPointTaken", new StartingPointTakenBody(x, y, "left", playerHandler.getClientID())));
        } else {
            playerHandler.getPlayer().getRobot().setDirection(Direction.RIGHT);
            send2all(new Message("StartingPointTaken", new StartingPointTakenBody(x, y, "right", playerHandler.getClientID())));
        }

        playerHandler.getPlayer().getRobot().setPosition(new Position(x, y));
        checkAllStartingPointsSet();
        nextPlayer();
    }

    /**
     * Validates if the given coordinates can be used as a starting point for a player's robot.
     * Ensures the coordinates are within the valid bounds of the game board and not already occupied.
     *
     * @param x The x-coordinate of the starting point.
     * @param y The y-coordinate of the starting point.
     * @return {@code true} if the starting point is valid and available, {@code false} otherwise.
     */
    private boolean isValidStartingPoint(int x, int y) {
        if (x < 0 || y < 0 || x >= 10 || y >= 10) {
            LOGGER.warn("Starting point out of bounds: ({}, {})", x, y);
            return false;
        }
        if (takenStartingPoints.stream().anyMatch(position -> position.equals(new Position(x, y)))) {
            LOGGER.warn("Starting point already taken: ({}, {})", x, y);
            return false;
        }

        return true;
    }

    /**
     * Checks if all players have selected their starting points on the game board.
     * If all starting points are set, transitions the game to the programming phase.
     */
    public void checkAllStartingPointsSet() {
        LOGGER.debug("Checking if all starting points are set for players.");
        if (allSet()) {
            LOGGER.info("All players have selected their starting points. Proceeding to the next phase.");

            // Sort connectedPlayers to match priority order
            List<PlayerHandler> orderedPlayers = getActiveGame().getPriorityTurnOrder();
            connectedPlayers.clear();
            connectedPlayers.addAll(orderedPlayers);

            // Reset currentPlayerIndex to the first player in priority order
            currentPlayerIndex = 0;

            // Start programming phase
            startProgrammingPhase();
        }
    }

    /**
     * Checks if all players have set their starting points on the game board.
     *
     * @return {@code true} if all players have selected their starting points, {@code false} otherwise.
     */
    public boolean allSet() {
        for (PlayerHandler ph : connectedPlayers) {
            LOGGER.debug("Help: Player {} starting point set: {}", ph.getClientID(), ph.getStartingPointSet());
            if (!ph.getStartingPointSet()) {
                LOGGER.debug("Player {} has no starting point set.", ph.getClientID());
                return false;
            }
        }
        return true;
    }

    /**
     * Sends a message to all connected players.
     *
     * @param message The message to be sent.
     */
    public static void send2all(Message message) {
        List<PlayerHandler> playersCopy = new ArrayList<>(connectedPlayers);
        for (PlayerHandler playerHandler : playersCopy) {
            playerHandler.send2Client(message);
        }
    }

    /**
     * Sends the selected game map to all connected players.
     *
     * @param message The serialized representation of the game map to be sent to players.
     */
    public void sendMap2all(String message) {
        for (PlayerHandler playerHandler : connectedPlayers) {
            playerHandler.sendMap2Client(message);
        }
    }

    /**
     * Sends a private message to a specific player based on their client ID.
     *
     * @param message     The message to be sent to the specified player.
     * @param recipientId The client ID of the player who will receive the message.
     */
    public void privateChat(Message message, int recipientId) {
        for (PlayerHandler playerHandler : connectedPlayers) {
            if (playerHandler != null && playerHandler.getID() == recipientId) {
                playerHandler.send2Client(message);
            }
        }
    }

    /**
     * Determines the next player based on the current game phase and priority order.
     * Updates the active player and logs the transition.
     */
    public void nextPlayer() {
        if (!isGameActive) {
            LOGGER.warn("The game is finished. No further actions should be performed.");
            return;
        }

        if (connectedPlayers.isEmpty()) {
            LOGGER.warn("No players connected. Cannot determine the next player.");
            return;
        }

        if (currentPhase == 0) {
            currentPlayerIndex = (currentPlayerIndex + 1) % connectedPlayers.size();
            LOGGER.debug("Using seat order for currentPhase == 0. New currentPlayerIndex: {}", currentPlayerIndex);
        } else {
            // Ensure connectedPlayers follows the correct priority order
            List<PlayerHandler> priorityList = getActiveGame().getPriorityTurnOrder();
            connectedPlayers.clear();
            connectedPlayers.addAll(priorityList);

            // Ensure turn order starts at the first player in priority list
            currentPlayerIndex = 0;

            LOGGER.debug("Using antenna-based priority for currentPhase {}. Next playerIndex: {} (clientID={})",
                    currentPhase, currentPlayerIndex, connectedPlayers.get(currentPlayerIndex).getClientID());
        }

        LOGGER.debug("Updated connectedPlayers order:");
        for (int i = 0; i < connectedPlayers.size(); i++) {
            LOGGER.debug("#{} -> Player {} at {}", i + 1, connectedPlayers.get(i).getClientID(),
                    connectedPlayers.get(i).getPlayer().getRobot().getPosition());
        }

//        if (currentRegister > 0 && currentRegister <= 4) {
//            LOGGER.info("Recalculating priority after register {}...", currentRegister);
//            List<PlayerHandler> updatedPriorityList = getActiveGame().getPriorityTurnOrder();
//            connectedPlayers.clear();
//            connectedPlayers.addAll(updatedPriorityList);
//            LOGGER.info("Priority updated: New order: {}", connectedPlayers);
//        }


        sendCurrentPlayer();
        LOGGER.info("Next player is now Client ID: {}", connectedPlayers.get(currentPlayerIndex).getClientID());
    }


    /**
     * Sends a message to all connected players, indicating the current active player's turn.
     * Logs a warning if there are no connected players.
     */
    public void sendCurrentPlayer() {
        if (connectedPlayers.isEmpty()) {
            LOGGER.warn("No players connected.");
            return;
        }
        send2all(new Message("CurrentPlayer", new CurrentPlayerBody(connectedPlayers.get(currentPlayerIndex).getClientID())));
        LOGGER.info("Active player set to Client ID: {}", connectedPlayers.get(currentPlayerIndex).getClientID());
    }

    /**
     * Sets the active phase of the game and notifies all connected players about the change.
     * Validates the phase value to ensure it falls within the valid range (0 to 3).
     *
     * @param phase The phase to be set as the active phase. Must be between 0 and 3 inclusive.
     */
    public void setActivePhase(int phase) {
        if (phase < 0 || phase > 3) {
            LOGGER.warn("Invalid phase: {}. Phase must be between 0 and 3.", phase);
            return;
        }
        this.currentPhase = phase;
        Message activePhaseMessage = new Message("ActivePhase", new ActivePhaseBody(phase));
        send2all(activePhaseMessage);
        LOGGER.info("Setting active phase to {}", phase);
    }

    /**
     * Transitions the game to the active phase, ensuring the map is initialized beforehand.
     * Notifies the current player to select a starting point.
     */
    public void transitionToActivePhase() {
        if (!isMapInitialized) {
            LOGGER.warn("Cannot transition: Map is not initialized.");
            return;
        }

        setActivePhase(0);
        sendCurrentPlayer();
        LOGGER.info("Transitioned to the active phase.");
        PlayerHandler currentPlayer = connectedPlayers.get(currentPlayerIndex);
        LOGGER.info("Requested Player {} to choose a starting point.", currentPlayer.getClientID());
    }

    /**
     * Retrieves the current active phase of the game.
     *
     * @return The current phase of the game as an integer.
     */
    public int getCurrentPhase() {
        return currentPhase;
    }

    /**
     * Deals programming cards to a specified player and notifies them.
     *
     * @param targetPlayer The {@code PlayerHandler} object representing the player to whom the cards will be dealt.
     */
    public void sendProgrammingCards(PlayerHandler targetPlayer) {
        // Draw 9 cards for the player
        List<String> cards = targetPlayer.drawCards(9);

        // Send the cards to the player
        targetPlayer.send2Client(new Message("YourCards", new YourCardsBody(cards)));
        LOGGER.info("Dealt programming cards to Client {}: {}", targetPlayer.getClientID(), cards);
    }

    /**
     * Initiates the programming phase of the game by dealing cards to all players
     * and notifying them about the current phase.
     * <p>
     * Each player receives 9 programming cards, and all other players are informed
     * about the number of cards dealt to each player.
     */
    private void startProgrammingPhase() {
        LOGGER.info("Programming phase started. Dealing cards to players.");
        send2all(new Message(("ActivePhase"), new ActivePhaseBody(2)));

        // Deal programming cards to each player
        for (PlayerHandler player : connectedPlayers) {
            player.resetRegisters();
            sendProgrammingCards(player);

            // Notify other players about the number of cards dealt
            for (PlayerHandler otherPlayer : connectedPlayers) {
                if (otherPlayer != player) {
                    otherPlayer.send2Client(new Message("NotYourCards", new NotYourCardsBody(player.getClientID(), 9) // Always 9 cards
                    ));
                }
                if (currentPhase != 0) {
                    nextPlayer();
                }
            }

        }

        LOGGER.info("Programming phase completed. Cards dealt to all players.");
    }

    /**
     * Handles the selection or removal of a card by a player during the programming phase.
     * Updates the player's register and notifies all connected players about the action.
     *
     * @param message       The message containing details about the selected or removed card.
     * @param playerHandler The {@code PlayerHandler} instance representing the player making the selection.
     */
    public void handleSelectedCard(Message message, PlayerHandler playerHandler) {
        SelectedCardBody body = (SelectedCardBody) message.getMessageBody();
        int registerIndex = body.getRegister() - 1;
        String card = body.getCard();

        if (card == null) {
            LOGGER.info("Player {} removed a card from Register {}", playerHandler.getClientID(), registerIndex);
            playerHandler.updateRegister(registerIndex, card);
            send2all(new Message<>("CardSelected", new CardSelectedBody(playerHandler.getClientID(), registerIndex, false)));

        } else {
            LOGGER.info("Player {} selected card '{}' for Register {}", playerHandler.getClientID(), card, registerIndex);
            playerHandler.updateRegister(registerIndex, card);
            send2all(new Message<>("CardSelected", new CardSelectedBody(playerHandler.getClientID(), registerIndex, true)));
        }
    }

//    /**
//     * Handles a card selection event during the game.
//     * This method processes the details of the selected card and its associated register
//     * but currently does not implement additional logic.
//     *
//     * @param message       The message containing details about the card selection.
//     *                      The message body is expected to be an instance of {@code CardSelectedBody}.
//     * @param playerHandler The {@code PlayerHandler} instance representing the player who made the selection.
//     */
//    private void handleCardSelected(Message message, PlayerHandler playerHandler) {
//        CardSelectedBody body = (CardSelectedBody) message.getMessageBody();
//        int registerIndex = body.getRegister();
//
//
//        //System.out.println("Received CardSelected: ClientID=" + playerHandler.getClientID() + ", register=" + registerIndex + ", filled=" + filled);
//
//    }

    /**
     * Finds and returns the {@code PlayerHandler} instance associated with the specified client ID.
     *
     * @param clientID The unique ID of the client to search for.
     * @return The {@code PlayerHandler} object corresponding to the given client ID,
     * or {@code null} if no player with the specified ID is found.
     */
    public static PlayerHandler findPlayerByClientID(int clientID) {
        for (PlayerHandler player : connectedPlayers) {
            if (player.getClientID() == clientID) {
                return player;
            }
        }
        return null;
    }

    private boolean timerStarted = false;

    /**
     * Notifies that a player has completed their register selection and checks if all players have completed.
     * If all players have completed their selection, the activation phase starts.
     * Otherwise, a timer is initiated for the remaining players to complete their selection.
     *
     * @param playerHandler The {@code PlayerHandler} instance representing the player who completed their selection.
     */
    public void notifySelectionFinished(PlayerHandler playerHandler) {
        LOGGER.info("Player {} has completed their registers.", playerHandler.getClientID());
        Message selectionFinishedMessage = new Message("SelectionFinished", new SelectionFinishedBody(playerHandler.getClientID()));
        send2all(selectionFinishedMessage);

        if (connectedPlayers.stream().allMatch(PlayerHandler::areAllRegistersFilled)) {
            LOGGER.info("All players have completed their selection. Starting activation phase...");
            timer.interrupt();
            startActivationPhase(); // Transition to activation phase
        } else if (!timerStarted) {
            timerStarted = true;
            LOGGER.info("Timer started for incomplete registers.");
            startTimer(); // Start the timer if not already started
        }
    }

    /**
     * Starts a 30-second timer for players who have not completed their register selection.
     * Notifies all players about the timer start and handles any unfinished programming
     * when the timer ends.
     */
    private void startTimer() {
        LOGGER.info("Starting 30-second timer for remaining players.");

        // Notify all players about the timer
        Message timerStartedMessage = new Message("TimerStarted", new TimerStartedBody());
        send2all(timerStartedMessage);

        // Start the 30-second timer
        timer = new Thread(() -> {
            try {
                Thread.sleep(30000); // Wait for 30 seconds
                LOGGER.info("Timer ended. Proceeding to next phase.");
                List<Integer> incompletePlayers = getIncompletePlayers();

                // Notify players about the timer end
                Message timerEndedMessage = new Message("TimerEnded", new TimerEndedBody(incompletePlayers));
                send2all(timerEndedMessage);

                // Handle unfinished players
                for (PlayerHandler player : connectedPlayers) {
                    if (!player.areAllRegistersFilled()) {
                        handleUnfinishedProgramming(player);
                    }
                }
                LOGGER.debug("setting timer to false");
                timerStarted = false;
                startActivationPhase();
            } catch (InterruptedException e) {
                LOGGER.error("Timer interrupted");
                timerStarted = false;
                send2all(new Message("TimerEnded", new TimerEndedBody(new ArrayList<>())));
            }
        }, "programmingPhaseTimer");
        timer.start();
    }

    /**
     * Retrieves a list of client IDs for players who have not completed their register selection.
     *
     * @return A list of integers representing the client IDs of players with incomplete registers.
     */
    private List<Integer> getIncompletePlayers() {
        List<Integer> incompletePlayers = new ArrayList<>();

        for (PlayerHandler player : connectedPlayers) {
            if (!player.areAllRegistersFilled()) {
                incompletePlayers.add(player.getClientID());
            }
        }
        return incompletePlayers;
    }

    /**
     * Handles the scenario where a player has not completed their register selection within the allotted time.
     * Discards the player's remaining cards and randomly places programming cards in their registers.
     * Notifies the player about the cards that were automatically placed.
     *
     * @param player The {@code PlayerHandler} instance representing the player with unfinished programming.
     */
//    private void handleUnfinishedProgramming(PlayerHandler player) {
//        List<String> placedCards = player.discardHandAndRandomlyPlace();
//
//        Message cardsYouGotNowMessage = new Message("CardsYouGotNow", new CardsYouGotNowBody(placedCards));
//        player.send2Client(cardsYouGotNowMessage);
//
//        LOGGER.info("[Unfinished Programming] Sent CardsYouGotNow to Player {}: {}", player.getClientID(), placedCards);
//    }
    private void handleUnfinishedProgramming(PlayerHandler player) {
        if (!player.areAllRegistersFilled()) {
            // Assume the player already has the cards drawn in their hand
            List<String> handCards = player.getHandCards(); // Make sure you have a getter for handcards
            int fillCount = 0;
            boolean placedFirstValidCard= false;

            // Automatically fill empty registers with the first five available cards
            for (int i = 0; i < player.getRegisters().length; i++) {
                if (player.getRegisters()[i] == null && fillCount < 5) {
                    while (!handCards.isEmpty()) {
                        String cardToPlace = handCards.remove(0);  // Remove card from hand
                        if (!placedFirstValidCard && cardToPlace.equals("Again")) {
                            LOGGER.info("Skipped 'Again' as an early card for Player {}", player.getClientID());
                            continue; // Skip this "Again" card and try the next one
                        }
                        if (!placedFirstValidCard) {
                            placedFirstValidCard = true;
                        }
                        player.updateRegister(i, cardToPlace);  // Update the register with the card
                        fillCount++;
                        break;
                    }
                }
                if (fillCount == 5) break;  // Stop after filling five registers
            }

            // Any remaining cards in hand are discarded
            player.discardHandcards();

            // Log the action
            LOGGER.info("[Timer Expired] Automatically filled registers for Player {}: {}", player.getClientID(), Arrays.toString(player.getRegisters()));

            // Inform the player of the cards placed
            player.send2Client(new Message("CardsYouGotNow", new CardsYouGotNowBody(Arrays.asList(player.getRegisters()))));
        }
    }


    /**
     * Sends the current cards for the specified register to all players.
     * This broadcasts the active cards for each player in the given register index.
     *
     * @param currentRegister The index of the current register whose cards are to be sent.
     */
    private void sendCurrentCards(int currentRegister) {
        List<CurrentCardsBody.ActiveCard> activeCards = new ArrayList<>();

        for (PlayerHandler player : connectedPlayers) {
            String card = player.getRegisters()[currentRegister];
            if (card != null) {
                activeCards.add(new CurrentCardsBody.ActiveCard(player.getClientID(), card));
            }
        }


        Message currentCardsMessage = new Message("CurrentCards", new CurrentCardsBody(activeCards));
        send2all(currentCardsMessage);
        LOGGER.info("Broadcasted CurrentCards for register {}: {}", currentRegister, activeCards);

        //sendAction(currentRegister);
    }

    /**
     * Executes the action associated with the card in the specified register for a given player.
     * Processes the card's effect and broadcasts relevant updates to all connected players.
     *
     * @param currentRegister The index of the register containing the card to be executed.
     * @param player          The {@code PlayerHandler} representing the player executing the action.
     */
    public void sendAction(int currentRegister, PlayerHandler player) {

        String card = player.getRegisters()[currentRegister];
        if (card != null) {
            if (card.equals("Again")) {
                if (currentRegister - 1 < 0) {
                    send2all(new Message("Error", new ErrorBody("Again as first card")));
                } else {
                    card = player.getRegisters()[currentRegister - 1];
                    if (card.equals("Again")) {
                        card = player.getRegisters()[currentRegister - 2];
                    }
                }
            }
            processCard(currentRegister, card, player.getPlayer());
            if (card.contains("Move") || card.contains("Backup")) {
                send2all(new Message<>("Movement", new MovementBody(player.getClientID(), player.getPlayer().getRobot().getPosition().getX(), player.getPlayer().getRobot().getPosition().getY())));
            } else if (card.contains("Turn")) {
                if (card.equals("Turn Left")) {
                    send2all(new Message("PlayerTurning", new PlayerTurningBody(player.getClientID(), "counterclockwise")));
                } else if (card.equals("Turn Right")) {
                    send2all(new Message("PlayerTurning", new PlayerTurningBody(player.getClientID(), "clockwise")));
                } else if (card.equals("U-Turn")) {
                    send2all(new Message("PlayerTurning", new PlayerTurningBody(player.getClientID(), "clockwise")));
                    send2all(new Message("PlayerTurning", new PlayerTurningBody(player.getClientID(), "clockwise")));
                }
            } else if (card.contains("Power Up")) {
                send2all(new Message("Energy", new EnergyBody(player.getClientID(), player.getPlayer().getEnergy(), EnergySource.POWER_UP_CARD)));
            }
        }
    }

    /**
     * Starts the activation phase of the game.
     * Sends a message to all players indicating the beginning of the activation phase,
     * processes the current register, and sets the next player as active.
     */
    public void startActivationPhase() {
        send2all(new Message<>("ActivePhase", new ActivePhaseBody(3)));
        LOGGER.info("[Activation Phase] Processing register {}", currentRegister);

        // Reset turn order to follow antenna priority
        List<PlayerHandler> priorityList = getActiveGame().getPriorityTurnOrder();
        connectedPlayers.clear();
        connectedPlayers.addAll(priorityList);
        currentPlayerIndex = 0;  // Ensure the closest player starts

        sendCurrentCards(currentRegister);
        sendCurrentPlayer();

        LOGGER.info("Starting activation phase. First player should be Client ID: {}", connectedPlayers.get(0).getClientID());
    }


    /**
     * Handles the processing of the current card in the player's active register.
     * If the card requires replacement, it is replaced and processed. Updates about
     * the played card are broadcast to all players, and the game progresses to the next player.
     *
     * @param player The {@code PlayerHandler} representing the player whose card is being processed.
     */
    public void handleCurrentCards(PlayerHandler player) {
        String currentCard = player.getRegisters()[currentRegister];
        if (currentCard == null) {
            LOGGER.info("[Activation Phase] Player {} has no card in register {}", player.getClientID(), currentRegister);
        }

        if (shouldReplaceCard(currentCard)) {
            replaceCard(player.getClientID(), currentRegister, player.draw());
        }
        LOGGER.debug("sending cardplayed");
        send2all(new Message("CardPlayed", new CardPlayedBody(player.getClientID(), player.getRegisters()[currentRegister])));
        sendAction(currentRegister, player);

        if (activeGame.hasPlayerWon(player.getPlayer())) {
            send2all(new Message<>("GameFinished", new GameFinishedBody(player.getClientID())));
            activeGame.finishGame();
            LOGGER.info("Game finished! Player {} is the winner!", player.getClientID());
            return;
        }

        nextPlayer();
        roundPlayerIndex++;


            if (connectedPlayers.size() == roundPlayerIndex) {
                currentRegister++;
                roundPlayerIndex = 0;

            if (currentRegister <= 4) {
                LOGGER.info("Register {} completed. Recalculating priority...", currentRegister);

                if (allPlayersHaveExecutedCurrentRegister()) {
                    LOGGER.info("All players finished register {}. Recalculating priority based on antenna...", currentRegister);
                    List<PlayerHandler> updatedPriorityList = new ArrayList<>(activeGame.getPriorityTurnOrder());

                    connectedPlayers.clear();
                    connectedPlayers.addAll(updatedPriorityList);

                        LOGGER.info("Priority updated: New order: {}", connectedPlayers);
                    }
                    for (PlayerHandler playerHandler : connectedPlayers) {
                        for (int i = 0; i < activeGame.getBoard().getGameMap().get(playerHandler.getPlayer().getRobot().getPosition().getX()).get(playerHandler.getPlayer().getRobot().getPosition().getY()).size(); i++) {
                            if (activeGame.getBoard().getGameMap().get(playerHandler.getPlayer().getRobot().getPosition().getX()).get(playerHandler.getPlayer().getRobot().getPosition().getY()).get(i).getType().equals("ConveyorBelt")) {
                                activeGame.handleBelt(playerHandler.getPlayer());
                            }
                        }
                    }
                    for (PlayerHandler playerHandler : connectedPlayers) {
                        for (int i = 0; i < activeGame.getBoard().getGameMap().get(playerHandler.getPlayer().getRobot().getPosition().getX()).get(playerHandler.getPlayer().getRobot().getPosition().getY()).size(); i++) {
                            if (activeGame.getBoard().getGameMap().get(playerHandler.getPlayer().getRobot().getPosition().getX()).get(playerHandler.getPlayer().getRobot().getPosition().getY()).get(i).getType().equals("PushPanel")) {
                                activeGame.handlePanel(playerHandler.getPlayer());
                            }
                        }
                    }
                    for (PlayerHandler playerHandler : connectedPlayers) {
                        activeGame.applyFieldEffects(playerHandler.getPlayer());
                    }
                    activeGame.robotShootLaser();
                    sendCurrentCards(currentRegister);
                }

            }
            if (currentRegister == 5) {
                LOGGER.info("Final register executed. Processing end-of-phase mechanics before restarting programming phase...");
                for (PlayerHandler playerHandler : connectedPlayers) {
                    Position robotPos = playerHandler.getPlayer().getRobot().getPosition();
                    List<Field> fieldsAtPos = activeGame.getBoard().getGameMap().get(robotPos.getX()).get(robotPos.getY());
                    for (Field field : fieldsAtPos) {
                        switch (field.getType()) {
                            case "ConveyorBelt":
                                activeGame.handleBelt(playerHandler.getPlayer());
                                break;
                            case "PushPanel":
                                activeGame.handlePanel(playerHandler.getPlayer());
                                break;
                        }
                    }
                    activeGame.applyFieldEffects(playerHandler.getPlayer());
                }
                activeGame.robotShootLaser();
                activeGame.updatePlayerCheckPoints();

                currentRegister = 0;
                startProgrammingPhase();
            }

    }


    /**
     * Replaces a card in the specified register for the given player.
     * Sends a message to all players notifying them about the card replacement.
     *
     * @param clientID The ID of the player whose card is being replaced.
     * @param register The register index where the card is being replaced.
     * @param newCard  The new card to be placed in the register.
     */
    private void replaceCard(int clientID, int register, String newCard) {
        PlayerHandler player = findPlayerByClientID(clientID);
        if (player != null) {
            player.getRegisters()[register] = newCard;

            Message replaceCardMessage = new Message("ReplaceCard", new ReplaceCardBody(register, newCard, clientID));
            send2all(replaceCardMessage);

            LOGGER.info("Replaced card in register {} for ClientID {} with {}", register, clientID, newCard);
        } else {
            LOGGER.warn("Player not found for ClientID: {}", clientID);
        }
    }

    /**
     * Determines whether a card should be replaced based on its type.
     *
     * @param card The card to evaluate for replacement.
     * @return {@code true} if the card should be replaced, {@code false} otherwise.
     */
    private boolean shouldReplaceCard(String card) {
        // Example: Replace spam cards
        return "Spam".equals(card);
    }

    /**
     * Processes a card played by a player, performing the corresponding action based on the card type.
     *
     * @param register The register index in which the card is placed.
     * @param card     The card to be processed.
     * @param player   The player object associated with the client.
     */
    private void processCard(int register, String card, Player player) {
        if (card == null) {
            LOGGER.warn("No card in register {} for ClientID {}", register, player.getID());
            return;
        }
        LOGGER.info("Processing card '{}' in register {} for ClientID {}", card, register, player.getID());

        // Game-specific logic for processing the card
        switch (card) {
            case "Move 1":
            case "Move 2":
            case "Move 3":
            case "Backup":
                LOGGER.info("Calling movePlayer for ClientID {} with card: {}", player.getID(), card);
                LOGGER.debug("Direction of robot before move: {}", player.getRobot().getDirection());
                getActiveGame().movePlayer(player.getID(), card, (ArrayList<PlayerHandler>) connectedPlayers, player, player.getRobot().getDirection());
                break;
            case "Turn Left":
            case "Turn Right":
            case "U-Turn":
                LOGGER.info("Calling rotatePlayerDirection for ClientID {} with card: {}", player.getID(), card);
                getActiveGame().rotatePlayer(player, card);
                LOGGER.debug("Direction of robot after turning: {}", player.getRobot().getDirection());
                break;
            case "Power Up":
                LOGGER.info("Calling handlePowerUpCard for ClientID {} with card: {}", player.getID(), card);
                getActiveGame().handlePowerUpCard(player);
                break;
            case "Spam":
                handleSpamCard(register, player);
                break;
            case "Trojan":
                handleTrojanHorseCard(player);
                break;
            case "Worm":
                handleWormCard(player);
                break;
            case "Virus":
                handleVirusCard(player);
                break;
        }
    }

    /**
     * Checks if a specific figure has already been taken by any player.
     *
     * @param figure The figure to check.
     * @return {@code true} if the figure is not taken, {@code false} otherwise.
     */
    public Boolean FigureAlreadyTaken(int figure) {
        boolean flag = true;
        for (PlayerHandler playerHandler : connectedPlayers) {

            if (!(playerHandler == null) && !(playerHandler.getFigure() == -1)) {
                if (playerHandler.getFigure() == figure) {
                    flag = false;
                }
            }
        }
        return (flag);
    }

    /**
     * Sets the readiness status of a player and manages game state transitions accordingly.
     *
     * @param readyPlayerHandler The {@link PlayerHandler} representing the player whose status is being updated.
     * @param ready              A {@code Boolean} indicating whether the player is ready ({@code true}) or not ({@code false}).
     */
    public void setStatus(PlayerHandler readyPlayerHandler, Boolean ready) {
        boolean first = true;//is this player the first one getting ready?
        boolean last = true;//is this player the last one getting ready?

        //player hat sich true gesetzt
        if (readyPlayerHandler.getIsAi()) {
            return;
        }

        if (ready) {

            for(PlayerHandler playerHandler : connectedPlayers){
                LOGGER.debug("isready {} and isai {}", playerHandler.getReady(), playerHandler.getIsAi());
                if(playerHandler.getReady() && !playerHandler.getIsAi()){
                    LOGGER.debug("setting first to false");
                    first = false;
                }
            }

            for(PlayerHandler playerHandler : connectedPlayers){
                if(!playerHandler.getReady() && !(readyPlayerHandler==playerHandler)){
                    LOGGER.debug("setting last to false");
                    last=false;
                }
            }





//            for (PlayerHandler playerHandler : connectedPlayers) {
//
//                if (playerHandler.getReady() && !(playerHandler.getIsAi())) {
//
//                    first = false;
//                } else if (!(playerHandler.getClientID() == readyPlayerHandler.getClientID())) {
//
//                    last = false;
//                }
//            }



            if (connectedPlayers.size() == 1) {
                first = true;
                last = false;
            }

            if (first) {
                ArrayList<String> maps = new ArrayList<>();
                maps.add("DizzyHighway");
                maps.add("Extra Crispy");
                maps.add("Lost Bearings");
                maps.add("Death Trap");
                readyPlayerHandler.send2Client(new Message<MessageBody>("SelectMap", new SelectMapBody(maps)));
                LOGGER.debug("Prompted Player {} to select a map.", connectedPlayers.get(0).getClientID());
            }

            if ((connectedPlayers.size() == requiredPlayers) && last) {
                LOGGER.debug("initialize map");
                if (selectedMap != null) {
                    LinkedList<List<List<Field>>> map = activeGame.startGame(selectedMap);

                    if (map != null && !map.isEmpty()) {
                        isMapInitialized = true;

                        // Notify all players that the game has started
                        GameStartedBody body = new GameStartedBody(5, map);

                        Type messageType = new TypeToken<Message<GameStartedBody>>() {
                        }.getType();
                        String json = gson.toJson(new Message<>("GameStarted", body), messageType);
                        LOGGER.debug("Serialized gameMap: {}", json);
                        sendMap2all(json);

                        // Transition to active phase since map is initialized
                        LOGGER.info("Map initialized. Transitioning to the active phase...");
                        transitionToActivePhase();
                    } else {
                        LOGGER.error("Map initialization failed. Game cannot start.");
                        // Optionally, add error handling or notify players about the failure
                    }
                } else {
                    startAfterMapSelction = true;
                    LOGGER.error("Map initialization failed. Map wasn't selected");
                    // Optionally, add error handling or notify players about the failure
                }

            }

            LOGGER.info("Player {} marked as ready.", readyPlayerHandler.getClientID());
        } else {

                boolean anyRealPlayerReady = false;

                for (PlayerHandler playerHandler : connectedPlayers) {
                    // Überspringe den Spieler, der gerade auf "false" gesetzt wird
                    if (playerHandler == readyPlayerHandler) {
                        continue;
                    }

                    if (playerHandler.getReady() && !playerHandler.getIsAi()) {
                        anyRealPlayerReady = true;
                        break; // Ein echter Spieler ist noch "ready", also abbrechen
                    }
                }

                if (!anyRealPlayerReady) {
                    LOGGER.debug("No real players are ready after readyPlayerHandler changes. Setting map to null.");
                    selectedMap = null;
                }

        }

    }

    /**
     * Receives a message and adds it to the incoming message queue for processing.
     *
     * @param message The {@link Message} object containing the message body and type.
     */
    public void receive(Message<MessageBody> message) {
        LOGGER.debug("Raw input: {}", message);
        incoming.add(message);
    }

    /**
     * Retrieves the protocol version used by the server.
     *
     * @return A {@code String} representing the protocol version.
     */
    public String getProtocol() {
        return PROTOCOL;
    }

    /**
     * Gets the active game instance.
     *
     * @return The active game instance.
     */
    public static Game getActiveGame() {
        return activeGame;
    }

    /**
     * Handles the reboot process for a given player. The player's robot is moved to a reboot field,
     * its registers are reset, and its direction is set to the top. Notifies all connected players
     * about the reboot and the movement of the player's robot.
     *
     * @param player The {@code Player} object representing the player to be rebooted.
     */
    public static void handleReboot(Player player) {
        handleDrawDamage(2, player);
        getHandlerFromId(player.getID()).resetRegisters();
        Position position = player.getRobot().getPosition();
        List<List<List<Field>>> map = activeGame.getBoard().getGameMap();
        Field field = map.get(position.getX()).get(position.getY()).get(0);

        Position rebootField;
        LOGGER.debug("IsOnSideboard: " + isOnSideboard(field));
        if (!isOnSideboard(field)) {
            rebootField = findRebootField();
            LOGGER.debug("RebootPosition: " + rebootField.getX());
        } else {
            rebootField = findPlayerByClientID(player.getID()).getStartingpoint();
            LOGGER.debug("RebootPosition_Startpoint: " + rebootField.getX());
        }

        handleRebootConflicts(player, rebootField);
        //player.getRobot().setPosition(rebootField);
        player.setDirection(Direction.TOP);

        send2all(new Message("Reboot", new RebootBody(player.getID())));
        LOGGER.info("Player {} has rebooted.", player.getID());
    }

    /**
     * Resolves conflicts that occur when multiple players attempt to reboot onto the same position on the board.
     * If a conflict arises, the method either pushes the conflicting player to the next available position
     * or relocates them to a free starting position if no valid adjacent position exists.
     *
     * @param rebootingPlayer The player that initiated the reboot.
     * @param rebootPosition  The position where the rebooting player's robot is attempting to move.
     */
    public static void handleRebootConflicts(Player rebootingPlayer, Position rebootPosition) {
        for (PlayerHandler otherPlayer : connectedPlayers) {
            if (!otherPlayer.getPlayer().equals(rebootingPlayer) && otherPlayer.getPlayer().getRobot().getPosition().equals(rebootPosition)) {
                LOGGER.debug("Debug: Reboot conflict moving robot");
                OrientatedField restartPoint = (OrientatedField) getActiveGame().getBoard().getFieldAt(findRebootField());
                Direction rebootFieldDirection = Direction.valueOf(restartPoint.getOrientations().get(0).toUpperCase());
                activeGame.movePlayer(otherPlayer.getClientID(), "Move 1", (ArrayList<PlayerHandler>) connectedPlayers, otherPlayer.getPlayer(), rebootFieldDirection);
                if (otherPlayer.getPlayer().getRobot().getPosition().equals(rebootPosition)) {
                    rebootingPlayer.getRobot().setPosition(activeGame.getFreeStartingPosition());
                }

            } else {
                rebootingPlayer.getRobot().setPosition(rebootPosition);
                send2all(new Message("Movement",
                        new MovementBody(otherPlayer.getID(), otherPlayer.getPlayer().getRobot().getPosition().getX(), otherPlayer.getPlayer().getRobot().getPosition().getY())));
            }
        }
    }

    /**
     * Finds the first available "RestartPoint" on the game map.
     * A "RestartPoint" is a designated field where players can reboot their robots.
     *
     * @return The position of the first "RestartPoint" found on the game map.
     * Returns {@code null} if no "RestartPoint" is found.
     */
    public static Position findRebootField() {
        List<List<List<Field>>> map = activeGame.getBoard().getGameMap();
        for (int x = 0; x < map.size(); x++) {
            for (int y = 0; y < map.get(x).size(); y++) {
                List<Field> fieldsAtPosition = map.get(x).get(y);
                for (Field field : fieldsAtPosition) {
                    if ("RestartPoint".equals(field.getType())) {
                        return new Position(x, y);
                    }
                }
            }
        }
        return null;
    }

    /**
     * Initializes the damage piles for the game.
     */
    //Spam: 0 Virus: 1 Trojan: 2 Wurm: 3
    public void initializeDamagePile() {
        damagePiles.add(new DamagePile("Spam", 38));
        damagePiles.add(new DamagePile("Virus", 18));
        damagePiles.add(new DamagePile("Trojan", 12));
        damagePiles.add(new DamagePile("Wurm", 6));
    }

    /**
     * Retrieves a list of available damage piles that have remaining cards.
     * Each damage pile is checked for availability based on its count.
     *
     * @return A list of strings representing the types of damage piles that still have cards available.
     */
    public static List<String> getAvailablePiles() {
        List<String> availablePiles = new ArrayList<>();
        for (DamagePile pile : damagePiles) {
            LOGGER.debug("Damage pile count for {}: {}", pile.getType(), pile.getCount());
            if (pile.getCount() > 0) {
                availablePiles.add(pile.getType());
                LOGGER.debug("Added damage pile: {}", pile.getType());
            }
        }
        return availablePiles;

    }

    /**
     * Handles the process of drawing damage cards for a player.
     * This method determines the available damage piles and selects cards based on the requested amount of damage.
     * If no cards are available, a warning is logged.
     *
     * @param damage The number of damage cards to be drawn by the player.
     * @param player The player for whom the damage cards are being drawn.
     */
    public static void handleDrawDamage(int damage, Player player) {
        List<String> availablePiles = getAvailablePiles();
        List<String> drawnCards = new ArrayList<>();
        int clientID = player.getID();
        PlayerHandler targetPlayer = findPlayerByClientID(clientID);

        if (availablePiles.isEmpty()) {
            LOGGER.warn("No cards available for client {}", clientID);
            return;
        }

        for (int i = 0; i < damage; i++) {
            if (damagePiles.get(0).getCount() == 0) {
                if (availablePiles.isEmpty()) {
                    LOGGER.error("Damage piles are all empty.");
                    targetPlayer.send2Client(new Message("Error", new ErrorBody("All damage piles are empty, couldn't draw more damage cards!")));
                    break;
                } else {
                    handlePickDamage(player.getID(), damage - i);
                    return;
                }
            } else {
                drawnCards.add("Spam");
                alreadyDrawnCards.add("Spam");
                targetPlayer.addToDiscardPile("Spam");
                damagePiles.get(0).decrementCount();
            }
        }

        if (!drawnCards.isEmpty()) {
            Message drawDamageMessage = new Message("DrawDamage", new DrawDamageBody(clientID, drawnCards));
            targetPlayer.send2Client(drawDamageMessage);
            LOGGER.info("Sent DrawDamage to client {}: {}", clientID, drawnCards);
        } else {
            LOGGER.error("PlayerHandler not found for clientID: {}", clientID);
        }
        alreadyDrawnCards = new ArrayList<>();
    }

    /**
     * Handles the process of allowing a player to pick a specified number of damage cards from available damage piles.
     * If no damage piles are available, a warning is logged.
     *
     * @param clientID The ID of the client who needs to pick damage cards.
     * @param count    The number of damage cards the client needs to pick.
     */
    public static void handlePickDamage(int clientID, int count) {
        List<String> availablePiles = getAvailablePiles();
        if (availablePiles.isEmpty()) {
            LOGGER.warn("No damage cards available for client {}", clientID);
            return;
        }

        Message pickDamageMessage = new Message("PickDamage", new PickDamageBody(count, availablePiles));
        PlayerHandler targetPlayer = findPlayerByClientID(clientID);
        if (targetPlayer != null) {
            targetPlayer.send2Client(pickDamageMessage);
            LOGGER.info("Sent PickDamage to player {}", clientID);

        } else {
            LOGGER.warn("Player not found for clientID {}", clientID);
        }

    }

    /**
     * Handles the selection of damage cards by a client.
     * Decrements the count of the selected damage card types and applies their effects to the player.
     * Sends the updated damage cards to the client.
     *
     * @param clientID    the ID of the client who selected the damage cards
     * @param damageCards a list of damage card types selected by the client
     */
    public void handleSelectedDamage(int clientID, List<String> damageCards) {
        if (damageCards == null || damageCards.isEmpty()) {
            LOGGER.warn("No damage cards selected by client: {}", clientID);
            return;
        }
        PlayerHandler targetPlayer = findPlayerByClientID(clientID);

        int i = 0;
        for (String card : damageCards) {
            if (getAvailablePiles().isEmpty()) {
                targetPlayer.send2Client(new Message("Error", new ErrorBody("All damage piles are empty, couldn't draw more damage cards!")));
                break;
            } else {
                for (DamagePile damagePile : damagePiles) {
                    if (damagePile.getType().equals(card)) {
                        if (damagePile.getCount() > 0) {
                            alreadyDrawnCards.add(card);
                            targetPlayer.addToDiscardPile(card);
                            damagePile.decrementCount();
                            break;
                        } else {
                            targetPlayer.send2Client(new Message("Error", new ErrorBody("Damage pile" + damagePile.getType() + " is empty please select a different damage card!")));
                            targetPlayer.send2Client(new Message("PickDamage", new PickDamageBody(damageCards.size(), getAvailablePiles())));
                        }
                    }
                }
                damageCards.remove(i);
                i = i++;
            }
        }
        if (alreadyDrawnCards.isEmpty()) {
            LOGGER.warn("No cards could be drawn from the selected piles by client: {}", clientID);
            return;
        }

        PlayerHandler targetPlayerHandler = findPlayerByClientID(clientID);
        if (targetPlayerHandler == null) {
            LOGGER.error("Player not found for clientID: {}", clientID);
            return;
        }

        Message drawDamageMessage = new Message("DrawDamage", new DrawDamageBody(clientID, alreadyDrawnCards));
        targetPlayerHandler.send2Client(drawDamageMessage);


        LOGGER.info("Sent DrawDamage to client: {} with cards: {}", clientID, alreadyDrawnCards);
        LOGGER.debug("Updated damage piles: {}", damagePiles);
        alreadyDrawnCards = new ArrayList<>();
    }

    /**
     * Retrieves the PlayerHandler associated with the given player ID.
     *
     * @param id the unique ID of the player
     * @return the PlayerHandler associated with the given ID, or {@code null} if no such player exists
     */
    public static PlayerHandler getHandlerFromId(int id) {
        for (PlayerHandler ph : connectedPlayers) {
            if (ph.getID() == id) {
                return ph;
            }
        }
        return null;
    }

//    public static void pushRobot(Robot robot) {
//        Position pushedPosition = activeGame.getBoard().getNextPosition(robot.getPosition(), robot.getDirection());
//        if (activeGame.getBoard().isPositionFree(pushedPosition)) {
//            robot.setPosition(pushedPosition);
//            LOGGER.info("Robot {} pushed to {} ", robot.getID(), pushedPosition);
//        } else {
//            Position freeStartPosition = activeGame.getBoard().getFreeStartingPosition();
//            robot.setPosition(freeStartPosition);
//            LOGGER.info("Robot {} rebooted to a free starting position {}", robot.getID(), freeStartPosition);
//        }
//    }

    public void checkCheckpoint(PlayerHandler playerHandler) {
        Player player = playerHandler.getPlayer();
        Position currentPosition = player.getRobot().getPosition();
        Field currentField = getActiveGame().getBoard().getFieldAt(currentPosition);

        if (currentField instanceof CounterField && currentField.getType().equals("CheckPoint")) {
            CounterField checkpointField = (CounterField) currentField;
            int checkpointNumber = checkpointField.getCount();
            if (player.canCompleteCheckpoint(checkpointNumber)) {

                player.completeCheckpoint(new CheckPoint(checkpointNumber, player.getRobot().getPosition()));
                player.addCheckpointToken(new CheckPointToken(checkpointNumber));

                LOGGER.info("Player {} reached checkpoint {}.", player.getID(), checkpointNumber);


                send2all(new Message<>("CheckPointReached", new CheckPointReachedBody(player.getID(), checkpointNumber)));


                if (getActiveGame().hasPlayerWon(player)) {
                    LOGGER.info("Player {} has collected all checkpoints. Waiting for all players to finish register {} before declaring victory.", player.getID(), getCurrentRegister());
                }
            }
        }
    }


    public static int getCurrentRegister() {
        return currentRegister;
    }

    public static boolean checkFieldWhileMoving(Player player, Position position, Direction direction) {
        List<List<List<Field>>> map = activeGame.getBoard().getGameMap();
        if (position.getX() < 0 || position.getY() < 0 || position.getX() >= map.size() || position.getY() >= map.get(position.getX()).size()) {
            handleReboot(player);
            return false;
        }
        for (int i = 0; i < map.get(position.getX()).get(position.getY()).size(); i++) {
            if (position.getX() < 0 || position.getY() < 0 || position.getX() >= map.size() || position.getY() >= map.get(position.getX()).size()) {
                handleReboot(player);
                return false;
            } else if (map.get(position.getX()).get(position.getY()).get(i).getType().contains("Wall")) {
                Wall wall = (Wall) map.get(position.getX()).get(position.getY()).get(i);
                if (wall.getOrientations().contains(invertDirection(direction).toString().toLowerCase())) {
                    return false;
                }
            } else if (map.get(position.getX()).get(position.getY()).get(i).getType().contains("Antenna")) {
                return false;
            } else if (map.get(position.getX()).get(position.getY()).get(i).getType().contains("Pit")) {
                handleReboot(player);
                return false;
            }
        }

        //check if players are on that field
        for (PlayerHandler playerHandler : connectedPlayers) {
            Position otherPlayerPosition = playerHandler.getPlayer().getRobot().getPosition();
            if (otherPlayerPosition.equals(position)) {
                activeGame.movePlayer(playerHandler.getID(), "Move 1", (ArrayList<PlayerHandler>) connectedPlayers, playerHandler.getPlayer(), direction);
                if (playerHandler.getPlayer().getRobot().getPosition().equals(position)) {
                    LOGGER.debug("Can't move robot");
                    return false;
                } else {
                    send2all(new Message("Movement", new MovementBody(playerHandler.getID(), playerHandler.getPlayer().getRobot().getPosition().getX(), playerHandler.getPlayer().getRobot().getPosition().getY())));
                }
            }
        }
        return true;
    }


    public static Direction invertDirection(Direction dir) {
        switch (dir) {
            case RIGHT:
                return Direction.LEFT;
            case LEFT:
                return Direction.RIGHT;
            case TOP:
                return Direction.BOTTOM;
            case BOTTOM:
                return Direction.TOP;
            default:
                LOGGER.warn("Direction Error: {}", dir);
                break;
        }
        return null;
    }

    /**
     * Handles the Spam card effect for the player.
     *
     * @param player The affected player.
     */
    public void handleSpamCard(int register, Player player) {
        PlayerHandler playerHandler = findPlayerByClientID(player.getID());
        if (playerHandler == null) {
            LOGGER.warn("Player not found for ClientID: {}", player.getID());
            return;
        }
        String newDrawnCard = playerHandler.draw();
        processCard(register, newDrawnCard, player);
    }

    /**
     * Handles the Worm card effect for the player.
     *
     * @param player The affected player.
     */
    public void handleWormCard(Player player) {
        if (player == null) {
            LOGGER.warn("Player not found for ClientID: {}", player.getID());
            return;
        }
        LOGGER.info("Player {} hit by Worm card: Reboot initiated.", player.getID());
        handleReboot(player);
    }

    /**
     * Handles the Trojan Horse card effect for the player.
     *
     * @param player The affected player.
     */
    public void handleTrojanHorseCard(Player player) {
        LOGGER.info("Player {} hit by Trojan Horse: Drawing two Spam cards.", player.getID());
        handleDrawDamage(2, player);
    }

    /**
     * Handles the Virus card effect for the player.
     *
     * @param player The affected.
     */
    public void handleVirusCard(Player player) {
        //todo check if this is ok
        PlayerHandler playerHandler = findPlayerByClientID(player.getID());
        if (playerHandler == null) {
            LOGGER.warn("Player not found for ClientID: {}", player.getID());
            return;
        }
        Position currentPosition = player.getRobot().getPosition();
        List<Player> allPlayers = new ArrayList<>();
        for (PlayerHandler playerHandler1 : connectedPlayers) {
            allPlayers.add(playerHandler1.getPlayer());
        }
        LOGGER.info("Player {} hit by Virus: Applying Virus effects.", player.getID());

        for (Player otherPlayer : allPlayers) {
            if (!otherPlayer.equals(player)) {
                Position otherPosition = otherPlayer.getRobot().getPosition();
                if (isWithinSixSpaces(currentPosition, otherPosition)) {
                    PlayerHandler affectedHandler = findPlayerByClientID(otherPlayer.getID());
                    if (affectedHandler != null) {
                        handleVirusEffect(affectedHandler);
                    }
                }
            }
        }
    }

    /**
     * Handles the effect of the Virus card by applying damage to the affected player.
     *
     * @param playerHandler The affected Player.
     */
    private void handleVirusEffect(PlayerHandler playerHandler) {
        LOGGER.info("Player {} affected by Virus damage.", playerHandler.getClientID());
        Stack<String> programmingPile = playerHandler.getProgrammingPile();
        if (programmingPile.isEmpty()) {
            playerHandler.refillProgrammingDeck();
        }
        if (!programmingPile.isEmpty()) {
            String virusEffectCard = programmingPile.remove(0);
            LOGGER.info("Virus effect applied: {}", virusEffectCard);

        }
    }

    /**
     * Checks if the two positions are within six spaces of each other.
     *
     * @param pos1 The first position.
     * @param pos2 The second position.
     * @return True if the positions are within six spaces, false otherwise.
     */
    private boolean isWithinSixSpaces(Position pos1, Position pos2) {
        int dx = Math.abs(pos1.getX() - pos2.getX());
        int dy = Math.abs(pos1.getY() - pos2.getY());
        return dx + dy <= 6;
    }

    public static boolean isOnSideboard(Field field) {
        switch (field.getType()) {
            case "Empty":
                DefaultField dField = (DefaultField) field;
                return dField.getIsOnBoard().equals("A");
            case "StartPoint":
                dField = (DefaultField) field;
                return dField.getIsOnBoard().equals("A");
            case "ConveyorBelt":
                Belt belt = (Belt) field;
                return belt.getIsOnBoard().equals("A");
            case "PushPanel":
                PushPanel pushPanel = (PushPanel) field;
                return pushPanel.getIsOnBoard().equals("A");
            case "Gear":
                OrientatedField oField = (OrientatedField) field;
                return oField.getIsOnBoard().equals("A");
            case "Pit":
                dField = (DefaultField) field;
                return dField.getIsOnBoard().equals("A");
            case "EnergySpace":
                CounterField cField = (CounterField) field;
                return cField.getIsOnBoard().equals("A");
            case "Wall":
                Wall wall = (Wall) field;
                return wall.getIsOnBoard().equals("A");
            case "Laser":
                Laser laser = (Laser) field;
                return laser.getIsOnBoard().equals("A");
            case "Antenna":
                oField = (OrientatedField) field;
                return oField.getIsOnBoard().equals("A");
            case "CheckPoint":
                cField = (CounterField) field;
                return cField.getIsOnBoard().equals("A");
            case "RestartPoint":
                oField = (OrientatedField) field;
                return oField.getIsOnBoard().equals("A");
        }
        return false;
    }


    /**
     * Handles player disconnection by checking the remaining players:
     * <ul>
     *   <li>If one player remains, they are declared the winner, and the game ends.</li>
     *   <li>If no players remain, the game ends with no winner.</li>
     *   <li>If two or more players remain, the game continues.</li>
     * </ul>
     * Cleans up the game state if necessary.
     */
    public void handleDisconnection() {
        // Check if the game is already finished
        if (!isGameActive) {
            LOGGER.info("Game is already finished. No more actions can be taken.");
            return;
        }

        // Check the number of remaining players
        if (connectedPlayers.size() < 2) {
            if (connectedPlayers.size() == 1) {
                // One player left: declare the winner
                int winnerID = connectedPlayers.get(0).getClientID();
                LOGGER.info("Only one player remains. Declaring Client {} as the winner.", winnerID);
                send2all(new Message<>("GameFinished", new GameFinishedBody(winnerID)));
            } else {
                // No players left: end the game with no winner
                LOGGER.info("No players remain. Ending the game with no winner.");
                send2all(new Message<>("GameFinished", new GameFinishedBody(-1)));
            }

            // Stop all game-related actions and clean up
            stopGameActions();
            activeGame.finishGame(); // Additional cleanup, if required
        } else {
            LOGGER.info("Player disconnected. Remaining players: {}", connectedPlayers.size());
        }
    }


    private void stopGameActions() {
        isGameActive = false;
        LOGGER.info("Game is no longer active. Stopping all game-related actions.");

        // Use a copy of the list to avoid ConcurrentModificationException
        List<PlayerHandler> playersCopy = new ArrayList<>(connectedPlayers);

        for (PlayerHandler player : playersCopy) {
            player.terminate(); // Ensure each player connection is gracefully closed
            LOGGER.info("Terminated connection for Player {}.", player.getClientID());
        }

        LOGGER.info("All game-related actions and connections have been stopped.");
    }

    /**
     * Handles player disconnection and updates the game state accordingly.
     *
     * @param disconnectedPlayer The player who disconnected.
     */
    public synchronized void handlePlayerDisconnection(PlayerHandler disconnectedPlayer) {
        int disconnectedPlayerIndex = connectedPlayers.indexOf(disconnectedPlayer);
        // Remove the player from the game
        connectedPlayers.remove(disconnectedPlayer);
        LOGGER.info("Player {} disconnected. Total players: {}", disconnectedPlayer.getClientID(), connectedPlayers.size());

        // Notify all remaining players about the disconnection
        Message disconnectionMessage = new Message<>("ConnectionUpdate", new ConnectionUpdateBody(disconnectedPlayer.getClientID(), false, "remove"));
        send2all(disconnectionMessage);

        // Handle cleanup and disconnection
        disconnectedPlayer.terminate();
        if (!connectedPlayers.isEmpty()) {
            if (disconnectedPlayerIndex <= currentPlayerIndex) {
                currentPlayerIndex = (currentPlayerIndex - 1 + connectedPlayers.size()) % connectedPlayers.size();
            }
            sendCurrentPlayer(); // Notify remaining players of the next active player
        }
        // Ensure the termination process is triggered here
        handleDisconnection();
    }

    /**
     * Gets the property for the winner.
     *
     * @return the property for the winner
     */
    public IntegerProperty getWinnerProperty() {
        return winner;
    }

    /**
     * Gets the ID of the current winner.
     *
     * @return the winner's ID, or -1 if no winner is set
     */
    public Integer getWinner() {
        return winner.get();
    }

    /**
     * Sets the winner's ID.
     *
     * @param winner the ID of the player to set as the winner
     */
    public void setWinner(int winner) {
        this.winner.set(winner);
    }

    public boolean allPlayersHaveExecutedCurrentRegister() {
        for (PlayerHandler playerHandler : connectedPlayers) {
            if (!playerHandler.hasPlayedRegister(currentRegister)) { // Check if all players have played this register
                return false;
            }
        }
        return true;
    }

    public ArrayList<PlayerHandler> getConnectedPlayers() {
        return (ArrayList<PlayerHandler>) connectedPlayers;
    }

    public boolean getTimerStarted(){
        return timerStarted;
    }
}







