package Client;

import Game.Field;
import Game.Player;
import Game.Position;
import Network.*;
import Server.GameServer;
import com.google.gson.Gson;
import javafx.application.Platform;
import javafx.beans.property.*;
import javafx.collections.FXCollections;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

import java.beans.PropertyChangeListener;
import java.beans.PropertyChangeSupport;
import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.io.PrintWriter;
import java.net.Socket;
import java.util.*;

/**
 * The {@code Client_Ai} class represents the AI-controlled client that interacts with the server
 * for a multiplayer game. It listens for messages from the server, processes them, and sends
 * appropriate responses. The AI makes automated decisions based on the game state and performs
 * actions such as selecting cards, moving, playing cards, etc.
 */
public class Client_Ai {
    private static final Logger LOGGER = LogManager.getLogger(Client_Ai.class);
    private final Socket clientSocket;
    private final BufferedReader serverReader;
    private final PrintWriter clientWriter;
    private String username = "AI";
    //private StringProperty textFieldContent;
    private Gson gson;
    private int ClientID;
    private final String ESC = "#";
    private Boolean isAi = true;
    private final String PROTOCOLVERSION = "Version 1.0";
    private String userInput;
    private PropertyChangeSupport support;
    private Boolean ready = true;
    private ListProperty<UserData> connectedPlayers;//toDo implement this instead different ID, Robot & username
    // (wsl. brauchen wir hier trzdm die ID, um zu wissen wer wir selber sind)
    private GameState gameState;//toDo initalize at GameStart (correct playernumber needed)
    private ObjectProperty<Player> currentPlayer;
    private IntegerProperty phase;
    public LinkedList<List<List<Field>>> map;
    private ArrayList<Position> startingPositions;
    private String currentCard = "";
    private int currentCardIndex = 0;
    private int startingposition = 0;
    private int figure = 0;
    private ArrayList<String> selectedCards;

    /**
     * Constructs a new {@code Client_Ai} object, establishing a connection to the server and
     * initializing necessary variables.
     *
     * @param username the username for the AI client.
     * @throws IOException if an I/O error occurs during connection setup.
     */
    public Client_Ai(String username) throws IOException {
        this.clientSocket = new Socket("localhost", 8080);
        this.serverReader = new BufferedReader(new InputStreamReader(clientSocket.getInputStream()));
        this.clientWriter = new PrintWriter(clientSocket.getOutputStream(), true);
        this.username = username;
        this.connectedPlayers = new SimpleListProperty<>(FXCollections.observableArrayList());
        currentPlayer = new SimpleObjectProperty<>();
        phase = new SimpleIntegerProperty();
        //this.chatRoomGUI = chatRoomGUI;
        gson = GsonConfigurator.getConfiguredGson();
        //this.support = new PropertyChangeSupport(this);
        //textFieldContent=new SimpleStringProperty();
        //viewModel = new ViewModel(this);
        startingPositions = new ArrayList<>();
        selectedCards = new ArrayList<>();

    }

    public void run() {
        Thread runner = new Thread(this::startListening);
        runner.start();
    }

    /**
     * Starts listening for incoming messages from the server in a separate thread.
     */
    private void startListening() {
        LOGGER.info("Listener thread started.");
        try {
            String message;
            while ((message = serverReader.readLine()) != null) {
                inputUsage(message);
            }
        } catch (IOException e) {
            LOGGER.error("Error while reading messages: {}", e.getMessage(), e);
        }

    }

    /**
     * The main method starts the AI client and listens for server messages.
     *
     * @param args command line arguments (unused).
     * @throws IOException if an I/O error occurs during the execution.
     */
    public static void main(String[] args) throws IOException {
        Client_Ai AI = new Client_Ai("AI");
        while (true) {

        }


    }
/*
    public void onMessageReceived(String message) {
        try {
            System.out.println("Raw input: " + message);
            Message parsedMessage = gson.fromJson(message, Message.class);
            System.out.println("Parsed message type: " + parsedMessage.getMessageType());

            switch (parsedMessage.getMessageType()) {
                case "ActivePhase":
                    ActivePhaseBody activePhaseBody = (ActivePhaseBody) parsedMessage.getMessageBody();
                    phase.set(activePhaseBody.getPhase());
                    chatRoomGUI.displayMessage("Game phase updated to: " + activePhaseBody.getPhase());
                    break;

                case "CurrentPlayer":
                    CurrentPlayerBody currentPlayerBody = (CurrentPlayerBody) parsedMessage.getMessageBody();
                    chatRoomGUI.displayMessage("Current active player: Client " + currentPlayerBody.getClientID());
                    break;

                case "StartingPointTaken":
                    StartingPointTakenBody startingPointBody = (StartingPointTakenBody) parsedMessage.getMessageBody();
                    chatRoomGUI.displayMessage("Starting point taken at (" +
                            startingPointBody.getX() + ", " +
                            startingPointBody.getY() + ") by Client " +
                            startingPointBody.getClientID() +
                            " facing " + startingPointBody.getDirection());
                    break;

                case "YourCards":
                    YourCardsBody yourCardsBody = (YourCardsBody) parsedMessage.getMessageBody();
                    chatRoomGUI.displayMessage("Your cards: " + yourCardsBody.getCardsInHand());
                    break;

                case "NotYourCards":
                    NotYourCardsBody notYourCardsBody = (NotYourCardsBody) parsedMessage.getMessageBody();
                    chatRoomGUI.displayMessage("Client " +
                            notYourCardsBody.getClientID() +
                            " received " + notYourCardsBody.getCardsInHand() + " cards.");
                    break;

                case "TimerStarted":
                    chatRoomGUI.displayMessage("30-second timer started for programming phase.");
                    break;

                case "TimerEnded":
                    TimerEndedBody timerEndedBody = (TimerEndedBody) parsedMessage.getMessageBody();
                    chatRoomGUI.displayMessage("Timer ended. Players who didn't finish: " +
                            timerEndedBody.getClientIDs());
                    break;

                case "ReplaceCard":
                    ReplaceCardBody replaceCardBody = (ReplaceCardBody) parsedMessage.getMessageBody();
                    chatRoomGUI.displayMessage("Register " +
                            replaceCardBody.getRegister() +
                            " replaced with card " +
                            replaceCardBody.getNewCard() +
                            " for Client " + replaceCardBody.getClientID());
                    break;

                case "CurrentCards":
                    CurrentCardsBody currentCardsBody = (CurrentCardsBody) parsedMessage.getMessageBody();
                    chatRoomGUI.displayMessage("Current active cards: " + currentCardsBody.getActiveCards());
                    break;

                case "CardsYouGotNow":
                    CardsYouGotNowBody cardsYouGotNowBody = (CardsYouGotNowBody) parsedMessage.getMessageBody();
                    chatRoomGUI.displayMessage("Cards automatically placed: " + cardsYouGotNowBody.getCards());
                    break;

                case "SelectionFinished":
                    SelectionFinishedBody selectionFinishedBody = (SelectionFinishedBody) parsedMessage.getMessageBody();
                    chatRoomGUI.displayMessage("Player " + selectionFinishedBody.getClientID() + " has completed card selection.");
                    break;

                case "CardSelected":
                    CardSelectedBody cardSelectedBody = (CardSelectedBody) parsedMessage.getMessageBody();
                    chatRoomGUI.displayMessage("Player " +
                            cardSelectedBody.getClientID() +
                            " updated register " + cardSelectedBody.getRegister() +
                            " with " + (cardSelectedBody.isFilled() ? "a card" : "no card"));
                    break;

                case "ShuffleCoding":
                    ShuffleCodingBody shuffleCodingBody = (ShuffleCodingBody) parsedMessage.getMessageBody();
                    chatRoomGUI.displayMessage("Player " + shuffleCodingBody.getClientID() + "'s deck has been reshuffled.");
                    break;

                default:
                    System.out.println("Unhandled message type: " + parsedMessage.getMessageType());
                    break;
            }
        } catch (Exception e) {
            System.err.println("Error processing message: " + e.getMessage());
        }
    }
*/


    /**
     * Sends a message to the server.
     *
     * @param message the message to be sent.
     * @throws IOException if an I/O error occurs while sending the message.
     */
    public void send2Server(String message) throws IOException {
        clientWriter.println(message);
        LOGGER.info(message);
    }


    //todo call to the methods/ this is useless?
    public String outputUsage(String input) throws IOException {
        String userInput = input;
        return userInput;
    }


    /**
     * Processes the input message received from the server.
     *
     * @param input the raw message from the server.
     * @throws IOException if an I/O error occurs during processing.
     */
    public void inputUsage(String input) throws IOException {
        LOGGER.debug("Raw input: {}", input);
        Message<MessageBody> message = gson.fromJson(input, Message.class);
        LOGGER.debug("Parsed message type: {}", message.getMessageType());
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
                //todo display on GUI
                LOGGER.info("Received Welcome");
                setClientID(message);
                //String name = selectName();
                //int figure = selectFigure();
                send2Server(gson.toJson(new Message<MessageBody>("PlayerValues", new PlayerValuesBody(username, figure))));
                send2Server(gson.toJson(new Message<MessageBody>("SetStatus", new SetStatusBody(ready))));
                break;
            case "PlayerAdded":
                //todo display on GUI
                PlayerAddedBody playerAddedBody = (PlayerAddedBody) message.getMessageBody();
                LOGGER.info("New Player {} joined with figure {}", playerAddedBody.getName(), playerAddedBody.getFigure());
                //setTextFieldContent("New Player " + playerAddedBody.getName() + " joined with figure " + playerAddedBody.getFigure());
                break;
            case "PlayerStatus":
                //todo display on GUI
                PlayerStatusBody playerStatusBody = (PlayerStatusBody) message.getMessageBody();
                LOGGER.info("Player {} is ready: {}", playerStatusBody.getClientID(), playerStatusBody.getReady());
                break;
//            case "SelectMap":
//                //todo display on GUI
//                SelectMapBody selectMapBody = (SelectMapBody) message.getMessageBody();
//                LOGGER.info("Select a map: {}", selectMapBody.getAvailableMaps());
//                selectMap();
//                break;
            case "MapSelected":
                //todo display on GUI
                MapSelectedBody mapSelectedBody = (MapSelectedBody) message.getMessageBody();
                LOGGER.info("Map selected: {}", mapSelectedBody.getMap());
                break;
            case "GameStarted":
                //todo display on GUI
                GameStartedBody gameStartedBody = (GameStartedBody) message.getMessageBody();
                LinkedList<List<List<Field>>> map = gameStartedBody.getGameMap();
                setMap(map);
                setStartinPointList();
                LOGGER.info("Game started with map: {}", gameStartedBody);
                break;
            case "ReceivedChat":
                //todo display on GUI
                ReceivedChatBody receivedChatBody = (ReceivedChatBody) message.getMessageBody();
                LOGGER.debug("Chat received: {}", receivedChatBody);
                if (receivedChatBody.isPrivate()) {
                    LOGGER.info("Private message from user {}: {}", receivedChatBody.getFrom(), receivedChatBody.getMessage());
                } else {
                    LOGGER.info("Public message from user {}: {}", receivedChatBody.getFrom(), receivedChatBody.getMessage());
                    //toDO
                }
                break;
            case "CardPlayed":
                //todo display on GUI
                CardPlayedBody cardPlayedBody = (CardPlayedBody) message.getMessageBody();
                LOGGER.info("Player {} played: {}", cardPlayedBody.getClientID(), cardPlayedBody.getCard());
                break;
            case "Error":
                //todo display on GUI
                ErrorBody errorBody = (ErrorBody) message.getMessageBody();
                LOGGER.error("Error received: {}", errorBody.getError());
                errorHandling(errorBody.getError());
                break;
            case "Movement":
                MovementBody movementBody = (MovementBody) message.getMessageBody();
                LOGGER.info("Player {} moved to: ({}, {})", movementBody.getClientID(), movementBody.getX(), movementBody.getY());
                break;
            case "PlayerTurning":
                PlayerTurningBody turningBody = (PlayerTurningBody) message.getMessageBody();
                LOGGER.info("Player {} turned: {}", turningBody.getClientID(), turningBody.getRotation());
                break;
            case "Animation":
                AnimationBody animationBody = (AnimationBody) message.getMessageBody();
                LOGGER.info("Animation triggered: {}", animationBody.getAnimationType());
                break;
            case "Reboot":
                RebootBody rebootBody = (RebootBody) message.getMessageBody();
                LOGGER.info("Reboot requested for Player: {}", rebootBody.getClientID());
                send2Server(gson.toJson(new Message<MessageBody>("RebootDirection", new RebootDirectionBody("TOP"))));
                break;
            case "Energy":
                EnergyBody energyBody = (EnergyBody) message.getMessageBody();
                LOGGER.info("Energy update for Client: {}, New Energy: {}, Source: {}", energyBody.getClientID(), energyBody.getCount(), energyBody.getSource());
                break;
            case "CheckPointReached":
                CheckPointReachedBody checkPointBody = (CheckPointReachedBody) message.getMessageBody();
                LOGGER.info("Player {} reached checkpoint: {}", checkPointBody.getClientID(), checkPointBody.getNumber());
                break;
            case "GameFinished":
                GameFinishedBody gameFinishedBody = (GameFinishedBody) message.getMessageBody();
                LOGGER.info("Game finished! Winner: Player {}", gameFinishedBody.getClientID());
                break;
            case "DrawDamage":
                DrawDamageBody drawDamageBody = (DrawDamageBody) message.getMessageBody();
                List<String> cards = drawDamageBody.getCards();
                LOGGER.info("Server confirmed selected damage cards: {}", cards);
                LOGGER.info("Player {} drew damage cards: {}", drawDamageBody.getClientID(), cards);
                break;
            case "PickDamage":
                PickDamageBody pickDamageBody = (PickDamageBody) message.getMessageBody();
                int count = pickDamageBody.getCount();
                List<String> availablePiles = pickDamageBody.getAvailablePiles();
                LOGGER.info("Player needs to pick {} damage cards from: {}", count, availablePiles);
                break;
            case "SelectedDamage":
                SelectedDamageBody selectedDamageBody = (SelectedDamageBody) message.getMessageBody();
                List<String> selectCards = selectedDamageBody.getCards();
                LOGGER.info("Player selected damage cards: {}", selectCards);
                break;
            case "ActivePhase":
                ActivePhaseBody activePhaseBody = (ActivePhaseBody) message.getMessageBody();
                int newPhase = activePhaseBody.getPhase();
                phase.set(newPhase);
                LOGGER.info("Game phase updated to: {}", newPhase);
                break;

            case "StartingPointTaken":
                StartingPointTakenBody startingPointBody = (StartingPointTakenBody) message.getMessageBody();
                LOGGER.info("Starting point taken at ({}, {}) by Player {} facing {}",
                        startingPointBody.getX(),
                        startingPointBody.getY(),
                        startingPointBody.getClientID(),
                        startingPointBody.getDirection());
                break;
            case "YourCards":
                YourCardsBody yourCardsBody = (YourCardsBody) message.getMessageBody();
                List<String> templist = yourCardsBody.getCardsInHand();
                LOGGER.debug("Hand cards are: {}", yourCardsBody.getCardsInHand());

                // Clear selected cards for a new round
                selectedCards.clear();
                currentCardIndex=0;
               int selectedCardIndex = 0;

                // Select cards for registers automatically
                for (int i = 0; i < 5; i++) {
                    String selectedCard = templist.get(selectedCardIndex);

                    // Check if the card is "Again" and it's the first or second register
                    if ((i == 0 || i == 1) && selectedCard.equalsIgnoreCase("again")) {
                        LOGGER.info("'Again' card cannot be placed in register {}. Skipping this card.", i + 1);
                        selectedCardIndex++; // Move to the next card
                        selectedCard = templist.get(selectedCardIndex); // Pick the next card
                    }

                    // Add the card to selectedCards and send it to the server
                    selectedCards.add(selectedCard);
                    send2Server(gson.toJson(new Message("SelectedCard", new SelectedCardBody(selectedCard, i + 1))));

                    selectedCardIndex++;
                }

                LOGGER.info("Auto-selection of cards completed: {}", selectedCards);
                break;


            case "NotYourCards":
                NotYourCardsBody notYourCardsBody = (NotYourCardsBody) message.getMessageBody();
                LOGGER.info("Player {} received {} cards.",
                        notYourCardsBody.getClientID(),
                        notYourCardsBody.getCardsInHand());
                break;
            case "TimerStarted":
                LOGGER.info("30-second timer started for programming phase.");
                break;

            case "TimerEnded":
                TimerEndedBody timerEndedBody = (TimerEndedBody) message.getMessageBody();
                LOGGER.info("Timer ended. Players who didn't finish: {}", timerEndedBody.getClientIDs());

                if (timerEndedBody.getClientIDs().contains(getClientID())) {
                    LOGGER.warn("You didn't finish in time! Registers may have been filled automatically.");
                }
                break;

            case "ReplaceCard":
                ReplaceCardBody replaceCardBody = (ReplaceCardBody) message.getMessageBody();
                LOGGER.info("Register {} replaced with card {} for Player {}",
                        replaceCardBody.getRegister(),
                        replaceCardBody.getNewCard(),
                        replaceCardBody.getClientID());
                break;
//            case "SelectedCard":
//                SelectedCardBody selectedCardBody = (SelectedCardBody) message.getMessageBody();
//                String selectedCard = selectedCardBody.getCard();
//                int registerIndex = selectedCardBody.getRegister();
//
//                System.out.println("Transformed SelectedCard to CardSelected for ClientID " + clientID + ", register: " + registerIndex);
//                Message<MessageBody> cardSelectedMessage = new Message<MessageBody>(
//                        "CardSelected",
//                        new CardSelectedBody(clientID, registerIndex, true) // Ensure ClientID is set correctly
//                );
//                send2Server(gson.toJson(cardSelectedMessage));
//                break;

            case "CurrentCards":
                CurrentCardsBody currentCardsBody = (CurrentCardsBody) message.getMessageBody();
                LOGGER.info("Active cards for this round:");
                for (CurrentCardsBody.ActiveCard activeCard : currentCardsBody.getActiveCards()) {
                    if (activeCard.getClientID() == ClientID) {
                        currentCard = activeCard.getCard();
                        LOGGER.debug("Added current card {}", currentCard);
                    }
                    LOGGER.info("Player {} played: {} ", activeCard.getClientID(), activeCard.getCard());
                }
                break;
            case "CardsYouGotNow":
                CardsYouGotNowBody cardsYouGotNowBody = (CardsYouGotNowBody) message.getMessageBody();
                LOGGER.info("Cards automatically placed: {}", cardsYouGotNowBody.getCards());
                break;
            case "SelectionFinished":
                SelectionFinishedBody selectionFinishedBody = (SelectionFinishedBody) message.getMessageBody();
                LOGGER.info("Player {} has completed card selection.", selectionFinishedBody.getClientID());
                break;
            case "CardSelected":
                CardSelectedBody cardSelectedBody = (CardSelectedBody) message.getMessageBody();
                LOGGER.info("Player {} updated register {} with {}",
                        cardSelectedBody.getClientID(),
                        cardSelectedBody.getRegister(),
                        cardSelectedBody.isFilled() ? "a card" : "no card");
                break;
            case "ShuffleCoding":
                ShuffleCodingBody shuffleCodingBody = (ShuffleCodingBody) message.getMessageBody();
                LOGGER.info("Player {}'s deck has been reshuffled.", shuffleCodingBody.getClientID());
                break;
            case "CurrentPlayer":
                CurrentPlayerBody currentPlayerBody = (CurrentPlayerBody) message.getMessageBody();
                LOGGER.debug("Current ClientID: {} and CurrentPlayerID: {}", ClientID, currentPlayerBody.getClientID());
                if (currentPlayerBody.getClientID() == ClientID) {
                    LOGGER.debug("Client ID: {}",currentPlayerBody.getClientID());
                    handleMyTurn();
                }
                LOGGER.info("Current active player: Client {}", currentPlayerBody.getClientID());
                break;
            default:
                LOGGER.warn("Unhandled message type in client: {} ", message.getMessageType());
                break;
        }
    }

    /**
     * Handles actions during a player's turn based on the current game phase.
     * In the initial phase (0), it sets the starting point. In the activation phase (3),
     * it sends the selected card to the server to be played and increments the card index for the next turn.
     *
     * @throws IOException if there is a problem communicating with the server.
     */
    public void handleMyTurn() throws IOException {
        if (phase.get() == 0) {
            send2Server(gson.toJson(new Message("SetStartingPoint", new SetStartingPointBody(startingPositions.get(startingposition).getX(), startingPositions.get(startingposition).getY()))));
        } else if (phase.get() == 3) {
            LOGGER.debug("SelectedCards: {}, CurrentCardIndex: {}",selectedCards,currentCardIndex);
            if(currentCardIndex < 5) {
                currentCard = selectedCards.get(currentCardIndex);
            }
            send2Server(gson.toJson(new Message("PlayCard", new PlayCardBody(currentCard))));

        }
    }








    /*
    private void selectCardsForRegisters(List<String> cardsInHand) throws IOException {
        Scanner scanner = new Scanner(System.in);

        for (int i = 0; i < 5; i++) { // Assuming 5 registers to fill
            LOGGER.info("Available cards: {}", cardsInHand);
            LOGGER.info("Choose a card for Register {}: ", (i + 1));

            String selectedCard = scanner.nextLine();

            // Check if the selected card is valid
            if (cardsInHand.contains(selectedCard) && !(i == 0 && "again".equalsIgnoreCase(selectedCard))) {
                // Remove the card from the hand
                cardsInHand.remove(selectedCard);

                // Send the valid selection to the server
                send2Server(gson.toJson(new Message<MessageBody>(
                        "SelectedCard",
                        new SelectedCardBody(selectedCard, i)
                )));
                LOGGER.info("Selected card '{}' for Register {}", selectedCard, (i + 1));
            } else {
                if (i == 0 && "again".equalsIgnoreCase(selectedCard)) {
                    LOGGER.info("The 'again' card cannot be selected for the first register. Please choose another card.");
                } else {
                    LOGGER.info("Invalid card. Please select a card from your hand.");
                }
                i--; // Retry for the same register
            }
        }

        LOGGER.info("You have filled all your registers.");
    }

     */


/*
    public String transform2JSON(String input) throws IOException {
        if (input.equals(ESC + "ready")) {
            return gson.toJson(new Message("SetStatus", new SetStatusBody(true)));
        } else {
            return gson.toJson(new Message("Message", new MessageBody("DebugDefaultCaseDummy")));
        }
    }
*/

    /**
     * Reads a line of input from the server.
     *
     * @return the line of input received from the server.
     * @throws IOException if an I/O error occurs while reading the message.
     */
    public String readFromServer() throws IOException {
        return serverReader.readLine();
    }


    /**
     * Closes the connection to the server and releases resources.
     *
     * @throws IOException if an I/O error occurs during closing the connection.
     */
    public void close() throws IOException {
        clientSocket.close();
        serverReader.close();
        clientWriter.close();
    }


    /**
     * Sets the client ID based on the message received from the server.
     *
     * @param message the message containing the client ID.
     */
    public void setClientID(Message<MessageBody> message) {
        //toDO
        // die Message hier enthält den messageBody {"clientID" : 42 }, daraus muss die ID ausgelesen werden

        int oldID = this.ClientID;
        WelcomeBody body = (WelcomeBody) message.getMessageBody();
        this.ClientID = body.getClientID();
        LOGGER.debug("Set clientid: ");
        //support.firePropertyChange("ClientID", oldID, this.ClientID);
    }


    /**
     * Gets the current client ID.
     *
     * @return the client ID.
     */
    public int getClientID() {
        return ClientID;
    }
    /*
        public String selectName() throws IOException {
            chatRoomGUI.displayMessage("Enter your name");
            return chatRoomGUI.getMessageArea().getText();
        }
    */
    /*
    public int selectFigure() throws IOException {
        Boolean correct = false;
        chatRoomGUI.displayMessage("Select your figure (0-5)");
        String reply = chatRoomGUI.getMessageArea().getText();
        if (checkFigure(reply)) {
            correct = true;
        }
        while (!correct) {
            System.out.println("Select another figure or enter a valid number");
            reply = consoleReader.readLine();
            if (checkFigure(reply)) {
                correct = true;
            }
        }
        return Integer.parseInt(reply);
    }
*/

    /**
     * Sets the player's ready status and sends the update to the server.
     *
     * @param ready the ready status to be set.
     * @throws IOException if an I/O error occurs while sending the status.
     */
    public void setReady(boolean ready) throws IOException {
        SetStatusBody statusBody = new SetStatusBody(ready);
        send2Server(gson.toJson(new Message<MessageBody>("SetStatus", statusBody)));
    }

    /**
     * Selects a map for the game and notifies the server.
     *
     * @throws IOException if an I/O error occurs while selecting the map.
     */
    public void selectMap() throws IOException {
        //toDo MapSelection implementieren
        String result = "Dizzy Highway";
        send2Server(gson.toJson(new Message<MessageBody>("MapSelected", new MapSelectedBody(result))));
    }

    /**
     * Checks whether the given figure ID is valid.
     *
     * @param in the figure ID to be checked.
     * @return true if the figure ID is valid, false otherwise.
     */
    public Boolean checkFigure(String in) {
        int figure = Integer.parseInt(in);
        return figure <= 5 && figure >= 0;
    }

    /**
     * Sends a chat message to the server.
     *
     * @param message the chat message to be sent.
     * @throws IOException if an I/O error occurs while sending the message.
     */
    public void sendChat(String message) throws IOException {
        //todo add proper error handling
        List<Integer> Recipient = new LinkedList<>();
        if (message.charAt(0) == '@') {
            int colonindex = message.indexOf(':');
            if (!(colonindex == -1)) {
                for (UserData user : connectedPlayers) {
                    if (Objects.equals(user.getName(), message.substring(1, colonindex))) {
                        Recipient.add(1);
                    }
                }
            } else {
                LOGGER.error("Error wrong format use: @Username:");
            }
            if (!Recipient.isEmpty()) {
                for (Integer integer : Recipient) {
                    SendChatBody sendChatBody = new SendChatBody(message, integer);
                    send2Server(gson.toJson(new Message<MessageBody>("SendChat", sendChatBody)));
                }
            } else {
                LOGGER.error("Couldn't find username!");
            }
        } else {
            SendChatBody sendChatBody = new SendChatBody(message, -1);
            send2Server(gson.toJson(new Message<MessageBody>("SendChat", sendChatBody)));
        }

    }

    /**
     * Adds a property change listener.
     *
     * @param listener the listener to be added.
     */
    public void addPropertyChangeListener(PropertyChangeListener listener) {
        support.addPropertyChangeListener(listener);
    }

    /**
     * Removes a property change listener.
     *
     * @param listener the listener to be removed.
     */
    public void removePropertyChangeListener(PropertyChangeListener listener) {
        support.removePropertyChangeListener(listener);
    }

    /**
     * Updates the player's ready status based on button press.
     *
     * @param x the new ready status to be set.
     * @throws IOException if an I/O error occurs while updating the status.
     */
    public void setReady(Boolean x) throws IOException {
        ready = x;
        send2Server(gson.toJson(new Message<MessageBody>("SetStatus", new SetStatusBody(ready))));
    }

    /**
     * Plays the specified card by sending the play command to the server.
     *
     * @param card the card to be played.
     * @throws IOException if an I/O error occurs while sending the play command.
     */
    public void playCard(String card) throws IOException {
        send2Server(gson.toJson(new Message<MessageBody>("PlayCard", new PlayCardBody(card))));
    }

/*
    public StringProperty getTextFieldContentProperty(){
        return textFieldContent;
    }

    public String getTextFieldContent(){
        return textFieldContent.get();
    }

    public void setTextFieldContent(String s){
        textFieldContent.set(s);
    }
*/

    /**
     * Gets the current game state.
     *
     * @return the current game state.
     */
    public GameState getGameState() {
        return gameState;
    }

    /**
     * Selects the map based on the string input.
     *
     * @param s the map name to be selected.
     */
    public void selectedMap(String s) {
        //toDO -> JavaDoc at usage
    }

    /**
     * Gets the current player object.
     *
     * @return the current player.
     */
    public Player getcurrentPlayer() {
        return currentPlayer.get();
    }

    /**
     * Gets the property of the current player.
     *
     * @return the property of the current player.
     */
    public ObjectProperty<Player> currentPlayerProperty() {
        return currentPlayer;
    }

    /**
     * Sets the current player.
     *
     * @param p the new player to be set as the current player.
     */
    public void setCurrentPlayer(Player p) {
        currentPlayer.set(p);
    }


    /**
     * Gets the property of connected players.
     *
     * @return the property of connected players.
     */
    public ListProperty<UserData> connectedPlayersProperty() {
        return connectedPlayers;
    }

    /**
     * Gets the list of connected players.
     *
     * @return the list of connected players.
     */
    public List<UserData> getConnectedPlayers() {
        return connectedPlayers.get();
    }


    /**
     * Gets the player data for a specific player by ID.
     *
     * @param id the player ID.
     * @return the player data corresponding to the ID.
     */
    public UserData getPlayerdata(int id) {
        return null;
        //toDo select the playerdata of the correct id
    }


    /**
     * Gets the phase property.
     *
     * @return the phase property.
     */
    public IntegerProperty getPhaseProperty() {
        return phase;
    }

    /**
     * Sets the username for the AI client.
     *
     * @param username the new username.
     */
    public void setUsername(String username) {
        this.username = username;
    }


    /**
     * Handles error responses from the server.
     *
     * @param error the error message received from the server.
     * @throws IOException if an I/O error occurs while handling the error.
     */
    public void errorHandling(String error) throws IOException {
        switch (error) {
            case "Figure already taken":
                //todo remove hard coding with proper retry
                figure++;
                send2Server(gson.toJson(new Message<MessageBody>("PlayerValues", new PlayerValuesBody(username, figure))));
                break;
            case "Starting point is invalid or already taken.":
                startingposition++;
                Position temp = startingPositions.get(startingposition);
                send2Server(gson.toJson(new Message("SetStartingPoint", new SetStartingPointBody(temp.getX(), temp.getY()))));
                break;

            default:
                //todo print in chat field
                LOGGER.error("Error pls try again!");
        }
    }

    /**
     * Sets the game map to the provided map.
     * This method assigns the provided map to the current instance of the game.
     * The map is represented as a linked list of lists of fields, which holds information
     * about the game's layout.
     *
     * @param gameMap The new game map to set, represented as a LinkedList of lists of fields.
     */
    public void setMap(LinkedList<List<List<Field>>> gameMap) {
        this.map = gameMap;
        LOGGER.info("Map has been set.");
    }


    /**
     * Sets the starting points list by iterating over the game map.
     * This method searches through each position on the game map and identifies the fields
     * that are marked as "StartPoint". It then adds their coordinates to the startingPositions list.
     * The positions are represented as instances of the Position class with their corresponding
     * (x, y) coordinates.
     * <p>
     * This method updates the startingPositions list and logs each added starting position.
     * </p>
     */
    public void setStartinPointList() {
        for (int x = 0; x < map.size(); x++) {
            for (int y = 0; y < map.get(x).size(); y++) {
                List<Field> fieldsAtPosition = map.get(x).get(y);
                for (Field field : fieldsAtPosition) {
                    if ("StartPoint".equals(field.getType())) {
                        startingPositions.add(new Position(x, y));
                        LOGGER.debug("list stp {}", startingPositions);
                    }
                }
            }
        }
    }


}
