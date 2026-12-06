package Client;

import Network.UserData;
import javafx.animation.FadeTransition;
import javafx.animation.Interpolator;
import javafx.animation.ScaleTransition;
import javafx.application.Platform;
import javafx.beans.binding.Bindings;
import javafx.beans.property.SimpleStringProperty;
import javafx.beans.property.StringProperty;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.*;
import javafx.scene.control.*;
import javafx.scene.effect.DropShadow;
import javafx.scene.effect.Glow;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.layout.Background;
import javafx.scene.layout.HBox;
import javafx.scene.layout.StackPane;
import javafx.scene.layout.VBox;
import javafx.scene.paint.Color;
import javafx.scene.text.Font;
import javafx.scene.text.Text;
import javafx.stage.Modality;
import javafx.stage.Stage;
import javafx.util.Duration;

import javafx.scene.media.AudioClip;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

import java.util.HashMap;
import java.util.List;
import java.util.Map;


/**
 * Represents the main view for the game client, handling the layout and interaction
 * of various UI components such as map view, card selection, chat, and player management.
 */
public class View {
    private MapView mapView;
    private ChooseCardView cardView;
    private ChatView chatView;
    private ListView<String> playerListView;
    private Stage mainStage;
    private Stage MapSelectPopUp = new Stage();

    private Button readyButton;
    private Button confirmButtonMapSelect = new Button("Confirm");
    private Button playButton = new Button("Play");

    private StringProperty selectedName = new SimpleStringProperty("Unknown Name");;
    private StringProperty selectedFigure;

    private TextField nameField;
    private static final Logger LOGGER = LogManager.getLogger(View.class);
    private Label currentPlayerLabel;
    private Label gamePhaseLabel;
    private Label figureLabel;
    private Label nameLabel;
    private Label notification;
    private Label startingPointLabel;
    private Label timerLabel;
    private ComboBox<String> mapComboBox = new ComboBox<>();

    // Load background image
    String backgroundStyle = "-fx-background-image: url('/assets/silver_background_1.jpg'); " +
            "-fx-background-size: auto; " +
            "-fx-background-repeat: repeat;";
    //"-fx-background-size: cover;";
    private VBox chooseBox;
    private VBox mapContainer;

    /**
     * Constructor initializes the view by setting up the main stage and configuring all UI components.
     */
    public View() {
        // Initialize the main stage
        mainStage = new Stage();
        mainStage.setTitle("Korrelate");
        selectedName.addListener((obs, oldName, newName) -> {
            Platform.runLater(() ->
                    mainStage.setTitle("Korrelate - Player: " + newName));
            LOGGER.debug( "Player name changed from '" + oldName + "' to '" + newName + "'");
        });
        mainStage.setMinWidth(1024);
        mainStage.setMinHeight(768);

        // Root layout (HBox) with padding and spacing
        HBox rootLayout = new HBox(10);
        rootLayout.setPadding(new Insets(10));

        // Ready button
        readyButton = new Button("Ready");

        // Player list view and scroll pane for players
        playerListView = new ListView<>();
        playerListView.setPrefSize(50, 80); // Adjusted height for better layout
        ScrollPane playerListScroll = new ScrollPane(playerListView);
        playerListScroll.setFitToWidth(true);

        // MapView, ChatView, and ChooseCardView initialization
        mapView = new MapView(10, 13, 56, 56, null);
        chatView = new ChatView();
        cardView = new ChooseCardView();

        // Labels for various UI components
        notification = new Label();
        startingPointLabel = new Label();
        timerLabel = new Label();
        gamePhaseLabel = new Label();
        currentPlayerLabel = new Label();

        // Apply CSS styles to UI elements
        readyButton.getStyleClass().add("button");
        gamePhaseLabel.getStyleClass().add("label");
        timerLabel.getStyleClass().add("label");
        currentPlayerLabel.getStyleClass().add("label");
        playerListView.getStyleClass().add("list-view");
        playButton.getStyleClass().add("button");
        cardView.getStyleClass().add("pane");

        // Adjust player list height and initialize player labels
        currentPlayerLabel = new Label("Current Player: ");
        gamePhaseLabel = new Label("Game Phase: ");

        // Player box containing player list and labels
        VBox playerBox = new VBox(5,
                new Label("Players:"),
                playerListScroll
        );
        playerBox.setPadding(new Insets(15));
        playerBox.getChildren().addAll(
                playerListView,
                currentPlayerLabel,
                gamePhaseLabel
        );
        playerBox.setAlignment(Pos.CENTER_LEFT);

        // Box for card selection
        chooseBox = new VBox(10, cardView);
        chooseBox.setPadding(new Insets(10));

        // Button box containing ready and play buttons
        playButton.setDisable(true);
        HBox buttonBox = new HBox(10, readyButton, playButton);

        // Map container (VBox for MapView)
        mapContainer = new VBox(notification, mapView);
        mapContainer.setAlignment(Pos.CENTER);
        mapContainer.setVisible(false); // Hidden by default
        mapContainer.setManaged(false); // Not included in layout calculations
        mapContainer.getStyleClass().add("pane");

        mapView.setAlignment(Pos.CENTER);
        mapView.prefWidthProperty().bind(mapContainer.widthProperty());
        mapView.prefHeightProperty().bind(mapContainer.heightProperty());

        // Right pane containing controls, cards, and player info, chat

        //VBox chat = new VBox(chatView);
        chatView.setMinHeight(200);
        chatView.setPrefSize(400, 400);
        chatView.setMaxSize(Double.MAX_VALUE, Double.MAX_VALUE);

        chatView.getStyleClass().add("pane");
        cardView.getStyleClass().add("pane");

        playerBox.setPrefHeight(50);

        VBox playerVBox = new VBox(10, playerBox);
        playerVBox.getStyleClass().add("pane");

        notification.getStyleClass().add("notification");
//        notification.setStyle(
////                "-fx-border-color: #aabbd2; "
//                "-fx-border-width: 5; "
//                        + "-fx-padding: 20; "
//                        + "-fx-background-radius: 10; "
//                        + "-fx-border-radius: 10; "
//                        + "-fx-text-fill: #ffffff; "
//                        + "-fx-font-size: 20px;"
//                        + "-fx-background-color: linear-gradient(to bottom, #9966fc, #7e3efc);");

        VBox rightPane = new VBox(10);
        rightPane.setAlignment(Pos.TOP_CENTER);
        rightPane.setPadding(new Insets(5));
        rightPane.prefHeightProperty().bind(mapContainer.heightProperty());
        rightPane.getChildren().addAll(
                buttonBox,
                cardView,
                chatView,
                playerVBox
        );


        // Add mapContainer and rightPane to root layout
        rootLayout.getChildren().addAll(
                mapContainer,
                rightPane
        );
        rootLayout.setAlignment(Pos.CENTER);

        // Apply background style to root layout
        rootLayout.setStyle(backgroundStyle);

        // Main scroll pane wrapping the root layout
        ScrollPane mainScrollPane = new ScrollPane(rootLayout);
        mainScrollPane.setFitToWidth(true);
        mainScrollPane.setFitToHeight(true);

        rootLayout.prefWidthProperty().bind(mainScrollPane.widthProperty());
        rootLayout.prefHeightProperty().bind(mainScrollPane.heightProperty());
        rootLayout.setSpacing(20);
        mapContainer.prefWidthProperty().bind(rootLayout.widthProperty().multiply(0.6)); // MapView
        rightPane.prefWidthProperty().bind(rootLayout.widthProperty().multiply(0.4));    // 40%


        playerListView.prefHeightProperty().bind(rootLayout.heightProperty().multiply(0.3)); // 30%
        mapView.prefWidthProperty().bind(rootLayout.widthProperty().multiply(0.6));         // 60%
        mapView.prefHeightProperty().bind(rootLayout.heightProperty().multiply(0.8));      // 80%

        // Scene setup
        Scene scene = new Scene(mainScrollPane, 1550, 750);

        // Load CSS stylesheet
        //Font.loadFont(getClass().getResourceAsStream("/assets/fonts/RobotoSlab-Bold.ttf"), 14);
        scene.getStylesheets().add(getClass().getResource("/styles.css").toExternalForm());

        // Set the scene for the main stage and display it
        mainStage.setScene(scene);
        mainStage.show();

        // Launch data selection dialog
        selectData(mainStage);
    }


    /**
     * Sets up a login popup to allow players to enter their name and select a figure.
     *
     * @param mainStage The main stage to which the popup will be modal.
     */
    public void selectData(Stage mainStage) {
        Stage popup = new Stage();
        popup.initModality(Modality.APPLICATION_MODAL);
        popup.initOwner(mainStage);

        String[] figureImages = {
                "/assets/Doom_Blitzcrank.png",
                "/assets/Blitzcrank.png",
                "/assets/Battleboss.png",
                "/assets/iBlitzcrank.png",
                "/assets/SuitedUp.png",
                "/assets/Piltover.png",
        };
        String[] figureNames = {"figure0", "figure1", "figure2", "figure3", "figure4", "figure5"};
        int[] currentIndex = {0};

        Label selectFigureTitle = new Label("Welcome!");
        selectFigureTitle.setStyle("-fx-font-size: 16px; -fx-font-weight: bold;");

        nameLabel = new Label("Name:");
        nameField = new TextField();
        //selectedName = new SimpleStringProperty();
        selectedFigure = new SimpleStringProperty();

        nameLabel.getStyleClass().add("form-label");
        nameField.getStyleClass().add("text-field");
        nameField.setPromptText("Set your name here...");

        figureLabel = new Label("Select Your Figure:");
        figureLabel.getStyleClass().add("form-label");

        ComboBox<String> figureComboBox = new ComboBox<>();
        figureComboBox.getItems().addAll("0", "1", "2", "3", "4", "5");
        figureComboBox.setValue("Select");
        figureComboBox.setValue("0");//default
        figureComboBox.getStyleClass().add("combo-box");

        Button submitButton = new Button("Confirm");
        submitButton.setOnAction(e -> {
            //check if the name is empty
            if (nameField.getText().isEmpty()) {
                Alert alert = new Alert(Alert.AlertType.WARNING);
                alert.setTitle("Warning");
                alert.setHeaderText(null);
                alert.setContentText("Please enter your name.");
                alert.showAndWait();
                return;
            }

            //check if the figure is selected
            String figure = figureComboBox.getValue();
            if (figure == null || figure.isEmpty() || figure.equals("Select")) {
                Alert alert = new Alert(Alert.AlertType.WARNING);
                alert.setTitle("Warning");
                alert.setHeaderText(null);
                alert.setContentText("Please select your figure.");
                alert.showAndWait();
                return;
            }

            // Store the entered name and the figure number selected from the dropdown into the properties
            selectedName.set(nameField.getText());
            selectedFigure.set(figureComboBox.getValue());
            popup.close();  // Close the popup window

        });

        VBox leftBox = new VBox(15,
                selectFigureTitle,
                nameLabel, nameField,
                figureLabel, figureComboBox,
                submitButton
        );
        leftBox.setAlignment(Pos.CENTER_LEFT);
        leftBox.setPadding(new Insets(15));
        leftBox.getStyleClass().add("pane");

        ImageView figureView = new ImageView(new Image(figureImages[currentIndex[0]]));
        figureView.setFitHeight(150);
        figureView.setFitWidth(150);
        figureView.setPreserveRatio(true);

        Glow glow = new Glow(0.5);
        figureView.setEffect(glow);

        Button leftArrow = new Button("<");
        Button rightArrow = new Button(">");
        leftArrow.setStyle("-fx-font-size: 14px; -fx-padding: 5 10;");
        rightArrow.setStyle("-fx-font-size: 14px; -fx-padding: 5 10;");

        Label figureNameLabel = new Label(figureNames[currentIndex[0]]);
        figureNameLabel.setStyle("-fx-font-size: 14px; -fx-text-fill: #333333;");

        //<
        leftArrow.setOnAction(e -> {
            currentIndex[0] = (currentIndex[0] - 1 + figureImages.length) % figureImages.length;
            applyFadeEffect(figureView, figureImages[currentIndex[0]]);
            figureNameLabel.setText(figureNames[currentIndex[0]]);
            figureComboBox.setValue(String.valueOf(currentIndex[0]));
        });

        //>
        rightArrow.setOnAction(e -> {
            currentIndex[0] = (currentIndex[0] + 1) % figureImages.length;
            applyFadeEffect(figureView, figureImages[currentIndex[0]]);
            figureNameLabel.setText(figureNames[currentIndex[0]]);
            figureComboBox.setValue(String.valueOf(currentIndex[0]));
        });

        figureComboBox.valueProperty().addListener((observable, oldValue, newValue) -> {
            if (newValue != null && !newValue.equals("Select")) {
                int selectedIndex = Integer.parseInt(newValue);
                currentIndex[0] = selectedIndex;
                figureView.setImage(new Image(figureImages[selectedIndex])); // Update image
                figureNameLabel.setText(figureNames[selectedIndex]);         // Update label
                applyFadeEffect(figureView, figureImages[selectedIndex]);
            }
        });

        HBox imageControlBox = new HBox(20, leftArrow, figureView, rightArrow);
        imageControlBox.setAlignment(Pos.CENTER);

        VBox rightBox = new VBox(10, imageControlBox, figureNameLabel);
        rightBox.setAlignment(Pos.CENTER);
        rightBox.getStyleClass().add("pane");

        HBox boxes = new HBox(30, leftBox, rightBox);
        boxes.setAlignment(Pos.CENTER);

        Image title = new Image("/assets/robotitle.png");
        ImageView titleView = new ImageView(title);
        titleView.setPreserveRatio(true);
        titleView.setFitWidth(600);
        titleView.getStyleClass().add("glow-effect");

        VBox mainContent = new VBox(10, titleView, boxes);
        mainContent.setAlignment(Pos.CENTER);
        mainContent.setPadding(new Insets(20));
        mainContent.setStyle(backgroundStyle);

        Scene popupScene = new Scene(mainContent, 1000, 600);
        popupScene.getStylesheets().add(getClass().getResource("/styles.css").toExternalForm());
        popup.setTitle("Login");
        popup.setScene(popupScene);
        popup.setResizable(false);//fix size
        popup.show();
    }

    /**
     * Applies a fade transition effect when changing the image in an ImageView.
     *
     * @param imageView    The ImageView to apply the effect to.
     * @param newImagePath The path to the new image.
     */
    private void applyFadeEffect(ImageView imageView, String newImagePath) {
        FadeTransition fadeOut = new FadeTransition(Duration.millis(300), imageView);
        fadeOut.setFromValue(1.0);
        fadeOut.setToValue(0.0);

        fadeOut.setOnFinished(e -> {
            imageView.setImage(new Image(newImagePath));
            FadeTransition fadeIn = new FadeTransition(Duration.millis(300), imageView);
            fadeIn.setFromValue(0.0);
            fadeIn.setToValue(1.0);
            fadeIn.play();
        });

        fadeOut.play();
    }

    /**
     * Creates and shows a popup window to alert the user of necessary figure reselection.
     *
     * @param notification The message to display in the popup.
     */
    public void figurePopup(String notification, List<Integer> takenValue) {
        Stage popup = new Stage();
        popup.initModality(Modality.APPLICATION_MODAL);  // Modal Fenster (blockiert den Zugriff zum Hauptfenster)
        popup.initOwner(mainStage);  // Das PopUp gehört zum Hauptfenster

        //Thumbnail for figure images
        Map<String, String> figures = new HashMap<>();
        figures.put("1",  "/assets/Blitzcrank.png");
        figures.put("2","/assets/Battleboss.png");
        figures.put("3","/assets/iBlitzcrank.png");
        figures.put("4","/assets/SuitedUp.png");
        figures.put("5","/assets/Piltover.png");
        figures.put("0","/assets/Doom_Blitzcrank.png");

        ImageView figureView = new ImageView(new Image(figures.get("1")));
        figureView.setFitHeight(150);
        figureView.setPreserveRatio(true);
        figureView.getStyleClass().add("glow-effect");

        // Layout für das PopUp
        VBox popupLayout = new VBox(10);

        // Label und ComboBox für die Auswahl der Figur
        figureLabel = new Label(notification + " Please select a new figure.");
        ComboBox<String> figureComboBox = new ComboBox<>();
        figureComboBox.getItems().clear();
        figureComboBox.setValue("Select a figure");  // Standardwert setzen
         for (int i = 0; i < 6; i++) {
             if (takenValue == null || !takenValue.contains(i)) {
                 figureComboBox.getItems().add(String.valueOf(i));
                 LOGGER.debug("Added {} to Combobox for figure selection, now containing {}", i, figureComboBox.getItems());

//             } else {
//                 for (int j = 0; j <= 5; j++) {
//                     if (!takenValue.contains(j)) {
//                         figureComboBox.getItems().add(String.valueOf(j));
//                         LOGGER.debug("Adding figure: {}", j);
//                     } else {
//                         LOGGER.debug("Skipping figure: {}", j);
//                     }
//                 }
             }
         }

        for (Integer integer : takenValue) {
            LOGGER.debug("Taken value: " + integer);
        }

         //add animation
        figureComboBox.valueProperty().addListener((observable, oldValue, newValue) -> {
            if (newValue != null && figures.containsKey(newValue)) {
                figureView.setImage(new Image(figures.get(newValue)));
                applyFadeEffect(figureView, figures.get(newValue));
            }
        });


         figureComboBox.getStyleClass().add("combo-box");
         figureLabel.getStyleClass().add("form-label");


        // Button zum Bestätigen der Eingabe
        javafx.scene.control.Button submitButton = new javafx.scene.control.Button("Confirm");
        submitButton.getStyleClass().add("button");

        submitButton.setOnAction(e -> {
            //check if the figure is selected
        String figure = figureComboBox.getValue();
        if (figure == null || figure.isEmpty() || figure.equals("Select a figure")) {
            Alert alert = new Alert(Alert.AlertType.WARNING);
            alert.setTitle("Warning");
            alert.setHeaderText(null);
            alert.setContentText("Please select your figure.");
            alert.showAndWait();
            return;
        }

        // Store the entered name and the figure number selected from the dropdown into the properties
        selectedName.set(nameField.getText());
        selectedFigure.set(figureComboBox.getValue());
        popup.close();  // Close the popup window

        });

        // Füge alle Elemente zum Layout hinzu
        popupLayout.getChildren().addAll(figureLabel, figureComboBox, figureView, submitButton);
        popupLayout.getStyleClass().add("popup");

        // Setze das Layout und die Szene für das PopUp
        Scene popupScene = new Scene(popupLayout, 500, 350);
        popupScene.getStylesheets().add(getClass().getResource("/styles.css").toExternalForm());
        popup.setTitle("Select a figure");
        popup.setScene(popupScene);
        popup.show();
    }


    /**
     * Sets up the map selection interface with available maps.
     *
     * @param maps A list of map names to display in the dropdown.
     */
    public void setMap(List<String> maps) {

        Platform.runLater(() -> {

            //close the existing popup if its already shown
            if (MapSelectPopUp.isShowing()) {
                MapSelectPopUp.hide();
            }

            Map<String, String> mapThumbnails = new HashMap<>();
            mapThumbnails.put("DizzyHighway", "/assets/dizzy-highway.png");
            mapThumbnails.put("Extra Crispy", "/assets/extra-crispy.png");
            mapThumbnails.put("Lost Bearings", "/assets/lost-bearings.png");
            mapThumbnails.put("Death Trap", "/assets/death-trap.png");

            // Layout für das Popup
            VBox popupLayout = new VBox(10);
            popupLayout.setAlignment(Pos.CENTER);
            popupLayout.setPadding(new Insets(10));
            //popupLayout.setStyle(backgroundStyle);

            // Label zur Erklärung des Dropdown-Menüs
            Label selectMapLabel = new Label("Select a Map:");
            selectMapLabel.getStyleClass().add("form-label");

            //style
            mapComboBox.getStyleClass().add("combo-box");

            // Dropdown-Menü für die Auswahl der Karten
            mapComboBox.getItems().clear();
            mapComboBox.getItems().addAll(maps); // Hinzufügen der Karten zur Dropdown-Liste
            if (!maps.isEmpty()) {
                mapComboBox.setValue(maps.get(0)); // Standardwert setzen, wenn die Liste nicht leer ist
            }

            //Image view for maps
            ImageView thumbnailView = new ImageView();
            thumbnailView.setFitWidth(250);
            thumbnailView.setPreserveRatio(true);
            thumbnailView.getStyleClass().add("glow-effect");
            thumbnailView.setImage(new Image(mapThumbnails.get("DizzyHighway")));

            //add animation
            mapComboBox.valueProperty().addListener((observable, oldValue, newValue) -> {
                if (newValue != null && mapThumbnails.containsKey(newValue)) {
                    applyFadeEffect(thumbnailView, mapThumbnails.get(newValue));
                }
            });

            // Elemente zum Layout hinzufügen
            popupLayout.getChildren().addAll(selectMapLabel, mapComboBox, thumbnailView, confirmButtonMapSelect);
            popupLayout.getStyleClass().add("pane");

            // Layout und Szene für das Popup setzen
            if (!MapSelectPopUp.isShowing()) {
                Scene popupScene = new Scene(popupLayout, 500, 350);
                popupScene.getStylesheets().add(getClass().getResource("/styles.css").toExternalForm());
                MapSelectPopUp.setTitle("Map Selection");
                MapSelectPopUp.setScene(popupScene);
            }

            MapSelectPopUp.show(); // Popup anzeigen und warten
        });


    }


    /**
     * Adds a player's data to the player list view.
     *
     * @param player The player data to add.
     */
    public void addPlayer(UserData player) {
        //thisPlayer just joined, add him
        playerListView.getItems().add(formatPlayerInfo(player));
        setEnergy(player.getId(), 5); //Energy Start Value set as 5
    }


    public void setEnergy(int ID, int energy) {
        for (int i = 0; i < playerListView.getItems().size(); i++) {
            String item = playerListView.getItems().get(i);
            if (item.contains("ID:" + ID)) {
                // Ersetze den bestehenden Energy-Wert oder füge ihn hinzu, falls noch nicht vorhanden
                String updatedItem;
                if (item.matches(".*\\| Energy: \\d+.*")) {
                    updatedItem = item.replaceAll("\\| Energy: \\d+", "| Energy: " + energy);
                } else {
                    updatedItem = item + " | Energy: " + energy;
                }

                int finalI = i;
                Platform.runLater(() -> playerListView.getItems().set(finalI, updatedItem));
                break;
            }
        }
    }


    /**
     * Removes a player's data from the player list view.
     *
     * @param playerId The player data to remove.
     */
    public void removePlayer(int playerId) {
        String playerEntryToRemove = null;

        for (String playerEntry : playerListView.getItems()) {
            //find the player
            if (playerEntry.matches(".*\\| ID:" + playerId + ".*")) {
                playerEntryToRemove = playerEntry;
                break;
            }
        }

        if (playerEntryToRemove != null) {
            LOGGER.info("Removing player from UI: {}", playerEntryToRemove);
            playerListView.getItems().remove(playerEntryToRemove);
        } else {
            LOGGER.warn("Player with ID {} not found in player list view.", playerId);
        }
    }


    /**
     * Displays an error message in a popup window.
     *
     * @param message The error message to display.
     */
    public void error(String message) {
        //Pop up window with error message
        Platform.runLater(() -> {
            Alert alert = new Alert(Alert.AlertType.ERROR);
            alert.setTitle("Error");
            alert.setHeaderText("An error occurred");
            alert.setContentText(message);
            alert.showAndWait();
        });


    }

    /**
     * Displays a game over message declaring the winner.
     *
     * @param winner The name of the winning player.
     */
    public void hasWon(String winner) {
        Platform.runLater(() -> {
            Stage winPopup = new Stage();
            winPopup.initModality(Modality.APPLICATION_MODAL);
            winPopup.setResizable(false);
            winPopup.setTitle("Game Over");

            ImageView trophyView = new ImageView(new Image(getClass().getResource("/assets/trophy.png").toExternalForm()));
            trophyView.setFitWidth(200);
            trophyView.setFitHeight(200);
            trophyView.setPreserveRatio(true);
            trophyView.getStyleClass().add("glow-effect");

            ImageView confetti = new ImageView(new Image(getClass().getResource("/assets/confetti2.gif").toExternalForm()));
            confetti.setFitWidth(600);
            confetti.setFitHeight(400);
            confetti.setPreserveRatio(false);

            Label winLabel = new Label(winner + " has won! Congratulations!");
            winLabel.getStyleClass().add("win");

            VBox layout = new VBox(20, trophyView, winLabel);
            layout.setMaxSize(500, 300);
            layout.setAlignment(Pos.CENTER);
            layout.setStyle(
                    "-fx-background-color: rgb(255,255,255,0.8); " +
                            "-fx-padding: 30px; " +
                            "-fx-border-radius: 15px; " +
                            "-fx-background-radius: 15px;"
            );

            StackPane root = new StackPane();
            root.setStyle(backgroundStyle);
            root.getChildren().addAll(layout, confetti);
            StackPane.setAlignment(layout, Pos.CENTER);

            Scene scene = new Scene(root, 750, 400);
            scene.getStylesheets().add(getClass().getResource("/styles.css").toExternalForm());
            winPopup.setScene(scene);

            //fadeIn animation for window
            FadeTransition fadeIn = new FadeTransition(Duration.millis(800), layout);
            fadeIn.setFromValue(0);
            fadeIn.setToValue(1);
            fadeIn.play();

            //scale animation for trophy
            ScaleTransition scaleTrophy = new ScaleTransition(Duration.millis(1000), trophyView);
            scaleTrophy.setFromX(0.2);
            scaleTrophy.setFromY(0.2);
            scaleTrophy.setToX(1);
            scaleTrophy.setToY(1);
            scaleTrophy.setInterpolator(Interpolator.EASE_OUT);
            scaleTrophy.play();

            //sound
            AudioClip winSound = new AudioClip(getClass().getResource("/assets/victory.mp3").toExternalForm());
            winSound.play();
            winPopup.show();
        });
    }


    /**
     * Retrieves the TextField used for name input.
     *
     * @return The TextField for name input.
     */
    public TextField getNameField() {
        return nameField;
    }

    /**
     * Retrieves the Label associated with figure selection.
     *
     * @return The Label displaying figure selection instructions.
     */
    public Label getFigureLabel() {
        return figureLabel;
    }

    /**
     * Retrieves the Label associated with name input.
     *
     * @return The Label displaying name input instructions.
     */
    public Label getNameLabel() {
        return nameLabel;
    }

    /**
     * Retrieves the 'Ready' button.
     *
     * @return The Button used to indicate readiness.
     */
    public Button getReadyButton() {
        return readyButton;
    }

    /**
     * Retrieves the ChatView component.
     *
     * @return The ChatView managing chat interactions.
     */
    public ChatView getChatView() {
        return chatView;
    }

    /**
     * Retrieves the ChooseCardView component.
     *
     * @return The ChooseCardView for card selection.
     */
    public ChooseCardView getCardView() {
        return cardView;
    }

    /**
     * Retrieves the button used to confirm map selection.
     *
     * @return The Button used to confirm the selected map.
     */
    public Button getConfirmButtonMapSelect() {
        return confirmButtonMapSelect;
    }

    /**
     * Retrieves the 'Play' button.
     *
     * @return The Button used to start the game.
     */
    public Button getPlayButton() {
        return playButton;
    }

    /**
     * Retrieves the stage used for map selection.
     *
     * @return The Stage displaying the map selection UI.
     */
    public Stage getMapSelectPopUp() {
        return MapSelectPopUp;
    }

    /**
     * Retrieves the ComboBox used for map selection.
     *
     * @return The ComboBox containing available maps.
     */
    public ComboBox<String> getMapComboBox() {
        return mapComboBox;
    }

    /**
     * Retrieves the Label used to display notifications.
     *
     * @return The Label used for showing various notifications.
     */
    public Label getNotificationLabel() {
        return notification;
    }

    /**
     * Retrieves the MapView component.
     *
     * @return The MapView displaying the game map.
     */
    public MapView getMapView() {
        return mapView;
    }


    /**
     * Retrieves the Label that displays the starting point.
     *
     * @return The Label showing the selected starting point.
     */
    public Label getStartingPointLabel() {
        return startingPointLabel;
    }

    /**
     * Retrieves the Label displaying the current game phase.
     *
     * @return The Label showing the current phase of the game.
     */
    public Label getGamePhaseLabel() {
        return gamePhaseLabel;
    }

    /**
     * Retrieves the main stage of the application.
     *
     * @return The primary Stage of the app.
     */
    public Stage getMainStage() {
        return mainStage;
    }

    /**
     * Retrieves the Label that displays the timer.
     *
     * @return The Label showing the countdown timer.
     */
    public Label getTimerLabel() {
        return timerLabel;
    }

    /**
     * Retrieves the VBox containing card selection components.
     *
     * @return The VBox organizing the card selection view.
     */
    public VBox getChooseBox() {
        return chooseBox;
    }

    /**
     * Retrieves the VBox that contains the map view.
     *
     * @return The VBox organizing the map display.
     */
    public VBox getMapContainer() {
        return mapContainer;
    }

    /**
     * Formats player information for display in the player list.
     *
     * @param player The UserData containing player details.
     * @return A formatted string with player information.
     */
    private String formatPlayerInfo(UserData player) {
        return "Name: " + player.getName() + " | Figure: " + player.getFigure() + " | ID:" + player.getId();
    }

    /**
     * Retrieves the property for the selected player name.
     *
     * @return The property binding to the selected name.
     */
    public StringProperty selectedNameProperty() {
        return selectedName;
    }

    /**
     * Retrieves the property for the selected figure.
     *
     * @return The property binding to the selected figure.
     */
    public StringProperty selectedFigureProperty() {
        return selectedFigure;
    }


    public Label getCurrentPlayerLabel() {
        return currentPlayerLabel;
    }
}