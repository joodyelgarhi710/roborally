package Client;

import Game.*;
import Game.Robot;
import Network.*;
import com.google.gson.Gson;
import javafx.application.Platform;
import javafx.beans.property.*;
import javafx.collections.FXCollections;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

import java.awt.*;
import java.beans.PropertyChangeListener;
import java.beans.PropertyChangeSupport;
import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.io.PrintWriter;
import java.net.Socket;
import java.util.ArrayList;
import java.util.LinkedList;
import java.util.List;
import java.util.Objects;

import static java.lang.Math.abs;

/**
 * Represents an AI-controlled (path finding AI) client in a multiplayer game environment.
 * It handles server communications, processes game states, and makes decisions based on the game rules.
 */
public class ImprovedAi {
    private static final Logger LOGGER = LogManager.getLogger(ImprovedAi.class);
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
    private Player me;
    private int nextCheckpoint = 1;


    /**
     * Constructs a new {@code Client_Ai} object, establishing a connection to the server and
     * initializing necessary variables.
     *
     * @param username the username for the AI client.
     * @throws IOException if an I/O error occurs during connection setup.
     */
    public ImprovedAi(String username) throws IOException {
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
        } catch (InterruptedException e) {
            LOGGER.error("Error with sleeping thread: {}", e.getMessage(), e);
        }

    }

    /**
     * The main method starts the AI client and listens for server messages.
     *
     * @param args command line arguments (unused).
     * @throws IOException if an I/O error occurs during the execution.
     */
    public static void main(String[] args) throws IOException {
        ImprovedAi AI = new ImprovedAi("AI");
        //runner = new Thread(this::startListening);
        //runner.start();

    }


    /**
     * Sends a message to the server.
     *
     * @param message the message to be sent.
     * @throws IOException if an I/O error occurs while sending the message.
     */
    public void send2Server(String message) throws IOException {
        clientWriter.println(message);
        LOGGER.info("Sending to server:{}",message);

    }


    /**
     * Processes the input message received from the server and takes appropriate actions based on the type of message.
     *
     * @param input the raw message from the server.
     * @throws IOException if an I/O error occurs during processing.
     */
    public void inputUsage(String input) throws IOException, InterruptedException {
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
                //todo display on GUI
                LOGGER.info("Received Welcome");
                setClientID(message);
                send2Server(gson.toJson(new Message<MessageBody>("PlayerValues", new PlayerValuesBody(username, figure))));
                send2Server(gson.toJson(new Message("SetStatus", new SetStatusBody(true))));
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
            case "SelectMap":
                //todo display on GUI
                SelectMapBody selectMapBody = (SelectMapBody) message.getMessageBody();
                LOGGER.info("Select a map: {}", selectMapBody.getAvailableMaps());
                selectMap();
                break;
            case "MapSelected":
                //todo display on GUI
                MapSelectedBody mapSelectedBody = (MapSelectedBody) message.getMessageBody();
                LOGGER.info("Map selected: {}", mapSelectedBody.getMap());
                //send2Server(gson.toJson(new Message("SetStatus", new SetStatusBody(true))));
                break;
            case "GameStarted":
                //todo display on GUI
                GameStartedBody gameStartedBody = (GameStartedBody) message.getMessageBody();
                LinkedList<List<List<Field>>> map = gameStartedBody.getGameMap();
                setMap(map);
                setStartingPointList();
                Position temp = startingPositions.get(0);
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
                if (movementBody.getClientID() == ClientID) {
                    me.getRobot().getPosition().setX(movementBody.getX());
                    me.getRobot().getPosition().setY(movementBody.getY());
                }
                LOGGER.info("Player {} moved to: ({}, {})", movementBody.getClientID(), movementBody.getX(), movementBody.getY());
                break;
            case "PlayerTurning":
                PlayerTurningBody turningBody = (PlayerTurningBody) message.getMessageBody();
                if (turningBody.getClientID() == ClientID) {
                    me.getRobot().setDirection(evaluateTurn(me.getRobot().getDirection(), turningBody.getRotation()));
                }

                LOGGER.info("Player {} turned: {}", turningBody.getClientID(), turningBody.getRotation());
                break;
            case "Animation":
                AnimationBody animationBody = (AnimationBody) message.getMessageBody();
                LOGGER.info("Animation triggered: {}", animationBody.getAnimationType());
                break;
            case "Reboot":
                RebootBody rebootBody = (RebootBody) message.getMessageBody();
                send2Server(gson.toJson(new Message<MessageBody>("RebootDirection", new RebootDirectionBody("TOP"))));
                break;
            case "Energy":
                EnergyBody energyBody = (EnergyBody) message.getMessageBody();
                LOGGER.info("Energy update for Client: {}, New Energy: {}, Source: {}", energyBody.getClientID(), energyBody.getCount(), energyBody.getSource());
                break;
            case "CheckPointReached":
                CheckPointReachedBody checkPointBody = (CheckPointReachedBody) message.getMessageBody();
                if (checkPointBody.getClientID() == ClientID) {
                    nextCheckpoint++;
                }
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
//            case "SetStartingPoint":
//                System.out.println("Server requested to set starting point.");
//
//                // Prompt the player to input their starting point
//                Scanner scanner = new Scanner(System.in); // Create a scanner for user input
//                int x, y;
//
//                while (true) { // Loop until valid coordinates are provided
//                    try {
//                        System.out.print("Enter X coordinate (0-9): ");
//                        x = Integer.parseInt(scanner.nextLine());
//
//                        System.out.print("Enter Y coordinate (0-9): ");
//                        y = Integer.parseInt(scanner.nextLine());
//
//                        // Validate the coordinates are within bounds
//                        if (x >= 0 && x <= 9 && y >= 0 && y <= 9) {
//                            break; // Exit loop if input is valid
//                        } else {
//                            System.out.println("Coordinates must be between 0 and 9. Please try again.");
//                        }
//                    } catch (NumberFormatException e) {
//                        System.out.println("Invalid input. Please enter integers only.");
//                    }
//                }
//                send2Server(gson.toJson(new Message<MessageBody>("SetStartingPoint", new SetStartingPointBody(x, y))));
//                System.out.println("Sent SetStartingPoint: (" + x + ", " + y + ")");
//                break;
            case "StartingPointTaken":
                StartingPointTakenBody startingPointBody = (StartingPointTakenBody) message.getMessageBody();
                if (startingPointBody.getClientID() == ClientID) {
                    me = new Player(ClientID, new Robot(ClientID, startingPointBody.getDirection()));
                    me.getRobot().setPosition(new Position(startingPointBody.getX(), startingPointBody.getY()));
                }
                LOGGER.info("Starting point taken at ({}, {}) by Player {} facing {}",
                        startingPointBody.getX(),
                        startingPointBody.getY(),
                        startingPointBody.getClientID(),
                        startingPointBody.getDirection());
                break;
            case "YourCards":
                YourCardsBody yourCardsBody = (YourCardsBody) message.getMessageBody();
                List<String> templist = yourCardsBody.getCardsInHand();
                List<Integer> evaluation = new ArrayList<>();
                currentCardIndex = 0;
                LOGGER.debug("Hand cards are: {}", yourCardsBody.getCardsInHand());

                // Clear selected cards for a new round
                selectedCards.clear();


                for (int i = 0; i < 5; i++) {
                    for (String s : templist) {
                        evaluation.add(valueCard(s));
                    }
                    int minimumIndex = 0;
                    int min = evaluation.get(0);
                    for (int j = 0; j < evaluation.size(); j++) {
                        if (evaluation.get(j) < min) {
                            min = evaluation.get(j);
                            minimumIndex = j;
                        }
                    }
                    LOGGER.info("Selected card {}: {}", i, templist.get(minimumIndex));
                    selectedCards.add(templist.get(minimumIndex));
                    send2Server(gson.toJson(new Message("SelectedCard", new SelectedCardBody(templist.get(minimumIndex), i + 1))));
                    templist.remove(minimumIndex);
                    evaluation.clear();
                    Thread.sleep(2000);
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
                    }
                }
                break;
            case "CardsYouGotNow":
                CardsYouGotNowBody cardsYouGotNowBody = (CardsYouGotNowBody) message.getMessageBody();
                LOGGER.info("Cards automatically placed: {}", cardsYouGotNowBody.getCards());
                break;
            case "SelectionFinished":
                SelectionFinishedBody selectionFinishedBody = (SelectionFinishedBody) message.getMessageBody();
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
                if (currentPlayerBody.getClientID() == ClientID) {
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
     * Handles the actions to be taken when it is the AI's turn to act in the game.
     * This method decides the AI's actions based on the current phase of the game.
     * During phase 0, it sets the starting point for the AI. In phase 3, it plays a card from the AI's hand.
     *
     * @throws IOException if there is an error sending the message to the server.
     */
    public void handleMyTurn() throws IOException {
        if (phase.get() == 0) {
            Position temp = startingPositions.get(startingposition);
            send2Server(gson.toJson(new Message("SetStartingPoint", new SetStartingPointBody(temp.getX(), temp.getY()))));
        } else if (phase.get() == 3) {
            currentCard = selectedCards.get(currentCardIndex);
            send2Server(gson.toJson(new Message("PlayCard", new PlayCardBody(currentCard))));
            currentCardIndex++;
            if (currentCardIndex == 5) {
                currentCardIndex = 0;
            }
        }
    }


    /**
     * Evaluates the strategic value of a card based on its effects on the robot's position and direction.
     * This method simulates the outcome of playing a specific card and calculates a score based on the
     * potential benefits or risks associated with the resulting position and direction of the robot.
     * <p>
     * The scoring system takes into account the movements and turns that affect the robot's trajectory
     * towards the goal or away from hazards. Cards that position the robot more favorably score higher.
     *
     * @param card the card to be evaluated.
     * @return the evaluated score of the card, where higher scores indicate more favorable outcomes.
     */
    public int valueCard(String card) {
        LOGGER.info("Evaluating {}...", card);
        int eval = 0;
        Position endPoint = new Position(me.getRobot().getPosition().getX(), me.getRobot().getPosition().getY());
        Direction endDirection = Direction.valueOf(String.valueOf(me.getRobot().getDirection()).toUpperCase());

        if (card.equals("Turn Right")) {
            endDirection = evaluateTurn(endDirection, "clockwise");
        } else if (card.equals("Turn Left")) {
            endDirection = evaluateTurn(endDirection, "counterclockwise");
        } else if (card.equals("U-Turn")) {
            endDirection = evaluateTurn(endDirection, "counterclockwise");
            endDirection = evaluateTurn(endDirection, "counterclockwise");
        } else if (card.equals("Move 1")) {
            LOGGER.info("Moving from {}", endPoint);
            eval = eval + walk(endPoint, endDirection);
        } else if (card.equals("Move 2")) {
            LOGGER.info("Moving from {}", endPoint);
            eval = eval + walk(endPoint, endDirection);
            eval = eval + walk(endPoint, endDirection);
            LOGGER.info("to {}", endPoint);
        } else if (card.equals("Move 3")) {
            LOGGER.info("Moving from {}", endPoint);
            eval = eval + walk(endPoint, endDirection);
            eval = eval + walk(endPoint, endDirection);
            eval = eval + walk(endPoint, endDirection);
            LOGGER.info("to {}", endPoint);
        } else if (card.equals("Backup")) {
            eval = eval + walk(endPoint, invertDirection(endDirection));
        } else if (card.equals("Again")) {
            if (!selectedCards.isEmpty()) {
                String s = selectedCards.get(selectedCards.size() - 1);
                if (s.equals("Turn Right")) {
                    endDirection = evaluateTurn(endDirection, "clockwise");
                } else if (s.equals("Turn Left")) {
                    endDirection = evaluateTurn(endDirection, "counterclockwise");
                } else if (s.equals("U-Turn")) {
                    endDirection = evaluateTurn(endDirection, "counterclockwise");
                    endDirection = evaluateTurn(endDirection, "counterclockwise");
                } else if (s.equals("Move 1")) {
                    eval = eval + walk(endPoint, endDirection);
                } else if (s.equals("Move 2")) {
                    eval = eval + walk(endPoint, endDirection);
                    eval = eval + walk(endPoint, endDirection);
                } else if (s.equals("Move 3")) {
                    eval = eval + walk(endPoint, endDirection);
                    eval = eval + walk(endPoint, endDirection);
                    eval = eval + walk(endPoint, endDirection);
                } else if (s.equals("Backup")) {
                    eval = eval + walk(endPoint, invertDirection(endDirection));
                } else if (s.equals("Again")) {
                    if (selectedCards.size() > 1) {
                        String t = selectedCards.get(selectedCards.size() - 2);
                        if (t.equals("Turn Right")) {
                            endDirection = evaluateTurn(endDirection, "clockwise");
                        } else if (t.equals("Turn Left")) {
                            endDirection = evaluateTurn(endDirection, "counterclockwise");
                        } else if (t.equals("U-Turn")) {
                            endDirection = evaluateTurn(endDirection, "counterclockwise");
                            endDirection = evaluateTurn(endDirection, "counterclockwise");
                        } else if (t.equals("Move 1")) {
                            eval = eval + walk(endPoint, endDirection);
                        } else if (t.equals("Move 2")) {
                            eval = eval + walk(endPoint, endDirection);
                            eval = eval + walk(endPoint, endDirection);
                        } else if (t.equals("Move 3")) {
                            eval = eval + walk(endPoint, endDirection);
                            eval = eval + walk(endPoint, endDirection);
                            eval = eval + walk(endPoint, endDirection);
                        } else if (t.equals("Backup")) {
                            eval = eval + walk(endPoint, invertDirection(endDirection));
                        }
                    } else {
                        eval = eval + 10000;
                    }
                }
            } else {
                eval = eval + 10000;
            }
        } else if (card.equals("Virus")) {
            eval = eval + 40;
        } else if (card.equals("Spam")) {
            eval = eval + 35;
        } else if (card.equals("Trojan")) {
            eval = eval + 45;
        } else if (card.equals("Worm")) {
            eval = eval + 50;

        }
        if (eval < 50) {
            evalBelt(endPoint);
            eval = eval + rateResult(endPoint, endDirection);
        }
        LOGGER.info("Evaluation completed; Value for {} is {}", card, eval);
        return eval;


//        Drehen:
//        Prüfe ob auf Förderband (neues Endfeld)-> ggf. Position besser/schlechter (eigene methode für evaluation von Positionswert)
//        Prüfe ob Blick Richtung Pit/OutofMap 25
//        Prüfe ob Blick auf Laser 5

//
//        PowerUp & DMG:
//        Prüfe ob auf Förderband (neues Endfeld)
//
//         Virus 40
//         Spam 35
//         Trojan 45
//         Worm 50
////
//        Movement:
//        Prüfe ob unterwegs Wand (Feld vor Wand neues Endfeld)
//        oder Pit (50)
//
//        Prüfe ob Endfeld Förderband (neues Endfeld)
//        Prüfe ob Endfeld Laser (10)
//        Prüfe Positionswert vom Endfeld
    }

    /**
     * Calculates the strategic value of the robot's position relative to the next checkpoint and its direction.
     * The score is derived from the change in Manhattan distance to the checkpoint after a move, with penalties or
     * bonuses applied based on specific game conditions (e.g., reaching a checkpoint). Directional assessments are
     * included to account for potential hazards or strategic advantages facing the robot.
     *
     * @param endPoint     The robot's new position after a move.
     * @param endDirection The direction the robot is facing after the move.
     * @return An integer score representing the strategic value of the new position and direction.
     */
    private int rateResult(Position endPoint, Direction endDirection) {
        int r = 0;
        if (endPoint.getX() < 0 || endPoint.getY() < 0 || endPoint.getX() >= map.size() || endPoint.getY() >= map.get(endPoint.getX()).size()) {
            return 50;
        }
        Position cP = findCheckPoint();
        r = 3 * (abs(endPoint.getX() - cP.getX()) + abs(endPoint.getY() - cP.getY()) - abs(me.getRobot().getPosition().getX() - cP.getX()) - abs(me.getRobot().getPosition().getX() - cP.getX()));
        if (endPoint.getX() == cP.getX() && endPoint.getY() == cP.getY()) {
            r = -500;
        }
        r = r + rateDirection(endPoint, endDirection);
        return r;
    }

    /**
     * Evaluates the strategic implications of the robot's facing direction after a move.
     * This method checks the field type in the direction the robot faces after moving to a new position.
     * Points are assigned based on the presence of strategic or hazardous elements like checkpoints, pits, or lasers.
     *
     * @param endPoint     The robot's position after a move.
     * @param endDirection The direction the robot is facing after the move.
     * @return An integer score that represents the potential risks or benefits of the robot's new orientation.
     * Positive scores indicate hazards, while negative scores indicate strategic advantages.
     */
    private int rateDirection(Position endPoint, Direction endDirection) {

        Position pos = endPoint;
        LOGGER.debug("checking direction for a possible card before going one field on" + pos);
        changePositionInDirection(pos, endDirection);

        if (endPoint.getX() < 0 || endPoint.getY() < 0 || endPoint.getX() >= map.size() || endPoint.getY() >= map.get(endPoint.getX()).size()) {
            LOGGER.info("added 50 to eval");
            return 50;
        }
        List<Field> fieldsAtPosition = map.get(pos.getX()).get(pos.getY());
        for (Field field : fieldsAtPosition) {
            if ("CheckPoint".equals(field.getType())) {
                CounterField f = (CounterField) field;
                if (f.getCount() == nextCheckpoint) {
                    return -5;
                }
            } else if (field.getType().equals("Pit")) {
                return 25;
            } else if (field.getType().equals("Laser")) {
                return 5;
            }
        }
        return 0;
    }


    /**
     * Simulates a move in a specified direction and evaluates the outcome based on the type of field the robot
     * would end up on. This method is used to assess the implications of a robot's movement on the game board.
     *
     * @param pos The current position of the robot.
     * @param dir The direction in which the robot is intended to move.
     * @return An integer score representing the outcome of the move:
     * - Returns 50 if the robot moves into a pit, indicating a negative outcome.
     * - Returns 0 if the move does not result in moving into a pit, indicating a neutral or safe outcome.
     */
    public int walk(Position pos, Direction dir) {
        if (moveable(pos, dir)) {
            changePositionInDirection(pos, dir);
            if (!(pos.getX() < 0 || pos.getX() >= map.size() || pos.getY() < 0 || pos.getY() >= map.get(pos.getX()).size())) {

                for (int i = 0; i < map.get(pos.getX()).get(pos.getY()).size(); i++) {
                    if (map.get(pos.getX()).get(pos.getY()).get(i).getType().equals("Pit")) {
                        return 50;
                    }
                }
            }
        } else {
            return 50;
        }
        return 0;
    }

    /**
     * Searches the game map for the next checkpoint that the robot needs to reach.
     * This method iterates through the map, examining each field to find a checkpoint
     * field that matches the robot's next required checkpoint.
     *
     * @return A {@link Position} object representing the coordinates of the next checkpoint,
     * or {@code null} if no such checkpoint is found on the map.
     */
    public Position findCheckPoint() {
        for (int x = 0; x < map.size(); x++) {
            for (int y = 0; y < map.get(x).size(); y++) {
                List<Field> fieldsAtPosition = map.get(x).get(y);
                for (Field field : fieldsAtPosition) {
                    if ("CheckPoint".equals(field.getType())) {
                        CounterField checkpoint = (CounterField) field;
                        if (checkpoint.getCount() == nextCheckpoint) {
                            return new Position(x, y);
                        }
                    }
                }
            }
        }
        return null;
    }

    /**
     * Determines if the robot can move in the specified direction from a given position
     * without encountering a wall. This method checks both the starting position for walls
     * that block the movement in the desired direction and the target position for walls
     * that would block entry from the specified direction.
     *
     * @param pos The current position of the robot.
     * @param dir The direction in which the robot intends to move.
     * @return {@code true} if the movement is possible (no walls block the path),
     * {@code false} otherwise (movement is blocked by a wall or an out-of-bounds error occurs).
     */
    public boolean moveable(Position pos, Direction dir) {
        if (!(pos.getX() < 0 || pos.getX() >= map.size() || pos.getY() < 0 || pos.getY() >= map.get(pos.getX()).size())) {
            for (int i = 0; i < map.get(pos.getX()).get(pos.getY()).size(); i++) {
                if (map.get(pos.getX()).get(pos.getY()).get(i).getType().equals("Wall")) {
                    Wall wall = (Wall) map.get(pos.getX()).get(pos.getY()).get(i);
                    if (wall.getOrientations().contains(dir.toString().toLowerCase())) {
                        return false;
                    }
                }
            }
            Position newPos = new Position(pos.getX(), pos.getY());
            changePositionInDirection(newPos, dir);
            if (!(newPos.getX() < 0 || newPos.getX() >= map.size() || newPos.getY() < 0 || newPos.getY() >= map.get(newPos.getX()).size())) {
                for (int i = 0; i < map.get(newPos.getX()).get(newPos.getY()).size(); i++) {
                    if (map.get(newPos.getX()).get(newPos.getY()).get(i).getType().equals("Wall")) {
                        Wall wall = (Wall) map.get(newPos.getX()).get(newPos.getY()).get(i);
                        if (wall.getOrientations().contains(invertDirection(dir).toString().toLowerCase())) {
                            return false;
                        }
                    }
                }
                return true;
            }
        }
        LOGGER.info("You would walk out of Map, movement not posible");
        return false;
    }

    /**
     * Inverts the given direction. This utility method is used to determine the opposite
     * direction of the current facing direction, useful in navigation logic and collision
     * detection with walls in the game.
     *
     * @param dir The direction to be inverted.
     * @return The opposite direction of the input. For example, if the input is {@code Direction.RIGHT},
     * the output will be {@code Direction.LEFT}.
     */
    private Direction invertDirection(Direction dir) {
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
     * Evaluates and adjusts a given position based on the presence and properties of any conveyor belts
     * at that location. If a conveyor belt is found at the endpoint, the method adjusts the position
     * accordingly based on the belt's direction and speed. This simulation includes potentially multiple
     * adjustments if the conveyor belt moves the position onto another conveyor belt.
     *
     * @param endPoint The position to evaluate and possibly adjust for conveyor belt effects.
     */
    private void evalBelt(Position endPoint) {
        try {
            for (int i = 0; i < map.get(endPoint.getX()).get(endPoint.getY()).size(); i++) {
                if (map.get(endPoint.getX()).get(endPoint.getY()).get(i).getType().equals("ConveyorBelt")) {
                    Belt belt = (Belt) map.get(endPoint.getX()).get(endPoint.getY()).get(i);
                    changePositionInDirection(endPoint, Direction.valueOf(belt.getOrientations().get(0).toUpperCase()));
                    if (belt.getSpeed() == 2) {
                        for (int j = 0; j < map.get(endPoint.getX()).get(endPoint.getY()).size(); j++) {
                            if (map.get(endPoint.getX()).get(endPoint.getY()).get(j).getType().equals("ConveyorBelt")) {
                                belt = (Belt) map.get(endPoint.getX()).get(endPoint.getY()).get(j);
                                changePositionInDirection(endPoint, Direction.valueOf(belt.getOrientations().get(0).toUpperCase()));
                            }
                        }
                    }
                }
            }
        } catch (Exception e) {
        }
    }

    /**
     * Modifies the given position based on the specified direction. This method directly alters
     * the 'from' position's coordinates, moving it one unit in the direction specified.
     *
     * @param from The position object to be modified. This object will have its coordinates updated directly.
     * @param dir  The direction in which to move the position. Valid directions are RIGHT, LEFT, TOP, and BOTTOM.
     */
    public void changePositionInDirection(Position from, Direction dir) {
        switch (dir) {
            case RIGHT:
                from.setX(from.getX() + 1);
                break;
            case LEFT:
                from.setX(from.getX() - 1);
                break;
            case TOP:
                from.setY(from.getY() - 1);
                break;
            case BOTTOM:
                from.setY(from.getY() + 1);
                break;
            default:
                LOGGER.warn("Direction Error: {}", dir);
                break;
        }
    }

    /**
     * Evaluates the result of turning from a given direction according to a specified rotation.
     * This method determines the new direction after applying a clockwise or counterclockwise rotation
     * to the current direction. It handles typical navigational turns within a grid or map context.
     *
     * @param dir      The initial direction from which the turn starts.
     * @param rotation The type of turn to be made, either "clockwise" or "counterclockwise".
     * @return The new direction after the turn. Returns null if an invalid rotation is provided.
     */
    public Direction evaluateTurn(Direction dir, String rotation) {
        switch (dir) {
            case RIGHT:
                if (rotation.equals("clockwise")) {
                    return (Direction.BOTTOM);
                } else if (rotation.equals("counterclockwise")) {
                    return (Direction.TOP);
                } else {
                    LOGGER.warn("Rotation isn't transferred correctly");
                }
                break;
            case LEFT:
                if (rotation.equals("clockwise")) {
                    return (Direction.TOP);
                } else if (rotation.equals("counterclockwise")) {
                    return (Direction.BOTTOM);
                } else {
                    LOGGER.warn("Rotation isn't transferred correctly");
                }
                break;
            case TOP:
                if (rotation.equals("clockwise")) {
                    return (Direction.RIGHT);
                } else if (rotation.equals("counterclockwise")) {
                    return (Direction.LEFT);
                } else {
                    LOGGER.warn("Rotation isn't transferred correctly");
                }
                break;
            case BOTTOM:
                if (rotation.equals("clockwise")) {
                    return (Direction.LEFT);
                } else if (rotation.equals("counterclockwise")) {
                    return (Direction.RIGHT);
                } else {
                    LOGGER.warn("Rotation isn't transferred correctly");
                }
                break;
            default:
                LOGGER.warn("Direction Error: {}", dir);
                break;
        }
        return null;
    }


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

        WelcomeBody body = (WelcomeBody) message.getMessageBody();
        this.ClientID = body.getClientID();
        LOGGER.debug("Set clientid: ");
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
    public void setStartingPointList() {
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
