package Server;

import Game.*;
import Network.*;
import com.google.gson.Gson;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.io.PrintWriter;
import java.net.Socket;
import java.util.*;

import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

/**
 * The PlayerHandler class is responsible for managing the communication with a connected player.
 * It handles the player's messages, updates, and interacts with the server and the game logic.
 */
public class PlayerHandler implements Runnable {
    private static final Logger LOGGER = LogManager.getLogger(PlayerHandler.class);
    public boolean isDisconnected = false;
    private GameServer server;
    public Player player;
    private Socket socketServer;
    private String username;
    private int ClientID;
    //    private static int nextClientID = 1;
    private BufferedReader consoleReader;
    private PrintWriter serverWriter;
    private Gson gson;
    private Boolean connectionCheck = true;
    private Stack<String> programmingPile = new Stack<>();
//    private Deck programmingDeck;
//    private Deck discardDeck;
    private Stack<String> discardPile = new Stack<>();
    private List<String> handcards = new LinkedList<>();
    private String[] registers = new String[5];
    private int figure = -1;
    private boolean ready;
    private boolean startingPointSet = false;
    private boolean terminated = false;
    private Position startingpoint;
    private boolean isAi;
  //  private static int NEXT_ID=0;
   // private static final Object ID_LOCK= new Object();

    /**
     * Constructor to initialize the PlayerHandler with socket connection and server.
     *
     * @param socketServer The socket server for communication.
     * @param server       The game server managing the game.
     * @throws IOException If an error occurs while initializing streams.
     */
    public PlayerHandler(Socket socketServer, GameServer server) throws IOException {
        this.socketServer = socketServer;
        this.server = server;


        gson = GsonConfigurator.getConfiguredGson();
        consoleReader = new BufferedReader(new InputStreamReader(socketServer.getInputStream()));
        serverWriter = new PrintWriter(socketServer.getOutputStream(), true);

        programmingPile.addAll(Arrays.asList(
                "Move 1", "Move 1", "Move 1", "Move 1", "Move 1",
                "Move 2", "Move 2", "Move 2",
                "Move 3",
                "Turn Right", "Turn Right", "Turn Right",
                "Turn Left", "Turn Left", "Turn Left",
                "Backup",
                "Power Up",
                "Again", "Again",
                "U-Turn"
        ));
        Collections.shuffle(programmingPile);

        LOGGER.info("Initialized programming deck for Player {}", ClientID);
    }

    /**
     * Gets the Player object associated with this PlayerHandler.
     *
     * @return The Player object.
     */
    public Player getPlayer() {
        return this.player;
    }

    /**
     * Gets the current programming deck for the player.
     *
     * @return The player's programming pile.
     */
    public Stack<String> getProgrammingPile() {
        return programmingPile;
    }

    /**
     * Refills the programming deck from the discard pile and shuffles the deck.
     */
    public void refillProgrammingDeck() {
        if (programmingPile.isEmpty() && !discardPile.isEmpty()) {
            programmingPile.addAll(discardPile);
            discardPile.clear();
            Collections.shuffle(programmingPile);
            LOGGER.info("Programming deck refilled and shuffled for Player {}", ClientID);
        }
    }

    /**
     * Gets the discard pile for the player.
     *
     * @return The player's discard pile.
     */
    public List<String> getDiscardPile() {
        return discardPile;
    }

    /**
     * Starts the main thread for handling messages from the player.
     */
    @Override
    public void run() {
        Thread.currentThread().setName("Player-" + ClientID);
        LOGGER.info("Thread name set to: {}", Thread.currentThread().getName());
        LOGGER.info("Sending HelloClient to Player {}", ClientID);
        send2Client(new Message<>("HelloClient", new HelloClientBody(server.getProtocol())));

        // Start the heartbeat timer
        Thread timer = new Thread(() -> {
            while (!terminated) {
                try {
                    Thread.sleep(30000);
                    synchronized (this) {
                        if (!connectionCheck) {
                            LOGGER.info("Player {} is disconnected. Stopping heartbeat timer.", ClientID);
                            terminate(); // Terminate connection if no response
                            break;
                        }
                        connectionCheck = false;
                    }
                    send2Client(new Message<>("Alive", new AliveBody()));
                } catch (InterruptedException e) {
                    LOGGER.error("Timer interrupted for Player {}: {}", ClientID, e.getMessage(), e);
                    break;
                }
            }
        }, "HeartbeatTimer-Player-" + ClientID);
        timer.setDaemon(true);
        timer.start();

        // Read messages from the client
        try {
            while (!terminated) {
                String line = consoleReader.readLine();
                if (line == null || line.isEmpty()) {
                    LOGGER.warn("Player {} disconnected.", ClientID);
                    server.handlePlayerDisconnection(this);
                    break;
                }

                try {
                    Message<MessageBody> message = gson.fromJson(line, Message.class);
                    if (message != null) {
                        toServer(message);
                    } else {
                        LOGGER.warn("Received invalid message from Player {}: {}", ClientID, line);
                    }
                } catch (Exception ex) {
                    LOGGER.error("Error processing message from Player {}: {}", ClientID, ex.getMessage(), ex);
                }
            }
        } catch (IOException e) {
            LOGGER.error("Player {} disconnected due to an IO error: {}", ClientID, e.getMessage(), e);
            server.handlePlayerDisconnection(this);
        } finally {
            terminate(); // Ensure cleanup
            LOGGER.info("Player {} thread terminated.", ClientID);
        }
    }


    /**
     * Handles incoming messages from the client and processes them accordingly.
     *
     * @param message The message received from the client.
     */
    public synchronized void toServer(Message<MessageBody> message) {
        LOGGER.info("Received message type: {}", message.getMessageType());
//toDo cases sort by alphabet -> ChatGPT

        switch (message.getMessageType()) {
            case "Alive":
                connectionCheck = true;
                break;
            case "HelloServer":
                LOGGER.info("Processing HelloServer...");
                HelloServerBody helloServerBody = (HelloServerBody) message.getMessageBody();
                if (checkProtocol(message)) {
                    setClientID();
                   // new Message<MessageBody>("Welcome", new WelcomeBody(ClientID));
                    LOGGER.info("Sending Welcome to client {}", ClientID);
                    send2Client(new Message<MessageBody>("Welcome", new WelcomeBody(this.ClientID)));
                    ArrayList<PlayerHandler> connectedPlayers = server.getConnectedPlayers();
                    for (PlayerHandler playerHandler : connectedPlayers) {
                        if (!(playerHandler.getFigure()==-1)) {
                            send2Client(new Message<>("PlayerAdded", new PlayerAddedBody(playerHandler.getClientID(),playerHandler.getUsername(), playerHandler.getFigure())));
                        }
                    }
                    isAi = helloServerBody.getAi();
                } else {
                    terminate();
                }
                break;
            case "SendChat":
                LOGGER.debug(gson.toJson(message));
                processChatMessage(message);
                break;
            case "SetStartingPoint":
                handleSetStartingPoint(message);
                break;
            case "PlayerValues":
                LOGGER.info("Processing PlayerValues...");
                PlayerValuesBody playerValuesBody = (PlayerValuesBody) message.getMessageBody();
                if (!server.FigureAlreadyTaken(playerValuesBody.getFigure())) {
                    send2Client(new Message<MessageBody>("Error", new ErrorBody("Figure already taken")));
                    break;
                } else
                    this.figure = playerValuesBody.getFigure();
                    this.username = playerValuesBody.getName();
                    server.receive(new Message<MessageBody>("PlayerAdded", new PlayerAddedBody(ClientID, username, figure)));

                this.player = new Player(getClientID(), new Robot(figure));
                LOGGER.info("Player {} is now {}", ClientID, player);
                break;
            case "SetStatus":
                SetStatusBody statusBody = (SetStatusBody) message.getMessageBody();
                server.setStatus(this, statusBody.getReady());
                ready=statusBody.getReady();
                send2Client(new Message<MessageBody>("PlayerStatus", new PlayerStatusBody(ClientID, statusBody.getReady())));
                break;
            case "MapSelected":
                server.receive(message);
                break;
            case "PlayCard":
                PlayCardBody playCardBody = (PlayCardBody) message.getMessageBody();
                LOGGER.debug("playcard: {}", playCardBody.getCard());
                server.handleCurrentCards(this);
                break;
            case "PlayerTurning":
                PlayerTurningBody turningBody = (PlayerTurningBody) message.getMessageBody();
                Player turningPlayer = server.getActiveGame().getPlayerByID(turningBody.getClientID());
                if (turningPlayer != null) {
                    turningPlayer.setDirection(Direction.valueOf(turningBody.getRotation().toUpperCase()));
                }
                LOGGER.info("Processing PlayerTurning: clientID={}, rotation={}", turningBody.getClientID(), turningBody.getRotation());
                server.send2all(message);
                break;
            case "RebootDirection":
                RebootDirectionBody rebootDirectionBody = (RebootDirectionBody) message.getMessageBody();
                player.getRobot().setDirection(rebootDirectionBody.getDirection());
                LOGGER.info("Reboot direction is currently getting ignored, but should be {}", rebootDirectionBody.getDirection());

                switch (rebootDirectionBody.getDirection().toString().toLowerCase()) {
                    case "top":
                        break;
                    case "right":
                        server.send2all(new Message("PlayerTurning", new PlayerTurningBody(getClientID(), "clockwise")));
                        break;
                    case "bottom":
                        server.send2all(new Message("PlayerTurning", new PlayerTurningBody(getClientID(), "clockwise")));
                        server.send2all(new Message("PlayerTurning", new PlayerTurningBody(getClientID(), "clockwise")));
                        break;
                    case "left":
                        server.send2all(new Message("PlayerTurning", new PlayerTurningBody(getClientID(), "counterclockwise")));
                        break;
                }
                break;
            case "Energy":
                EnergyBody energyBody = (EnergyBody) message.getMessageBody();
                Player energyPlayer = server.getActiveGame().getPlayerByID(energyBody.getClientID());
                if (energyPlayer != null) {
                    energyPlayer.setEnergy(energyBody.getCount());
                }
                LOGGER.info("Change of Energy: ClientID={}, new sum={}, source={}", energyBody.getClientID(), energyBody.getCount(), energyBody.getSource());
                server.send2all(message);
                break;
            case "CheckPointReached":
                CheckPointReachedBody checkPointReachedBody = (CheckPointReachedBody) message.getMessageBody();
                Player checkpointPlayer = server.getActiveGame().getPlayerByID(checkPointReachedBody.getClientID());
                if (checkpointPlayer != null) {
                    CheckPoint checkpoint = new CheckPoint(checkPointReachedBody.getNumber(), checkpointPlayer.getRobot().getPosition());
                    if (server.getActiveGame().hasPlayerWon(checkpointPlayer)) {
                        server.send2all(new Message<MessageBody>("GameFinished", new GameFinishedBody(checkPointReachedBody.getClientID())));
                        server.getActiveGame().finishGame();
                    }
                }
                LOGGER.info("Client {} has reached {} checkpoints", checkPointReachedBody.getClientID(), checkPointReachedBody.getNumber());
                server.send2all(message);
                break;
            case "GameFinished":
                GameFinishedBody gameFinishedBody = (GameFinishedBody) message.getMessageBody();
                server.getActiveGame().finishGame();
                LOGGER.info("Game finished. Winner: ClientID={}", gameFinishedBody.getClientID());
                server.send2all(message);
                break;
            case "SelectedCard":
                server.handleSelectedCard(message, this);
                break;
            case "SelectedDamage":
                SelectedDamageBody selectedDamageBody = (SelectedDamageBody) message.getMessageBody();
                server.handleSelectedDamage(getClientID(), selectedDamageBody.getCards());
                break;
            default:
                server.receive(message);
                break;
        }
    }

    /**
     * Handles the setting of the starting point for a player.
     *
     * @param message The message containing the starting point data.
     */
    private void handleSetStartingPoint(Message<MessageBody> message) {
        SetStartingPointBody body = (SetStartingPointBody) message.getMessageBody();
        server.markStartingPointAsTaken(body.getX(), body.getY(), this);
    }

    /**
     * Draws the specified number of cards from the programming pile.
     *
     * @param count The number of cards to draw.
     * @return A list of the drawn cards.
     */
    public List<String> drawCards(int count) {
        discardHandcards();
        for (int i = 0; i < count; i++) {
            handcards.add(draw());
        }
        // Log the cards drawn for debugging
        LOGGER.info("Player {} drew cards: {}", ClientID, handcards);
        return handcards;
    }
    public List<String> getHandCards() {
        return new ArrayList<>(handcards); // Returns a copy of the handcards list to prevent external modification.
    }


    /**
     * Draws a single card from the programming pile.
     *
     * @return The drawn card.
     */
    public synchronized String draw() {
        if (programmingPile.isEmpty()) {
            if (!discardPile.isEmpty()) {
                programmingPile.addAll(discardPile);
                discardPile.clear();
                Collections.shuffle(programmingPile);
                LOGGER.info("Programming deck refilled from discard pile and suffled");
//                LOGGER.error("Player {} has no cards left to draw in discard pile and deck.", ClientID);
                send2Client(new Message<MessageBody>("ShuffleCoding", new ShuffleCodingBody(ClientID)));
            } else {
                LOGGER.error("No cards available to draw for Player {}", ClientID);
            }
//            programmingPile.addAll(discardPile);
//            discardPile.clear();
//            Collections.shuffle(programmingPile);

//            LOGGER.info("Player {}'s discard pile shuffled into deck.", ClientID);
//            send2Client(new Message<MessageBody>("ShuffleCoding", new ShuffleCodingBody(ClientID)));
        }
        if (!programmingPile.isEmpty()) {
            String temp = programmingPile.pop();
            discardPile.add(temp);
            LOGGER.debug("Player {} drew card: {}", ClientID, temp);
            return temp;
        }
        return null;
    }

    /**
     * Discards all hand cards into the discard pile.
     */
    public void discardHandcards() {
        discardPile.addAll(handcards);
        handcards.clear();
        LOGGER.info("Player {} discarded hand.", ClientID);
    }

//    /**
//     * Discards hand cards and randomly places cards into registers.
//     *
//     * @return A list of the cards placed in the registers.
//     */
//    public List<String> discardHandAndRandomlyPlace() {
//        discardHandcards();
//
//        List<String> returnvalue = new ArrayList<>();
//        for (int i = 0; i < registers.length; i++) {
//            if (registers[i] == null) {
//                LOGGER.debug("Slot {} is empty and will be filled.", i);
//                String drawn = draw();
//                if(drawn == null){
//                    LOGGER.error("No cards available to draw");
//                    break;
//                }
//                registers[i] = drawn;
//                returnvalue.add(drawn);
//            }
//        }
//        LOGGER.info("Player {} got {}", ClientID, returnvalue);
//        return returnvalue;
//
//    }


    /**
     * Adds a card to the discard pile.
     *
     * @param card The card to add to the discard pile.
     */
    public void addToDiscardPile(String card) {
        discardPile.add(card);
    }


    /**
     * Validates if the starting point coordinates are within valid bounds.
     *
     * @param x The x-coordinate.
     * @param y The y-coordinate.
     * @return True if the coordinates are valid, false otherwise.
     */
    private boolean isValidStartingPoint(int x, int y) {
        return x >= 0 && y >= 0 && x < 10 && y < 10;
    }


    /**
     * Sends a message to the client.
     *
     * @param input The message to send.
     */
    public void send2Client(Message<MessageBody> input) {
        serverWriter.println(gson.toJson(input));
        LOGGER.debug("Sent message to client {}: {}", ClientID, gson.toJson(input));
    }

    /**
     * Sends a map to the client.
     *
     * @param input The map data to send.
     */
    public void sendMap2Client(String input) {
        serverWriter.println(input);
    }

    /**
     * Sets the client ID for the player based on the number of connected players.
     */
    //todo change it away from connected Players.size to something else (will cause problems otherwise, probably)
   public void setClientID() {
       LOGGER.info("setClientID called, new ID {}", ClientID);
        this.ClientID = server.connectedPlayers.size();
    }

    /**
     * Sets the figure for the player.
     *
     * @param chosenFigure The figure to set for the player.
     */
    public void setFigure(int chosenFigure) {
        LOGGER.info("Selected figure : {}", chosenFigure);
        figure = chosenFigure;
    }

    /**
     * Gets the client ID of the player.
     *
     * @return The client ID.
     */
    public int getClientID() {
        return ClientID;
    }

    /**
     * Gets the username of the player.
     *
     * @return The player's username.
     */
    public String getUsername() {
        return username;
    }

    /**
     * Checks the protocol version sent by the client.
     *
     * @param input The message received from the client.
     * @return True if the protocol matches, false otherwise.
     */
    public Boolean checkProtocol(Message<MessageBody> input) {
        if (!(input.getMessageBody() instanceof HelloServerBody)) {
            LOGGER.error("Invalid message body type for HelloServer.");
            return false;
        }

        HelloServerBody helloServerBody = (HelloServerBody) input.getMessageBody();
        return helloServerBody.getProtocol().equals(server.getProtocol());
    }

    /**
     * Gets the figure of the player.
     *
     * @return The player's figure.
     */
    public int getFigure() {
        return figure;
    }

    /**
     * Processes a chat message received from the player.
     *
     * @param message The message received.
     */
    private void processChatMessage(Message<MessageBody> message) {
        SendChatBody sendChatBody = (SendChatBody) message.getMessageBody();
        if (sendChatBody.getTo() == -1) {
            server.send2all(new Message<MessageBody>("ReceivedChat", new ReceivedChatBody(sendChatBody.getMessage(), this.ClientID, false)));
        } else {
            server.privateChat(new Message<MessageBody>("ReceivedChat", new ReceivedChatBody(sendChatBody.getMessage(), this.ClientID, true)),
                    sendChatBody.getTo());
        }
    }

    /**
     * Gets the ID of the player.
     *
     * @return The player ID.
     */
    public int getID() {
        return this.ClientID;
    }

    /**
     * Updates a register with the given card.
     *
     * @param register The register to update.
     * @param card     The card to place in the register.
     */
    public void updateRegister(int register, String card) {
        if (register < 0 || register >= registers.length) {
            LOGGER.warn("Invalid register index: {} for Player {}", register, ClientID);
            return;
        }

        if (card == null) {
            registers[register] = null;
            LOGGER.info("Cleared register {} for Player {}", register, ClientID);
        } else {
            registers[register] = card;
            LOGGER.info("Updated register {} with card '{}' for Player {}", register, card, ClientID);
        }

        if (areAllRegistersFilled()) {
            server.notifySelectionFinished(this);
        }
    }

    /**
     * Checks if all registers are filled with cards.
     *
     * @return True if all registers are filled, false otherwise.
     */
    public boolean areAllRegistersFilled() {
        for (String register : registers) {
            if (register == null) {
                return false;
            }
        }
        return true;
    }

    /**
     * Gets the registers of the player.
     *
     * @return The player's registers.
     */
    public String[] getRegisters() {
        return registers;
    }

    /**
     * Resets the player's registers to null.
     */
    public void resetRegisters() {
        this.registers = new String[5];
    }

    /**
     * Discards the player's hand and randomly places cards into the registers.
     *
     * @param deck        The deck to draw cards from.
     * @param discardPile The discard pile to add discarded cards to.
     */
    public void discardHandAndRandomlyPlace(List<String> deck, List<String> discardPile) {
        discardPile.addAll(deck);
        deck.clear();
        LOGGER.info("Player {} discarded hand.", ClientID);

        if (deck.isEmpty()) {
            deck.addAll(discardPile);
            discardPile.clear();
            Collections.shuffle(deck);
            LOGGER.info("Player {}'s discard pile shuffled into deck.", ClientID);
        }

        List<Integer> unfilledRegisters = new ArrayList<>();
        for (int i = 0; i < registers.length; i++) {
            if (registers[i] == null) {
                unfilledRegisters.add(i);
            }
        }

        Collections.shuffle(unfilledRegisters);
        for (int i = 0; i < unfilledRegisters.size() && !deck.isEmpty(); i++) {
            registers[unfilledRegisters.get(i)] = deck.remove(0);
        }
        LOGGER.info("Player {} randomly filled registers with cards.", ClientID);
    }

    /**
     * Gets the status of whether the starting point is set for the player.
     *
     * @return True if the starting point is set, false otherwise.
     */
    public boolean getStartingPointSet() {
        return startingPointSet;
    }


    /**
     * Sets the status of whether the starting point is set for the player.
     *
     * @param startingPointSet The status of the starting point.
     */
    public void setStartingPoint(boolean startingPointSet) {
        this.startingPointSet = startingPointSet;
    }

    public Boolean getReady(){
        return ready;
    }

    public void setReady(Boolean ready){
        this.ready = ready;
    }

    public void terminate() {
        if (terminated) {
            LOGGER.warn("Player {} is already terminated.", ClientID);
            return; // Avoid redundant termination
        }
        terminated = true;

        try {
            LOGGER.info("Terminating connection for Client {}", ClientID);

            // Remove this player from the connected players list
            synchronized (server.connectedPlayers) {
                if (server.connectedPlayers.remove(this)) {
                    LOGGER.info("Player {} removed from connectedPlayers list.", ClientID);

                    // Notify remaining players about the disconnection
                    server.send2all(new Message<>("ConnectionUpdate",
                            new ConnectionUpdateBody(ClientID, false, "remove")));
                } else {
                    LOGGER.warn("Player {} was not found in connectedPlayers list.", ClientID);
                }
            }

            // Close the player's socket
            if (socketServer != null && !socketServer.isClosed()) {
                socketServer.close();
            }

            // Notify the server about the disconnection
            server.handleDisconnection();
        } catch (IOException e) {
            LOGGER.error("Error while terminating connection for Client {}: {}", ClientID, e.getMessage());
        } finally {
            LOGGER.info("Player {} thread terminated.", ClientID);
        }
    }
    public void setStartingpoint(Position position) {
        this.startingpoint = position;
    }

    public Position getStartingpoint() {
        return startingpoint;
    }

    public boolean hasPlayedRegister(int registerIndex) {
        return registers[registerIndex] != null; // Check if the register contains a played card
    }
    public boolean getIsAi() {
        return isAi;
    }




}





