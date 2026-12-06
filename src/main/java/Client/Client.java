package Client;

import java.beans.PropertyChangeListener;
import java.beans.PropertyChangeSupport;
import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.io.PrintWriter;
import java.net.Socket;
import java.util.*;
import java.util.stream.Collectors;

import Game.*;
import Network.*;
import Server.GameServer;
import Server.PlayerHandler;
import com.google.gson.Gson;
import javafx.application.Platform;
import javafx.beans.property.*;
import javafx.collections.FXCollections;
import javafx.scene.control.Button;
import javafx.scene.control.TextField;


import javafx.scene.control.Tooltip;
import javafx.scene.image.ImageView;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

import javax.swing.*;


/**
 * Represents a client in the game that communicates with the server over a socket connection.
 * This class handles networking, game state, user interface bindings, and input/output processing.
 */
public class Client {
    private static final Logger LOGGER = LogManager.getLogger(Client.class);
    private final Socket clientSocket;
    private final BufferedReader serverReader;
    private final PrintWriter clientWriter;
    private StringProperty username;
    private StringProperty textFieldContent;
    private Gson gson;
    private int clientID;
    private Boolean isAi;
    private final String PROTOCOLVERSION = "Version 1.0";
    private PropertyChangeSupport support;
    private BooleanProperty ready;
    private ListProperty<UserData> connectedPlayers;//toDo implement this instead different ID, Robot & username
    private ObjectProperty<Player> currentPlayer;
    private IntegerProperty phase;
    private IntegerProperty winner; //toDo implement
    private ObjectProperty<List<Card>> betterhandcards; //toDo
    private ArrayList<StringProperty> handcards;
    private BooleanProperty timerRunning;
    private BooleanProperty figureConfirmed;
    private IntegerProperty timerValue;//if (timerRunning) {setTimerValue auf den noch verbleibenden Wert} toDO
    private BooleanProperty cardVisibility;
    private StringProperty figure;
    private ObjectProperty<LinkedList<List<List<Field>>>> map;
    private String mapname;
    private ViewModel viewModel;
    private ArrayList<StringProperty> chosenCards;
    private ArrayList<Position> startingPositions;
    private ArrayList<StringProperty> activeCards;
    private String myNextCard;
    private final Object lock = new Object();
    private Set<Integer> playersFinishedSelection = new HashSet<>();



    /**
     * Initializes the client and establishes a connection to the server.
     *
     * @throws IOException If there is an error while connecting to the server.
     */
    public Client() throws IOException {
        this.clientSocket = new Socket("localhost", 8080);
        this.serverReader = new BufferedReader(new InputStreamReader(clientSocket.getInputStream()));
        this.clientWriter = new PrintWriter(clientSocket.getOutputStream(), true);
        gson = GsonConfigurator.getConfiguredGson();

        initalize();
        bind();
        listener();
        startListening();

    }


    /**
     * Initializes all fields to their default values.
     */
    public void initalize() {
        this.connectedPlayers = new SimpleListProperty<>(FXCollections.observableArrayList());
        currentPlayer = new SimpleObjectProperty<>();
        phase = new SimpleIntegerProperty();
        this.support = new PropertyChangeSupport(this);
        textFieldContent = new SimpleStringProperty();
        figure = new SimpleStringProperty();
        winner = new SimpleIntegerProperty();
        currentPlayer = new SimpleObjectProperty<>();
        betterhandcards = new SimpleObjectProperty<>();
        timerRunning = new SimpleBooleanProperty();
        figureConfirmed = new SimpleBooleanProperty(false);
        timerValue = new SimpleIntegerProperty();
        map = new SimpleObjectProperty<>();
        username = new SimpleStringProperty();
        cardVisibility = new SimpleBooleanProperty(false);
        handcards = new ArrayList<>();
        viewModel = new ViewModel(this);
        ready = new SimpleBooleanProperty(false);
        chosenCards = new ArrayList<StringProperty>();
        startingPositions = new ArrayList<>();
        viewModel.disableCards();
        activeCards = new ArrayList<>();
    }


    /**
     * Binds actions to the UI elements.
     * This includes setting up event listeners for user interactions like ready button, chat input, and card selections.
     */
    public void bind() {


        viewModel.getView().getReadyButton().setOnAction(e ->
        {
            ready.set(!ready.get());
            if (ready.get()) {
                viewModel.getView().getReadyButton().textProperty().setValue("Not ready");
            } else {
                viewModel.getView().getReadyButton().textProperty().setValue("Ready");
            }
            try {
                send2Server(gson.toJson(new Message("SetStatus", new SetStatusBody(ready.get()))));
            } catch (IOException ex) {
                throw new RuntimeException(ex);
            }
        });
        viewModel.getView().getChatView().getSendButton().setOnAction(e ->
        {
            TextField messageInputField = viewModel.getView().getChatView().getMessageInputField();
            String message = messageInputField.getText();
            if (message != null && !message.isEmpty()) {
                messageInputField.clear();
                try {
                    sendChat(message);
                } catch (IOException ex) {
                    throw new RuntimeException(ex);
                }
            }
        });
    }


    /**
     * Sends the selected card information to the server.
     *
     * @param text The selected card text.
     */
    public void selectedCard(String text) {
        try {
            send2Server(gson.toJson(new Message("SelectedCard",
                    new SelectedCardBody(text, chosenCards.size()))));
        } catch (
                IOException e) {
            throw new RuntimeException(e);
        }
    }


    /**
     * Sends the card unselection information to the server.
     */
    public void cardUnselected() throws IOException {

        send2Server(gson.toJson(new Message("SelectedCard",
                new SelectedCardBody(null, chosenCards.size()))));

    }
    //toDo positon von text in register auslesen, dann CardSelected(Null,Position) an server senden


    /**
     * Sets up listeners for changes in properties such as username, figure, and starting point.
     */
    public void listener() {
        username.addListener((observable, oldValue, newValue) -> {
            LOGGER.info("Username updated: {}", newValue);
            ;//todo use it to display?
        });
        figure.addListener((observable, oldValue, newValue) -> {
            try {
                send2Server(gson.toJson(new Message("PlayerValues", new PlayerValuesBody(username.get(), Integer.parseInt(newValue)))));
            } catch (IOException e) {
                LOGGER.error("Failed to send PlayerValues to server: ", e);
                throw new RuntimeException(e);
            }
            LOGGER.info("Figure updated: {}", newValue);
        });
    }


    /**
     * Starts a listener thread that continuously listens for incoming messages from the server.
     */
    private void startListening() {
        Thread listenerThread = new Thread(() -> {
            try {
                String message;
                while ((message = serverReader.readLine()) != null) {
                    inputUsage(message);
                }
            } catch (IOException e) {
                LOGGER.error("Error while reading messages: {}", e.getMessage(), e);
            } catch (InterruptedException e) {
                LOGGER.error("Error with sleeping for timer", e);
            }
        }, "serverMessageListenerThreadClient");
        listenerThread.setDaemon(true); // Ensure thread stops when the application exits
        listenerThread.start();
    }


    /**
     * Sends a message to the server.
     *
     * @param message The message to send.
     * @throws IOException If an error occurs while sending the message.
     */
    public void send2Server(String message) throws IOException {
        clientWriter.println(message);
    }


    //todo call to the methods/ this is useless?
//    public String outputUsage(String input) throws IOException {
//        String userInput = input;
//        return userInput;
//    }


    /**
     * Processes the raw input from the server, routing it to the appropriate handler based on the message type.
     *
     * @param input The raw input message.
     * @throws IOException          If an error occurs while processing the input.
     * @throws InterruptedException If the thread is interrupted during execution.
     */
    public synchronized void inputUsage(String input) throws IOException, InterruptedException {
        synchronized (lock) {
            LOGGER.debug("Raw input: {}", input);
            Message<MessageBody> message = gson.fromJson(input, Message.class);
            switch (message.getMessageType()) {
                case "Alive":
                    send2Server(gson.toJson(new Message<MessageBody>("Alive", new AliveBody())));
                    break;
                case "HelloClient":
                    LOGGER.info("Received HelloClient");
                    send2Server(gson.toJson(new Message<MessageBody>("HelloServer",
                            new HelloServerBody(isAi, PROTOCOLVERSION))));
                    break;
                case "Welcome":
                    WelcomeBody welcomeBody = (WelcomeBody) message.getMessageBody();
                    setClientID(welcomeBody.getClientID());
                    LOGGER.info("Received Welcome");
                    break;
                case "PlayerAdded":
                    PlayerAddedBody playerAddedBody = (PlayerAddedBody) message.getMessageBody();
                    LOGGER.info("Player added: {}", playerAddedBody);

                    // Check if the player already exists
                    boolean clientExists = connectedPlayers.stream()
                            .anyMatch(user -> user.getId() == playerAddedBody.getClientID());

                    if (!clientExists) {
                        UserData newPlayer = new UserData(
                                playerAddedBody.getName(),
                                playerAddedBody.getFigure(),
                                playerAddedBody.getClientID()
                        );
                        connectedPlayers.get().add(newPlayer);

                        // Update the UI
                        Platform.runLater(() -> {
                            viewModel.getView().addPlayer(newPlayer);
                        });
                        LOGGER.info("Added player to connectedPlayers: {}", newPlayer);
                    }

                    // Set figure confirmed if the player is this client
                    if (getClientID() == playerAddedBody.getClientID()) {
                        figureConfirmed.set(true);
                    }
                    break;
                case "PlayerStatus":
                    PlayerStatusBody playerStatusBody = (PlayerStatusBody) message.getMessageBody();
                    LOGGER.info("Client {} is ready: {}", playerStatusBody.getClientID(), playerStatusBody.getReady());
                    if (playerStatusBody.getReady()) {
                        // When the player is ready, notify about that
                        viewModel.notify("Player " + playerStatusBody.getClientID() + " is ready. Please wait for others.");
                    } else {
                        // Notify if a player is not ready
                        viewModel.notify("Player " + playerStatusBody.getClientID() + " is not yet ready.");
                    }
                    break;
                case "SelectMap":
                    SelectMapBody selectMapBody = (SelectMapBody) message.getMessageBody();
                    LOGGER.info("Select a map: {}", selectMapBody.getAvailableMaps());
                    Platform.runLater(() -> viewModel.getView().setMap(selectMapBody.getAvailableMaps()));
                    break;
                case "MapSelected":
                    MapSelectedBody mapSelectedBody = (MapSelectedBody) message.getMessageBody();
                    LOGGER.info("Map selected: {}", mapSelectedBody.getMap());
                    viewModel.notify("MapSelected: " + mapSelectedBody.getMap());
                    mapname = mapSelectedBody.getMap();
                    break;
                case "GameStarted":
                    viewModel.notify("Game Started – Get ready for action!");
                    GameStartedBody gameStartedBody = (GameStartedBody) message.getMessageBody();

                    LOGGER.debug("GameStarted");

                    // Deserialize the game map

                    Platform.runLater(() -> {
                        viewModel.gameStarted();
                        map.set(gameStartedBody.getGameMap());
                        setStartinPointList();
                        viewModel.addEnergyMarkers(getEnergySpacesList());//add energy markers
                    });
                    // Iterate over the map and process fields
                    for (int i = 0; i < connectedPlayers.size(); i++) {
                        activeCards.add(new SimpleStringProperty());
                        viewModel.bindActiveCards();
                    }


                    break;
                case "ReceivedChat":
                    ReceivedChatBody receivedChatBody = (ReceivedChatBody) message.getMessageBody();
                    LOGGER.debug("Chat received: {}", receivedChatBody);

                    int senderID = receivedChatBody.getFrom();
                    //String senderName = getNameFromID(senderID);
                    Boolean isSelf = senderID == getClientID();
                    String senderName = isSelf ? "You" : getNameFromID(senderID);

                    if (receivedChatBody.isPrivate()) {
                        Platform.runLater(() -> {
                            viewModel.getView().getChatView().getMessageListView().getItems().add(
                                    "Private message from user " + senderName + receivedChatBody.getMessage());

                        });
                    } else {
                        Platform.runLater(() -> {
                        /*viewModel.getView().getChatView().getMessageListView().getItems().add(
                                "user " + senderName + ": " + receivedChatBody.getMessage());*/
                            viewModel.getView().getChatView().addMessageToChat(
                                    senderName,
                                    " :" + receivedChatBody.getMessage(),
                                    isSelf);
                        });
                        //viewModel.consoleOutput("user " + receivedChatBody.getFrom() + ": " + receivedChatBody.getMessage());
                    }
                    break;
                case "CardPlayed":
                    //todo display on GUI
                    CardPlayedBody cardPlayedBody = (CardPlayedBody) message.getMessageBody();
                    LOGGER.info("Client {} played: {}", cardPlayedBody.getClientID(), cardPlayedBody.getCard());
                    showCard(cardPlayedBody.getCard(), cardPlayedBody.getClientID());
                    Platform.runLater(() -> viewModel.notify("Client " + cardPlayedBody.getClientID() + " played: " + cardPlayedBody.getCard()));
                    break;
                case "Error":
                    ErrorBody errorBody = (ErrorBody) message.getMessageBody();
                    setTextFieldContent("Error received: " + errorBody.getError());
                    LOGGER.error("Error received: {}", errorBody.getError());
                    Platform.runLater(() -> viewModel.notify("Error received: " + errorBody.getError()));

                    // Handle the "Server is full" error and terminate without opening a window
                    if ("Server is full. Unable to join the game.".equals(errorBody.getError())) {
                        LOGGER.error("Server is full. Closing application.");
                        System.exit(0);  // Terminate the application silently
                    } else {
                        // Handle other errors
                        errorHandling(errorBody.getError());
                    }
                    break;

                case "Movement":
                    MovementBody movementBody = (MovementBody) message.getMessageBody();
                    LOGGER.info("Client {} moved to: ({}, {})", movementBody.getClientID(), movementBody.getX(), movementBody.getY());
                    Platform.runLater(() -> viewModel.getView().getMapView().moveRobot(movementBody.getClientID(), movementBody.getX(), movementBody.getY()));
                    getDatafromID(movementBody.getClientID()).setLocation(new Position(movementBody.getX(),movementBody.getY()));
                    break;
                case "PlayerTurning":
                    PlayerTurningBody turningBody = (PlayerTurningBody) message.getMessageBody();
                    LOGGER.info("Client {} turned: {}", turningBody.getClientID(), turningBody.getRotation());
                    viewModel.getView().getMapView().rotateRobot(turningBody.getClientID(), turningBody.getRotation());
                    break;
                case "Animation":
                    AnimationBody animationBody = (AnimationBody) message.getMessageBody();
                    LOGGER.info("Animation triggered: {}", animationBody.getAnimationType());
                    if(animationBody.getAnimationType().equals("Laser")){
//                        fireRobotLasers();
                    }
                    break;
                case "Reboot":
                    RebootBody rebootBody = (RebootBody) message.getMessageBody();
                    LOGGER.info("Reboot requested for Client: {}", rebootBody.getClientID());
                    Platform.runLater(() -> viewModel.getView().getMapView().rotateRobot(rebootBody.getClientID(), "top"));
                    if (clientID == rebootBody.getClientID()) {
                        Platform.runLater(() -> viewModel.rebootPopUp());
                    }
                    break;
                case "Energy":
                    EnergyBody energyBody = (EnergyBody) message.getMessageBody();
                    LOGGER.info("Energy update for Client: {}, New Energy: {}, Source: {}", energyBody.getClientID(), energyBody.getCount(), energyBody.getSource());
                    viewModel.getView().setEnergy(energyBody.getClientID(), energyBody.getCount());
                    viewModel.notify("Energy update for Client: " + energyBody.getClientID() + ", New Energy: " + energyBody.getCount() + ", Source: " + energyBody.getSource());

                    break;
                case "CheckPointReached":
                    CheckPointReachedBody checkPointBody = (CheckPointReachedBody) message.getMessageBody();
                    LOGGER.info("Client {} reached checkpoint: {}", checkPointBody.getClientID(), checkPointBody.getNumber());
                    viewModel.notify("Player " + checkPointBody.getClientID() + " has reached checkpoint " + checkPointBody.getNumber() + ". Keep going!");
                    break;
                case "GameFinished":
                    GameFinishedBody gameFinishedBody = (GameFinishedBody) message.getMessageBody();
                    Platform.runLater(() -> viewModel.getView().hasWon(getNameFromID(gameFinishedBody.getClientID())));    //toDo get name from this clientID
                    viewModel.notify(getNameFromID(gameFinishedBody.getClientID()) + " has won the game! Congratulations!");
                    LOGGER.info("Game finished! Winner: Client {}", gameFinishedBody.getClientID());
                    break;
                case "DrawDamage":
                    DrawDamageBody drawDamageBody = (DrawDamageBody) message.getMessageBody();
                    List<String> cards = drawDamageBody.getCards();
                    LOGGER.info("Server confirmed selected damage cards: {}", cards);
                    LOGGER.info("Client {} drew damage cards: {}", drawDamageBody.getClientID(), cards);
                    Platform.runLater(() -> viewModel.notify("Client " + drawDamageBody.getClientID() + " drew damage cards: " + cards));
                    break;
                case "PickDamage":
                    PickDamageBody pickDamageBody = (PickDamageBody) message.getMessageBody();
                    int count = pickDamageBody.getCount();
                    List<String> availablePiles = pickDamageBody.getAvailablePiles();
                    LOGGER.info("Client needs to pick {} damage cards from: {}", count, availablePiles);
                    Platform.runLater(() -> viewModel.selectDamagePopUp(availablePiles, count));
                    viewModel.notify("You need to pick " + count + " damage cards from the available piles.");
                    break;
                case "SelectedDamage":
                    SelectedDamageBody selectedDamageBody = (SelectedDamageBody) message.getMessageBody();
                    List<String> selectCards = selectedDamageBody.getCards();
                    LOGGER.info("Client selected damage cards: {}", selectCards);
                    Platform.runLater(() -> viewModel.notify("Client selected damage cards: " + selectCards));
                    break;
                case "ActivePhase":
                    //0 => Aufbauphase, 1 => Upgradephase, 2 => Programmierphase, 3 => Aktivierungsphase
                    ActivePhaseBody activePhaseBody = (ActivePhaseBody) message.getMessageBody();
                    int newPhase = activePhaseBody.getPhase();
                    phase.set(newPhase);
                    Platform.runLater(() -> viewModel.updateGamePhase(newPhase));
                    if (phase.get() == 2) {
                        cardVisibility.set(true);
                        Platform.runLater(() -> {
                            resetCards();
                            viewModel.notify("Now entering the Programming Phase.");

                        });

                } else if (phase.get() == 3) {
                    viewModel.getView().getCardView().getCardButtons().clear();
                }
                LOGGER.info("Game phase updated to: {}", newPhase);
                break;
            case "StartingPointTaken":
                //todo
                StartingPointTakenBody startingPointBody = (StartingPointTakenBody) message.getMessageBody();
                LOGGER.info("Starting point taken at ({}, {}) by Client {} facing {}",
                        startingPointBody.getX(),
                        startingPointBody.getY(),
                        startingPointBody.getClientID(),
                        startingPointBody.getDirection());
                getDatafromID(startingPointBody.getClientID()).setLocation(new Position(startingPointBody.getX(),startingPointBody.getY()));
                for (Button b : viewModel.getStartingPointButtons()) {
                    b.disableProperty().set(false);
                    b.visibleProperty().set(false);
                }
                viewModel.getView().getMapView().addRobot(getFigureFileName(
                                startingPointBody.getClientID()),
                        startingPointBody.getX(),
                        startingPointBody.getY(),
                        startingPointBody.getClientID(),
                        mapname);
                Platform.runLater(() -> viewModel.notify("Client " + startingPointBody.getClientID() + " took the starting point at (" + startingPointBody.getX() + ", " + startingPointBody.getY() + ")."));
                updatePlayerTooltip(startingPointBody.getClientID());
                break;
            case "YourCards":
                viewModel.disablePlayButton();
                Platform.runLater(() -> {
                    if (viewModel.getRebootPopup() != null) {
                        viewModel.getRebootPopup().close();
                    }
                    YourCardsBody yourCardsBody = (YourCardsBody) message.getMessageBody();
                    viewModel.createButtons();
                    LOGGER.debug("Hand cards are: {}", yourCardsBody.getCardsInHand());
                    for (int i = 0; i < yourCardsBody.getCardsInHand().size(); i++) {
                        handcards.get(i).set(yourCardsBody.getCardsInHand().get(i));
                    }
                    viewModel.refreshView();
                    viewModel.notify("You have your cards – It's time to strategize and play!");
                });
                break;


            case "NotYourCards":
                NotYourCardsBody notYourCardsBody = (NotYourCardsBody) message.getMessageBody();
                LOGGER.info("Client {} received {} cards.",
                        notYourCardsBody.getClientID(),
                        notYourCardsBody.getCardsInHand());
                break;
            case "TimerStarted":
                LOGGER.info("30-second timer started for programming phase.");
                Platform.runLater(() -> {
                    try {
                        // Notify all players that the timer has started
                        viewModel.notify("Timer started: You have 30 seconds to fill your registers.");

                        // Start the timer
                        viewModel.timerstarted();
                    } catch (InterruptedException e) {
                        throw new RuntimeException(e);
                    }
                });

                break;

                case "TimerEnded":
                    TimerEndedBody timerEndedBody = (TimerEndedBody) message.getMessageBody();
                    LOGGER.info("Timer ended. Players who didn't finish: {}", timerEndedBody.getClientIDs());

                    // Update playersFinishedSelection based on the received list of players who didn't finish
                    playersFinishedSelection.addAll(timerEndedBody.getClientIDs());

                    // Check if all players have finished their selection
                    if (playersFinishedSelection.size() == connectedPlayers.size()) {
                        Platform.runLater(() -> {
                            viewModel.notify("All players have finished filling their registers.");
                        });
                    } else {
                        Platform.runLater(() -> {
                            viewModel.notify("Timer ended. Players who didn't finish: " + timerEndedBody.getClientIDs());
                        });
                    }

                    // Disable unplayed and chosen cards
                    viewModel.disableUnplayedCards();
                    viewModel.disableChoosenCards();
                    break;
                case "ReplaceCard":
                    ReplaceCardBody replaceCardBody = (ReplaceCardBody) message.getMessageBody();
                    LOGGER.info("Register {} replaced with card {} for Client {}", replaceCardBody.getRegister(), replaceCardBody.getNewCard(), replaceCardBody.getClientID());
                    Platform.runLater(() -> viewModel.notify("Client " + replaceCardBody.getClientID() + " replaced register " + replaceCardBody.getRegister() + " with card " + replaceCardBody.getNewCard()));
                    break;
                case "CurrentCards":
                    CurrentCardsBody currentCardsBody = (CurrentCardsBody) message.getMessageBody();

                    if (currentCardsBody.getActiveCards().isEmpty()) {
                        viewModel.notify("No active cards currently.");
                    } else {
                        String notification = "Active cards played: ";

                        for (CurrentCardsBody.ActiveCard activeCard : currentCardsBody.getActiveCards()) {
                            if (activeCard.getClientID() == this.clientID) {
                                myNextCard = activeCard.getCard();
                            }
                            notification += "Player " + activeCard.getClientID() + " played: " + activeCard.getCard() + ". ";
                        }

                        viewModel.notify(notification);
                    }
                    break;

                case "CardsYouGotNow":
                    CardsYouGotNowBody cardsYouGotNowBody = (CardsYouGotNowBody) message.getMessageBody();
                    Platform.runLater(() -> {
                        viewModel.cardsYouGotNow(cardsYouGotNowBody.getCards());
                        viewModel.notify("Cards automatically placed: " + cardsYouGotNowBody.getCards());
                    });
                    LOGGER.info("Cards automatically placed: {}", cardsYouGotNowBody.getCards());
                    break;
                case "SelectionFinished":
                    SelectionFinishedBody selectionFinishedBody = (SelectionFinishedBody) message.getMessageBody();
                    LOGGER.info("Player {} has completed card selection.", selectionFinishedBody.getClientID());
                    break;


                case "CardSelected":
                    CardSelectedBody cardSelectedBody = (CardSelectedBody) message.getMessageBody();
                    viewModel.notify("Player " +
                            cardSelectedBody.getClientID() +
                            " updated register " + cardSelectedBody.getRegister() +
                            " with " + (cardSelectedBody.isFilled() ? "a card" : "no card"));
                    break;
                case "ShuffleCoding":
                    ShuffleCodingBody shuffleCodingBody = (ShuffleCodingBody) message.getMessageBody();
                    LOGGER.info("Player {}'s deck has been reshuffled.", shuffleCodingBody.getClientID());
                    Platform.runLater(() -> viewModel.notify("Player " + shuffleCodingBody.getClientID() + "'s deck has been reshuffled."));
                    break;
                case "CurrentPlayer":
                    CurrentPlayerBody currentPlayerBody = (CurrentPlayerBody) message.getMessageBody();
                    if (!(phase.get() == 2)) {
                        Platform.runLater(() -> viewModel.updateCurrentPlayer("Current Player: ID: " + currentPlayerBody.getClientID() + ", Name: " + getNameFromID(currentPlayerBody.getClientID())));
                    }
                    if (currentPlayerBody.getClientID() == clientID) {
                        viewModel.notify("It's your turn! Get ready to make your move.");
                        handleMyTurn();
                    } else {
                        // Notify the player if it's not their turn
                        viewModel.notify("Player " + currentPlayerBody.getClientID() + " is currently playing.");
                    }
                    LOGGER.info("Current active player: Client {}", currentPlayerBody.getClientID());
                    break;
                case "ConnectionUpdate":
                    ConnectionUpdateBody connectionUpdateBody = (ConnectionUpdateBody) message.getMessageBody();
                    int disconnectedPlayerID = connectionUpdateBody.getClientID();
                    boolean isConnected = connectionUpdateBody.isConnected();
                    String action = connectionUpdateBody.getAction();

                    // Only proceed if the player is not already removed
                    if ("remove".equals(action) && !isConnected) {
                        // Ensure Player 2 is not already removed
                        if (connectedPlayers.stream().anyMatch(player -> player.getId() == disconnectedPlayerID)) {
                            LOGGER.info("Player {} has disconnected.", disconnectedPlayerID);
                            // Remove the player from the local list
                            connectedPlayers.removeIf(player -> player.getId() == disconnectedPlayerID);
                            Platform.runLater(() -> {
                                viewModel.getView().getMapView().getChildren().remove(viewModel.getView().getMapView().getRobots().get(disconnectedPlayerID));
                                viewModel.getView().removePlayer(disconnectedPlayerID);
                                viewModel.notify("Player " + disconnectedPlayerID + " has disconnected.");
                            });


                            LOGGER.debug("Remaining players: {}", connectedPlayers.stream()
                                    .map(UserData::getId)
                                    .collect(Collectors.toList()));
                        } else {
                            LOGGER.warn("Player {} has already been removed, ignoring the disconnection.", disconnectedPlayerID);
                        }
                    }
                    break;


                default:
                    LOGGER.warn("Unhandled message type: {}", message.getMessageType());
                    break;
            }
        }
    }




    public void handleMyTurn() {
        if (phase.get() == 0) {
            Platform.runLater(() -> viewModel.startingPointPopup(startingPositions));
        } else if (phase.get() == 3) {
            viewModel.enablePlayButton();
        }
    }

    /**
     * Resets the selected cards and refreshes the UI.
     */
    public String getFigureFileName(int id) {
        int robo = 0;
        for (UserData data : connectedPlayers.get()) {
            if (data.getId() == id) {
                robo = data.getFigure();
            }
        }

        switch (robo) {
            case 0:
                return "Doom_Blitzcrank";
            case 1:
                return "Blitzcrank";
            case 2:
                return "Battleboss";
            case 3:
                return "iBlitzcrank";
            case 4:
                return "SuitedUp";
            case 5:
                return "Piltover";
            default:
                return "Blitzcrank";
        }
    }


    public void resetCards() {
        chosenCards.clear();
        viewModel.resetCards();
    }


    /**
     * Sets the client ID for the current client.
     *
     * @param clientID the client ID to set
     */
    private void setClientID(int clientID) {
        this.clientID = clientID;
    }


    /**
     * Sends player values (e.g., selected figure) to the server.
     *
     * @param figure the figure selected by the player
     * @throws IOException if an I/O error occurs during communication with the server
     */
    public void sendPlayerValues(String figure) throws IOException {
        LOGGER.debug("Value arrived to sendPlayerValues method");
        setFigure(figure);
        send2Server(gson.toJson(new Message("PlayerValues", new PlayerValuesBody(username.get(),
                Integer.valueOf(figure)))));
    }


    /**
     * Reads a line of data from the server.
     *
     * @return the line read from the server
     * @throws IOException if an I/O error occurs during reading
     */
    public String readFromServer() throws IOException {
        return serverReader.readLine();
    }


    /**
     * Closes the client socket and related streams.
     *
     * @throws IOException if an I/O error occurs during closing
     */
    public void close() throws IOException {
        clientSocket.close();
        serverReader.close();
        clientWriter.close();
    }


    /**
     * Sends a reboot direction to the server.
     *
     * @param direction the direction for the reboot
     * @throws IOException if an I/O error occurs during communication with the server
     */
    public void sendRebootDirection(String direction) throws IOException {
        send2Server(gson.toJson(new Message("RebootDirection", new RebootDirectionBody(direction))));
    }


    /**
     * Sends selected damage to the server.
     *
     * @param l the list of selected damages
     * @throws IOException if an I/O error occurs during communication with the server
     */
    public void sendSelectedDamage(List<String> l) throws IOException {
        send2Server(gson.toJson(new Message("SelectedDamage", new SelectedDamageBody(l))));
    }


    /**
     * Retrieves the name associated with the given client ID.
     *
     * @param id the client ID
     * @return the name associated with the ID (currently returns a placeholder string)
     */
    public String getNameFromID(int id) {
        for (UserData user : connectedPlayers) {
            if (user.getId() == id) {
                return user.getName();
            }
        }
        return String.valueOf(id);
    }

    public ArrayList<Integer> getIdFromName(String name) {
        ArrayList<Integer> recipient = new ArrayList<>();
        for (UserData user : connectedPlayers) {
            if (user.getName().equalsIgnoreCase(name)) {

                recipient.add(user.getId());
            }
        }
        return recipient;
    }

    public void updatePlayerTooltip(int id){
        String playerName = getNameFromID(id);
        ImageView robotView = viewModel.getView().getMapView().getRobots().get(id);

        if (robotView != null) {
            Tooltip playerNameTooltip = new Tooltip("Player: " + playerName);
            playerNameTooltip.getStyleClass().add("tooltip");
            Tooltip.install(robotView, playerNameTooltip);
        }
    }


    /**
     * Gets the current client ID.
     *
     * @return the current client ID
     */
    public int getClientID() {
        return clientID;
    }


    /**
     * Sends the selected map result to the server.
     *
     * @param result the map selection result
     * @throws IOException if an I/O error occurs during communication with the server
     */
    public void selectMap(String result) throws IOException {

        send2Server(gson.toJson(new Message<MessageBody>("MapSelected", new MapSelectedBody(result))));
    }


    /**
     * Sends a chat message to the server. Handles private messages if the message starts with '@'.
     *
     * @param message the chat message to send
     * @throws IOException if an I/O error occurs during communication with the server
     */
    public void sendChat(String message) throws IOException {
        //todo add proper error handling
        ArrayList<Integer> recipient = new ArrayList<>();
        if (message.charAt(0) == '@') {
            LOGGER.debug("Handling privatemessage");
            int colonindex = message.indexOf(':');
            if (!(colonindex == -1)) {
                for (UserData user : connectedPlayers) {
                    if (Objects.equals(user.getName(), message.substring(1, colonindex))) {
                        recipient = getIdFromName(user.getName());
                    }
                }
            } else {
                LOGGER.error("Wrong format. Use '@Username: message'");
            }
            if (!recipient.isEmpty()) {
                for (Integer integer : recipient) {
                    SendChatBody sendChatBody = new SendChatBody(message, integer);
                    send2Server(gson.toJson(new Message<MessageBody>("SendChat", sendChatBody)));
                }
                LOGGER.info("Private chat message sent to user(s): {}", recipient);
            } else {
                LOGGER.warn("Couldn't find username");
                LOGGER.info("Public chat message sent: {}", message);
            }
        } else {
            SendChatBody sendChatBody = new SendChatBody(message, -1);
            send2Server(gson.toJson(new Message<MessageBody>("SendChat", sendChatBody)));
        }

        ;

    }


//    public static void main(String[] args) {
//
//        try {
//            Client c = new Client();
//            ViewModel vm = new ViewModel(c);
//            View v = new View(vm);
//        } catch (IOException e) {
//            e.printStackTrace();
//            System.out.println("Debug: Alarm");
//        }
//    }


    /**
     * Adds a property change listener to observe changes.
     *
     * @param listener the listener to add
     */
    public void addPropertyChangeListener(PropertyChangeListener listener) {
        support.addPropertyChangeListener(listener);
    }

    /**
     * Removes a property change listener.
     *
     * @param listener the listener to remove
     */
    public void removePropertyChangeListener(PropertyChangeListener listener) {
        support.removePropertyChangeListener(listener);
    }

    /**
     * Sets the readiness status of the player. Called when a button is pressed.
     *
     * @param x the readiness status to set
     * @throws IOException if an I/O error occurs during communication with the server
     */
    public void setReady(Boolean x) throws IOException {
        ready.set(x);
        send2Server(gson.toJson(new Message("SetStatus", new SetStatusBody(ready.get()))));
    }


    /**
     * Sends a request to play a card to the server.
     *
     * @param card the card to play
     * @throws IOException if an I/O error occurs during communication with the server
     */
    public void playCard(String card) throws IOException {
        send2Server(gson.toJson(new Message<MessageBody>("PlayCard", new PlayCardBody(card))));
    }


    /**
     * Gets the content of the text field as a StringProperty.
     *
     * @return the text field content property
     */
    public StringProperty getTextFieldContentProperty() {
        return textFieldContent;
    }


    /**
     * Gets the content of the text field as a String.
     *
     * @return the text field content
     */
    public String getTextFieldContent() {
        return textFieldContent.get();
    }


    /**
     * Sets the content of the text field.
     *
     * @param s the content to set
     */
    public void setTextFieldContent(String s) {
        textFieldContent.set(s);
    }


    /**
     * Gets the current player.
     *
     * @return the current player
     */
    public Player getcurrentPlayer() {
        return currentPlayer.get();
    }

    /**
     * Gets the property for the current player.
     *
     * @return the property for the current player
     */
    public ObjectProperty<Player> currentPlayerProperty() {
        return currentPlayer;
    }


    /**
     * Sets the current player.
     *
     * @param p the player to set as the current player
     */
    public void setCurrentPlayer(Player p) {
        currentPlayer.set(p);
    }


    /**
     * Gets the property for connected players.
     *
     * @return the property for the connected players
     */
    public ListProperty<UserData> connectedPlayersProperty() {
        return connectedPlayers;
    }


    /**
     * Gets the list of connected players.
     *
     * @return the list of connected players
     */
    public List<UserData> getConnectedPlayers() {
        return connectedPlayers.get();
    }


    /**
     * Retrieves player data based on the player ID.
     *
     * @param id the player ID
     * @return the player data (currently returns null as it needs to be implemented)
     */
    public UserData getPlayerdata(int id) {
        return null;
        //toDo select the playerdata of the correct id
    }

    /**
     * Gets the property for the game phase.
     *
     * @return the property for the game phase
     */
    public IntegerProperty getPhaseProperty() {
        return phase;
    }


    /**
     * Sets the username for the current player.
     *
     * @param username the username to set
     */
    public void setUsername(String username) {
        this.username.set(username);
    }


    /**
     * Gets the username of the current player.
     *
     * @return the username of the current player
     */
    public String getUsername() {
        return username.get();
    }


    /**
     * Gets the property for the username.
     *
     * @return the property for the username
     */
    public StringProperty usernameProperty() {
        return username;
    }


    /**
     * for every player, call fireRobotLaser(figure) in viewmodel
     */
    public void fireRobotLasers(){
        for(UserData user : connectedPlayers){
           viewModel.fireRobotLaser(user.getFigure(),user.getLocation());
        }
    }



    /**
     * Handles various error conditions and provides feedback to the user.
     *
     * @param error the error message to handle
     * @throws IOException if an I/O error occurs during communication with the server
     */
    public void errorHandling(String error) throws IOException {
        switch (error) {
            case "Figure already taken":
                //todo remove hard coding with proper retry
                LOGGER.warn("Error: {}", error);
                List<Integer> takenFigure = new LinkedList<>();
                LOGGER.debug("connected Players: {}",connectedPlayers);
                for (UserData connectedPlayer : connectedPlayers) {
                    LOGGER.debug("connected Player: {}, figure: {}",connectedPlayer,connectedPlayer.getFigure());
                    takenFigure.add(connectedPlayer.getFigure());
                }
                LOGGER.debug("List of taken figures: {}",takenFigure);

                LOGGER.info("Final takenFigure list before passing to UI: {}", takenFigure);
                Platform.runLater(() -> viewModel.getView().figurePopup("Figure already taken!",takenFigure));

                break;
            case "Starting point is invalid or already taken.":
                LOGGER.warn("Error: {}", error);
                viewModel.notify(error);

                break;

            case "Again as first card":
                LOGGER.warn("Error: {}", error);
                Platform.runLater(() -> {
                    viewModel.notify("Again was the first card, doing nothing");
                });

            default:
                //todo print in chat field

                LOGGER.error("Unhandled error: {}", error);
                LOGGER.error("Please try again!");
        }
    }


    /**
     * Gets the current winner.
     *
     * @return the current winner
     */
    public Integer getWinner() {
        return winner.get();
    }


    /**
     * Sets the current winner.
     *
     * @param winner the winner to set
     */
    public void setWinner(int winner) {
        this.winner.set(winner);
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
     * Gets the selected figure for the player.
     *
     * @return the selected figure
     */
    public String getFigure() {
        return figure.get();
    }


    /**
     * Sets the selected figure for the player.
     *
     * @param figure the figure to set
     * @throws IOException if an I/O error occurs during communication with the server
     */
    public void setFigure(String figure) throws IOException {
        LOGGER.info("Selected figure: {}", figure);
        this.figure.set(figure);
    }


    /**
     * Gets the property for the selected figure.
     *
     * @return the property for the selected figure
     */
    public StringProperty getFigureProperty() {
        return figure;
    }


    /**
     * Checks if a given list contains a specific string.
     *
     * @param list   the list of StringProperty objects
     * @param string the string to check for
     * @return true if the list contains the string, false otherwise
     */
    public Boolean listContainsString(List<StringProperty> list, String string) {
        for (StringProperty sp : list) {
            if (sp.get().equals(string)) {
                return true;
            }
        }
        return false;
    }


    /**
     * Finds the index of a specific string in a list of StringProperty objects.
     *
     * @param list the list of StringProperty objects
     * @param x    the string to find
     * @return the index of the string, or -1 if not found
     */
    public int findStringPropertyIndex(List<StringProperty> list, String x) {
        for (int i = 0; i < list.size(); i++) {
            if (list.get(i).get().equals(x)) {
                return i; // Index zurückgeben, wenn der String gefunden wird
            }
        }
        return -1; // Rückgabe von -1, falls der String nicht gefunden wird
    }


    /**
     * Returns the list of better hand cards.
     *
     * @return List of better hand cards.
     */
    public List<Card> getBetterhandcards() {
        return betterhandcards.get();
    }


    /**
     * Sets the list of better hand cards.
     *
     * @param betterhandcards List of better hand cards.
     */
    public void setBetterhandcards(List<Card> betterhandcards) {
        this.betterhandcards.set(betterhandcards);
    }


    /**
     * Returns the property of the better hand cards list.
     *
     * @return ObjectProperty representing the list of better hand cards.
     */
    public ObjectProperty<List<Card>> handcardProperty() {
        return betterhandcards;
    }


    /**
     * Returns the current game phase.
     *
     * @return The current game phase.
     */
    public int getPhase() {
        return phase.get();
    }


    /**
     * Adds a card to the register.
     *
     * @param c The card to be added to the register.
     */
    public void addRegistercards(Card c) {
        //toDO
    }


    /**
     * Checks if a card is in the register.
     *
     * @param c The card to check.
     * @return True if the card is in the register, otherwise false.
     */
    public Boolean inRegister(Card c) {
        return false; //toDO
    }


    /**
     * Removes a card from the register.
     *
     * @param c The card to be removed from the register.
     */
    public void removeFromRegister(Card c) {
        //toDO
    }


    /**
     * Displays the card and the player who played it.
     *
     * @param card  The cardname to be displayed.
     * @param id The player ID who played the card.
     */
    public void showCard(String card, int id) {
       Platform.runLater(()-> viewModel.getView().getGamePhaseLabel().textProperty().set("Activation Phase: Card managed: " + card + " played by Player " + id));
    }


    /**
     * Sets the list of starting points on the map.
     * This method iterates through the map and identifies the fields marked as "StartPoint".
     */
    public void setStartinPointList() {
        for (int x = 0; x < map.get().size(); x++) {
            for (int y = 0; y < map.get().get(x).size(); y++) {
                List<Field> fieldsAtPosition = map.get().get(x).get(y);
                for (Field field : fieldsAtPosition) {
                    if ("StartPoint".equals(field.getType())) {
                        startingPositions.add(new Position(x, y));
                        LOGGER.debug("Added starting position: {}", new Position(x, y));
                    }
                }
            }
        }
        LOGGER.info("Starting positions set: {}", startingPositions);
    }

    public List<Position> getEnergySpacesList() {
        List<Position> energySpacesList = new ArrayList<>();
        for (int x = 0; x < map.get().size(); x++) {
            for (int y = 0; y < map.get().get(x).size(); y++) {
                List<Field> fieldsAtPosition = map.get().get(x).get(y);
                for (Field field : fieldsAtPosition) {
                    if ("EnergySpace".equals(field.getType())) {
                        energySpacesList.add(new Position(x, y));
                        LOGGER.debug("Added energy space: {}", new Position(x, y));
                    }
                }
            }
        }return energySpacesList;
    }



    /**
     * Finds and returns the position of the reboot point on the map.
     *
     * @return The position of the reboot point, or null if not found.
     */
    public Position findReboot() {
        for (int x = 0; x < map.get().size(); x++) {
            for (int y = 0; y < map.get().get(x).size(); y++) {
                List<Field> fieldsAtPosition = map.get().get(x).get(y);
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
     * Returns the property of the timer running status.
     *
     * @return BooleanProperty representing the running status of the timer.
     */
    public BooleanProperty timerRunningProperty() {
        return timerRunning;
    }


    /**
     * Returns whether the timer is running.
     *
     * @return True if the timer is running, otherwise false.
     */
    public Boolean getTimerRunning() {
        return timerRunning.get();
    }


    /**
     * Sets the timer running status.
     *
     * @param timerRunning The running status of the timer.
     */
    public void setTimerRunning(boolean timerRunning) {
        this.timerRunning.set(timerRunning);
    }


    /**
     * Returns the property of the timer value.
     *
     * @return IntegerProperty representing the current value of the timer.
     */
    public IntegerProperty timerValueProperty() {
        return timerValue;
    }


    /**
     * Returns the current value of the timer.
     *
     * @return The current value of the timer.
     */
    public Integer getTimerValue() {
        return timerValue.get();
    }


    /**
     * Sets the timer value.
     *
     * @param timerValue The value to set the timer to.
     */
    public void setTimerValue(int timerValue) {
        this.timerValue.set(timerValue);
    }


    /**
     * Returns the property of the figure confirmation status.
     *
     * @return BooleanProperty representing whether the figure is confirmed.
     */
    public BooleanProperty figureConfirmedProperty() {
        return figureConfirmed;
    }


    /**
     * Returns whether the figure is confirmed.
     *
     * @return True if the figure is confirmed, otherwise false.
     */
    public Boolean ConfirmedProperty() {
        return figureConfirmed.get();
    }


    /**
     * Sets the figure confirmation status.
     *
     * @param figureConfirmed The confirmation status of the figure.
     */
    public void setFigureConfirmed(boolean figureConfirmed) {
        this.figureConfirmed.set(figureConfirmed);
    }


    /**
     * Returns the property of the text field content.
     *
     * @return Property representing the content of the text field.
     */
    public Property<String> TextFieldContentProperty() {
        return textFieldContent;
    }


    /**
     * Returns the property of the map.
     *
     * @return ObjectProperty representing the map structure.
     */
    public ObjectProperty<LinkedList<List<List<Field>>>> mapProperty() {
        return map;
    }


    /**
     * Returns the current map.
     *
     * @return The current map as a linked list of lists of fields.
     */
    public LinkedList<List<List<Field>>> getMap() {
        return map.get();
    }


    /**
     * Returns the list of starting positions.
     *
     * @return ArrayList containing starting positions.
     */
    public ArrayList<Position> getStartingPositions() {
        return startingPositions;
    }


    /**
     * Returns the figure property.
     *
     * @return StringProperty representing the current figure.
     */
    public StringProperty figureProperty() {
        return figure;
    }


    /**
     * Prints a debug message to the console.
     *
     * @param s The message to print.
     */
    public void debugprint(String s) {
        LOGGER.debug("Debug from afar: {} ", s);
    }


    /**
     * Sends the selected starting point to the server.
     *
     * @param startingPoint The starting point to be sent.
     */
    public void sendStartingpoint(Position startingPoint) {
        try {
            try {
                send2Server(gson.toJson(new Message("SetStartingPoint", new SetStartingPointBody(
                        startingPoint.getX(),
                        startingPoint.getY()))));
            } catch (NumberFormatException e) {
                errorHandling("Starting point is invalid or already taken.");
            }

        } catch (IOException e) {
            throw new RuntimeException(e);
        }
    }


    /**
     * Returns the list of chosen cards.
     *
     * @return ArrayList of chosen cards.
     */
    public ArrayList<StringProperty> getChosenCards() {
        return chosenCards;
    }


    /**
     * Returns the list of active cards.
     *
     * @return ArrayList of active cards.
     */
    public ArrayList<StringProperty> getActiveCardsCards() {
        return activeCards;
    }


    /**
     * Returns the property of card visibility.
     *
     * @return BooleanProperty representing the visibility status of cards.
     */
    public BooleanProperty cardVisibilityProperty() {
        return cardVisibility;
    }


    /**
     * Sends the play card action to the server.
     *
     * @throws IOException If an I/O error occurs while sending the play card action.
     */
    public void sendPlayCard() throws IOException {
        send2Server(gson.toJson(new Message("PlayCard", new PlayCardBody(myNextCard))));
        myNextCard = null;
        viewModel.disablePlayButton();
    }

    public ArrayList<StringProperty> getHandcards() {
        return handcards;
    }
    public UserData getDatafromID(int clientID){
        for(UserData data : connectedPlayers){
            if(data.getId()==clientID){
                return data;
            }
        }
        return null;
    }


}
