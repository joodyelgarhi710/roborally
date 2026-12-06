package Client;

import Game.Direction;
import Game.Position;
import javafx.animation.PauseTransition;
import Game.Wall;
import Network.UserData;
import javafx.application.Platform;
import javafx.beans.property.IntegerProperty;
import javafx.beans.property.SimpleStringProperty;
import javafx.beans.property.StringProperty;
import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Label;
import javafx.scene.control.Tooltip;
import javafx.scene.image.ImageView;
import javafx.scene.layout.VBox;
import javafx.stage.Modality;
import javafx.stage.Stage;

import java.io.IOException;
import java.util.ArrayList;
import java.util.LinkedList;
import java.util.HashMap;
import java.util.List;
import java.util.Queue;
import java.util.Map;

import javafx.util.Duration;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

import static Client.ChooseCardView.TOTAL_CARDS;
import static java.lang.Thread.sleep;

/**
 * ViewModel mediates between the View and the Client model in the application, handling UI logic
 * and client interaction. It updates the UI based on model changes and processes user actions to
 * influence the model. This class also manages the UI state and responds to network events, ensuring
 * the UI correctly reflects the current state of the game and user inputs.
 */
public class ViewModel {
    private static final Logger LOGGER = LogManager.getLogger(ViewModel.class);
    private Client client;
    private View view;
    private int drawdamagecounter=0;
    private Stage rebootPopup;
    private List<Button> startingpointButtons = new ArrayList<>();
    private final Map<Integer, Button> energyMarkers = new HashMap<>();
    private final Queue<String> notificationQueue = new LinkedList<>();
    private boolean isDisplaying = false;



    /**
     * Initializes the ViewModel for managing the interaction between the view and the model (Client).
     * @param client The client object managing the game logic and network communication.
     */
    public ViewModel(Client client) {

        this.client = client;
        view = new View();


        client.usernameProperty().bindBidirectional(view.selectedNameProperty());
        view.selectedNameProperty().set(client.usernameProperty().get());
        client.figureProperty().bindBidirectional(view.selectedFigureProperty());
        client.cardVisibilityProperty().bindBidirectional(view.getCardView().getCardRow1().visibleProperty());
        client.cardVisibilityProperty().bindBidirectional(view.getCardView().getCardRow2().visibleProperty());
        client.cardVisibilityProperty().bindBidirectional(view.getCardView().getSelectedCardsBox().visibleProperty());

        view.getConfirmButtonMapSelect().setOnAction(e -> {
            String selectedMap = view.getMapComboBox().getValue();
            try {
                client.selectMap(selectedMap);
            } catch (IOException ex) {
                throw new RuntimeException(ex);
            }
            view.getMapSelectPopUp().close(); // Popup schließen
        });
        view.getPlayButton().setOnAction(e -> {
            try {
                client.sendPlayCard();
            } catch (IOException ex) {
                throw new RuntimeException(ex);
            }
        });

        client.timerRunningProperty().bindBidirectional(view.getTimerLabel().disableProperty());

        client.timerValueProperty().addListener((observable, oldValue, newValue) -> {
            view.getTimerLabel().textProperty().set("Time left "+newValue);
        });
        client.mapProperty().addListener((observable, oldValue, newValue) -> {
            Platform.runLater(() -> view.getMapView().createMap(newValue));
            LOGGER.debug("Map created");
        });





    }

    public void createButtons() {
        view.getCardView().getChosenCardsButtons().clear();
        view.getCardView().getCardButtons().clear();
        for (int i = 0; i < TOTAL_CARDS; i++) {
            Button cardButton = view.getCardView().createCardButton("Card " + i);
            view.getCardView().getCardButtons().add(cardButton);
            if (i <= 5) {
                view.getCardView().getCardRow1().getChildren().add(cardButton);
            } else {
                view.getCardView().getCardRow2().getChildren().add(cardButton);
            }
            client.getHandcards().add(new SimpleStringProperty());
            client.getHandcards().get(i).bindBidirectional(view.getCardView().getCardButtons().get(i).textProperty());
        }
        for(Button card : view.getCardView().getCardButtons()){
            card.setOnAction(actionEvent -> playCard(card));
        }

    }


    /**
     * Handles the game start, making the game map visible and hiding the ready button.
     */
    public void gameStarted(){
        view.getReadyButton().setVisible(false);
        view.getReadyButton().setManaged(false);
        view.getMapContainer().setVisible(true);
        view.getMapContainer().setManaged(true);
    }


    public void notify(String message) {
        synchronized (notificationQueue) {
            notificationQueue.add(message);
        }
        if (!isDisplaying) {
            processQueue();
        }
    }

    private void processQueue() {
        if (notificationQueue.isEmpty()) {
            isDisplaying = false;
            return;
        }

        isDisplaying = true;
        String nextMessage;

        synchronized (notificationQueue) {
            nextMessage = notificationQueue.poll();
        }

        Platform.runLater(() -> {
            Label label = view.getNotificationLabel();
            label.setText(nextMessage);

            // Adjust the delay based on queue size
            int queueSize;
            synchronized (notificationQueue) {
                queueSize = notificationQueue.size();
            }

            // Dynamic delay: If there are many messages, reduce display time to 2 seconds
            double delay = (queueSize > 5) ? 1.5 : 3.0;

            PauseTransition pause = new PauseTransition(Duration.seconds(delay));
            pause.setOnFinished(event -> {
                Platform.runLater(() -> label.setText("")); // Clear message after delay
                isDisplaying = false;
                processQueue(); // Show the next message after delay
            });
            pause.play();
        });
    }
    /**
     * Resets the selected cards to their default state.
     */
    public void resetCards(){

        while(!view.getCardView().getChosenCardsButtons().isEmpty()){
            view.getCardView().getCardButtons().add(view.getCardView().getChosenCardsButtons().get(0));
            view.getCardView().getCardButtons().get(view.getCardView().getCardButtons().size()-1).setOnAction(e ->
                    playCard(view.getCardView().getCardButtons().get((view.getCardView().getCardButtons().size()-1))));
            view.getCardView().getChosenCardsButtons().remove(0);
        }
        refreshView();
    }



    /**
     * Handles the action when a card is played.
     * @param card The card button that was played.
     */
    private void playCard(Button card) {
        client.debugprint(card.getText()+ " was played");
        if (view.getCardView().getCardButtons().contains(card)) {
            view.getCardView().getCardButtons().remove(card);
            disableChoosenCards();
            view.getCardView().getChosenCardsButtons().add(card);
            card.setOnAction(e -> {
                try {
                    returnCard();
                } catch (IOException ex) {
                    throw new RuntimeException(ex);
                }
            });
            client.getChosenCards().add(card.textProperty());
            refreshView();


            if(view.getCardView().getChosenCardsButtons().size()==5){
                disableCards();
            }
            client.selectedCard(card.getText());

        }
    }

    /**
     * Returns a card to the available pool of cards.
     */
    private void returnCard() throws IOException {

            client.cardUnselected();
            Button card = view.getCardView().getChosenCardsButtons().get(view.getCardView().getChosenCardsButtons().size()-1);
            view.getCardView().getChosenCardsButtons().remove(view.getCardView().getChosenCardsButtons().size()-1);
            view.getCardView().getCardButtons().add(card);
            card.setOnAction(e -> playCard(card)); // Klick-Handler ändern
            client.getChosenCards().remove(card.textProperty());
            refreshView();
            int t=view.getCardView().getChosenCardsButtons().size();
            if(!(t<1)){
            view.getCardView().getChosenCardsButtons().get(t-1).disableProperty().set(false);}

        }


    /**
     * Refreshes the view to reflect any changes in the UI.
     */
    public void refreshView() {
        client.debugprint("refreshing view...");
        // Handkarten aktualisieren
        view.getCardView().getCardRow1().getChildren().clear();
        view.getCardView().getCardRow2().getChildren().clear();
        for (int i = 0; i < view.getCardView().getCardButtons().size(); i++) {
            Button card = view.getCardView().getCardButtons().get(i);
            if (i < 5) {
                view.getCardView().getCardRow1().getChildren().add(card);
            } else {
                view.getCardView().getCardRow2().getChildren().add(card);
            }
        }

        enableUnplayedCards();
        if(view.getCardView().getChosenCardsButtons().isEmpty()){
            for(int i=0; i<view.getCardView().getCardButtons().size(); i++){
                if(view.getCardView().getCardButtons().get(i).getText().equals("Again")){
                    view.getCardView().getCardButtons().get(i).setDisable(true);
                }
            }
        }
        // Gespielte Karten aktualisieren
        view.getCardView().getSelectedCardsBox().getChildren().clear();
        view.getCardView().getSelectedCardsBox().getChildren().addAll(view.getCardView().getChosenCardsButtons());

    }

    /**
     * Displays a reboot popup allowing the user to select a direction for rebooting their player.
     */
    public void rebootPopUp(){
        rebootPopup = new Stage();
        rebootPopup.initOwner(view.getMainStage());  // Das PopUp gehört zum Hauptfenster

        // Layout für das PopUp
        VBox popupLayout = new VBox(10);
        popupLayout.setAlignment(Pos.CENTER);

        // Label und ComboBox für die Auswahl der Figur
        ComboBox<String> rebootComboBox = new ComboBox<>();
        rebootComboBox.getStyleClass().add("combo-box");
        rebootComboBox.getItems().add("TOP");
        rebootComboBox.getItems().add("RIGHT");
        rebootComboBox.getItems().add("BOTTOM");
        rebootComboBox.getItems().add("LEFT");

        rebootComboBox.setValue("Select a reboot Direction");  // Standardwert setzen
        rebootComboBox.getStyleClass().add("combo-box");

        // Button zum Bestätigen der Eingabe
        javafx.scene.control.Button submitButton = new javafx.scene.control.Button("Confirm");
        submitButton.getStyleClass().add("button");

        submitButton.setOnAction(e -> {
            try {
                client.sendRebootDirection(rebootComboBox.getValue());
            } catch (IOException ex) {
                throw new RuntimeException(ex);
            }
            rebootPopup.close();  // PopUp schließen
        });

        // Füge alle Elemente zum Layout hinzu
        popupLayout.getChildren().addAll(view.getStartingPointLabel(), rebootComboBox, submitButton);

        // Setze das Layout und die Szene für das PopUp
        Scene popupScene = new Scene(popupLayout, 350, 200);
        popupScene.getStylesheets().add(getClass().getResource("/styles.css").toExternalForm());
        popupScene.getStylesheets().add("popup");
        rebootPopup.setTitle("Select a direction");
        rebootPopup.setScene(popupScene);
        rebootPopup.show();
    }


    /**
     * Displays a popup for selecting damage cards when damage is incurred.
     * @param cards The list of available cards to select from.
     * @param counter The number of cards the player must select.
     */
    public void selectDamagePopUp(List<String> cards, int counter){
        Stage popup = new Stage();
        popup.initOwner(view.getMainStage());  // Das PopUp gehört zum Hauptfenster
        popup.initModality(Modality.APPLICATION_MODAL);  // Modal Fenster (blockiert den Zugriff zum Hauptfenster)
        // Layout für das PopUp
        VBox popupLayout = new VBox(10);
        popupLayout.setAlignment(Pos.CENTER);
        List<String> selected = new ArrayList<>();

        // Label und ComboBox für die Auswahl der Figur

        for(String s : cards){
            Button b = new Button(s);
            b.getStyleClass().add("card-button");
            popupLayout.getChildren().add(b);
            b.setOnAction(e -> {
                selected.add(s);
                adddmgcounter();
                if(drawdamagecounter==counter){
                    try {
                        client.sendSelectedDamage(selected);
                    } catch (IOException ex) {
                        throw new RuntimeException(ex);
                    }
                    popup.close();
                }
            });
        }



        // Füge alle Elemente zum Layout hinzu
        popupLayout.getChildren().addAll(view.getStartingPointLabel());

        // Setze das Layout und die Szene für das PopUp
        Scene popupScene = new Scene(popupLayout, 350, 200);
        popupScene.getStylesheets().add(getClass().getResource("/styles.css").toExternalForm());
        popupScene.getStylesheets().add("popup");
        popup.setTitle("Select "+counter+ " damage cards");
        popup.setScene(popupScene);
        popup.show();
    }

    /**
     * Disables all unplayed card buttons to prevent them from being selected.
     */
    public void disableUnplayedCards() {
        // Alle Buttons in der Liste cardButtons deaktivieren
        for (Button button : view.getCardView().getCardButtons()) {
            button.setDisable(true);
        }
    }

    /**
     * Disables all chosen card buttons to prevent further interaction.
     */
    public void disableChoosenCards() {
        // Alle Buttons in der Liste chosenCards deaktivieren
        for (Button button : view.getCardView().getChosenCardsButtons()) {
            button.setDisable(true);
        }
    }

    /**
     * Disables all card buttons, both unplayed and chosen.
     */
    public void disableCards(){
        disableChoosenCards();
        disableUnplayedCards();
    }

    /**
     * Enables all unplayed card buttons allowing them to be selected.
     */
    public void enableUnplayedCards() {
        // Alle Buttons in der Liste cardButtons deaktivieren
        for (Button button : view.getCardView().getCardButtons()) {
            button.setDisable(false);
        }
    }

    /**
     * Enables all chosen card buttons allowing them to be interacted with.
     */
    public void enableChoosenCards() {
        // Alle Buttons in der Liste chosenCards deaktivieren
        for (Button button : view.getCardView().getChosenCardsButtons()) {
            button.setDisable(false);
        }
    }

    /**
     * Enables all card buttons, both unplayed and chosen.
     */
    public void enableCards(){
        enableChoosenCards();
        enableUnplayedCards();
    }

    /**
     * Updates the display of the current game phase based on the provided phase index.
     * @param i The index of the current game phase.
     */
    public void updateGamePhase(int i){
        LOGGER.info("Updating game phase to: {}",i);
        if(i==0){
            view.getGamePhaseLabel().textProperty().set("Build Phase");
        } else if(i==1){
            view.getGamePhaseLabel().textProperty().set("Upgrade Phase");
        } else if(i==2){
            view.getGamePhaseLabel().textProperty().set("Programming Phase");
        } else if(i==3){
            view.getGamePhaseLabel().textProperty().set("Activation Phase");
        }
    }


    public void updateCurrentPlayer(String s){
        view.getCurrentPlayerLabel().textProperty().set(s);
    }

    /**
     * Displays a popup to select a starting point from available positions.
     * @param availablePoints A list of available starting positions.
     */
    public void startingPointPopup( List<Position> availablePoints) {
        for(Position p : availablePoints){
            Button button = new Button();
            button.getStyleClass().add("starting-button");

            //get notification tips
            Tooltip tooltip = new Tooltip("Please select a starting point.");
            Tooltip.install(button, tooltip);
            tooltip.getStyleClass().add("tooltip");

            view.getMapView().add(button,p.getX(),p.getY());
            startingpointButtons.add(button);
            button.setOnAction(e -> {
                client.sendStartingpoint(p);
            });
        }
    }

    /**
     * Adds energy markers at specified positions.
     * @param energySpaces List of positions where energy markers should be added.
     */
    public void addEnergyMarkers(List<Position> energySpaces) {
        for (Position position : energySpaces) {
            Button markerButton = new Button();
            markerButton.getStyleClass().add("energy-marker");
            //markerButton.setDisable(true);
            markerButton.setMinSize(12, 12);
            markerButton.setMaxSize(12, 12);
            markerButton.setPrefSize(12, 12);
            markerButton.setAlignment(Pos.TOP_RIGHT);
            markerButton.setMouseTransparent(true);

            Tooltip tooltip = new Tooltip("Energy Space Marker");
            Tooltip.install(markerButton, tooltip);

            view.getMapView().add(markerButton, position.getX(), position.getY());
            markerButton.toFront();
            markerButton.setViewOrder(-1.0);

            int markerId = position.hashCode();
            energyMarkers.put(markerId,markerButton);
            LOGGER.debug("Energy marker added at row,col:({},  {})", position.getX(), position.getY());
        }
    }

    /**
     * Removes a specific energy marker by its ID.
     * @param id The unique identifier of the marker to remove.
     */
    public void removeEnergyMarkers(int id){
        Button markerButton = energyMarkers.get(id);
        if (markerButton != null) {
            LOGGER.info("Changing color of energy marker at ID: {}", id);
            markerButton.setStyle("-fx-background-color: #535353; -fx-border-color: #323232;");
        } else {
            LOGGER.warn("Energy marker ID {} not found!", id);
        }
    }


    /**
     * Retrieves the list of buttons representing available starting points.
     * @return A list of buttons for starting points.
     */
    public List<Button> getStartingPointButtons(){
        return startingpointButtons;
    }

    /**
     * Starts the timer with a specific message indicating the time left.
     */
    public void timerstarted() throws InterruptedException {

        view.getTimerLabel().textProperty().set("Timer has started! 30 seconds left to place");
    }

    /**
     * Stops the timer and displays a notification.
     * @param notification The message to display when the timer stops.
     */
    public void timerstoped(String notification) throws InterruptedException {
        view.getTimerLabel().textProperty().set(notification);
    }

    /**
     * Binds the properties of active cards to the UI elements to display them.
     */
    public void bindActiveCards(){
        ArrayList<StringProperty> ac = client.getActiveCardsCards();
        for(int i=0; i<ac.size(); i++){
            //ac.get(i).bindBidirectional();
        }
    }


    /**
     * Handles the event where a player did not select their cards in time, displaying an error message.
     * @param cards The cards that were automatically placed for the player.
     */
    public void cardsYouGotNow(List<String> cards){
//        for(int i = 0; i < cards.size(); i++){
//            Button button = new Button(cards.get(i));
//            view.getCardView().getChosenCardsButtons().add(button);
//            view.getCardView().getSelectedCardsBox().getChildren().add(button); // getLayout() gibt z.B. einen HBox, VBox oder GridPane zurück
//            refreshView();
//        }
        String r="";
        for(int i = 0; i < cards.size(); i++) {
        r =r +", "+ cards.get(i);
        }
            view.error("You haven't selected your cards in time"+ "You got: "+r);

    }

    /**
     * Retrieves the view component managed by this ViewModel.
     * @return The View component.
     */
    public View getView() {
        return view;
    }

    /**
     * Retrieves the stage used for rebooting the player.
     * @return The Stage used for the reboot popup.
     */
    public Stage getRebootPopup(){
        return rebootPopup;
    }

    /**
     * Retrieves the property that binds to the selected figure.
     * @return The StringProperty for the selected figure.
     */
    public StringProperty getSelectedFigureProperty(){
        return view.selectedFigureProperty();
    }

    /**
     * Disables the play button to prevent it from being used.
     */
    public void disablePlayButton(){
        view.getPlayButton().setDisable(true);
    }

    /**
     * Enables the play button allowing it to be used.
     */
    public void enablePlayButton(){
        view.getPlayButton().setDisable(false);
        LOGGER.debug("play button enabled");
    }

    /**
     * Increments the counter for selected damage cards.
     */
    public void adddmgcounter(){
        drawdamagecounter++;
    }

    /**
     * Retrieves the property that binds to the current player's username.
     * @return The StringProperty for the current player's username.
     */
    public StringProperty getCurrentPlayerProperty() {
        return client.usernameProperty();
    }

    /**
     * Retrieves the property that binds to the current game phase.
     * @return The IntegerProperty for the current game phase.
     */
    public IntegerProperty getGamePhaseProperty() {
        return client.getPhaseProperty();
    }

    public void fireRobotLaser(int figure, Position botPosition) {
        double dir=view.getMapView().getRobots().get(figure).getRotate();

        Direction direction;
        if(dir%360==0){
            direction=Direction.BOTTOM;
            LOGGER.debug("Position of Robot before firing the laser down: {}",botPosition);
            Position checkedPosition = new Position(botPosition.getX(), botPosition.getY()+1);
            Boolean flag =true;
            while(fireable(checkedPosition,direction)&&flag){
                view.getMapView().showLaser(checkedPosition.getX(),checkedPosition.getY(),"vertical");
                if(containsRobot(checkedPosition)){
                    flag=false;
                }
                checkedPosition.setY(checkedPosition.getY()+1);
            }
        } else if (dir%360==90) {
            direction=Direction.LEFT;
            LOGGER.debug("Position of Robot before firing the laser left: {}",botPosition);
            Position checkedPosition = new Position(botPosition.getX()-1, botPosition.getY());
            Boolean flag =true;
            while(fireable(checkedPosition,direction)&&flag){
                view.getMapView().showLaser(checkedPosition.getX(),checkedPosition.getY(),"horizontal");
                if(containsRobot(checkedPosition)){
                    flag=false;
                }
                checkedPosition.setX(checkedPosition.getX()-1);
            }
        } else if (dir%360==180) {
            direction=Direction.TOP;
            LOGGER.debug("Position of Robot before firing the laser up: {}",botPosition);
            Position checkedPosition = new Position(botPosition.getX(), botPosition.getY()-1);
            Boolean flag =true;
            while(fireable(checkedPosition,direction)&&flag){
                view.getMapView().showLaser(checkedPosition.getX(),checkedPosition.getY(),"vertical");
                if(containsRobot(checkedPosition)){
                    flag=false;
                }
                checkedPosition.setY(checkedPosition.getY()-1);
            }
        } else if (dir%360==270) {
            direction=Direction.RIGHT;
            LOGGER.debug("Position of Robot before firing the laser right: {}",botPosition);
            Position checkedPosition = new Position(botPosition.getX()+1, botPosition.getY());
            Boolean flag =true;
            while(fireable(checkedPosition,direction)&&flag){
                view.getMapView().showLaser(checkedPosition.getX(),checkedPosition.getY(),"horizontal");
                LOGGER.info("Firing laser on {},{}", checkedPosition.getX(),checkedPosition.getY());
                if(containsRobot(checkedPosition)){
                    flag=false;
                }
                checkedPosition.setX(checkedPosition.getX()+1);
            }
        } else {
            LOGGER.error("Error getting robot direction");
        }



    }

    public Boolean fireable(Position pos, Direction direction) {
        try{
        for(int i=0; i<client.getMap().get(pos.getX()).get(pos.getY()).size(); i++){
                if(client.getMap().get(pos.getX()).get(pos.getY()).get(i).getType().equals("Wall")&& ((Wall) client.getMap().get(pos.getX()).get(pos.getY()).get(i)).getOrientations().contains(invertDirection(direction).toString().toLowerCase()) ){
                    return false;
                }
        }
        return true;}
        catch(IndexOutOfBoundsException e){
            LOGGER.error("reached map bounds");
            return false;
        }
    }

    public Boolean containsRobot(Position pos) {
        for (Map.Entry<Integer, ImageView> entry : view.getMapView().getRobots().entrySet()) {
            if(entry.getValue().getX()==pos.getX() && entry.getValue().getY()==pos.getY()){
            return true;}
        }
        return false;
    }


    public Direction invertDirection(Direction dir) {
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
}

