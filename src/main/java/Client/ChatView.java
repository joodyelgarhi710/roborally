package Client;

import javafx.application.Platform;
import javafx.collections.ListChangeListener;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.layout.BorderPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.VBox;
import javafx.stage.Modality;
import javafx.stage.Stage;

/**
 * Represents a chat view window in a JavaFX application.
 * This class manages the UI components necessary for displaying and sending messages.
 */

public class ChatView extends VBox {

    private ListView<String> messageListView;  // Chat-Nachrichtenanzeige
    private TextField messageInputField;       // Eingabefeld für Nachrichten
    private Button sendButton;                 // Senden-Button

    /**
     * Constructs a new ChatView attached to the provided stage.
     */
    public ChatView() {
//        Stage chatStage = new Stage();
//        chatStage.initModality(Modality.NONE);  // Nicht modal, damit es parallel genutzt werden kann
//        chatStage.initOwner(ownerStage);
//        chatStage.setTitle("Chat");

        // Layout für das Chat-Fenster
        this.setPadding(new Insets(10));

        // ListView zur Anzeige der Nachrichten
        messageListView = new ListView<>();
        VBox.setVgrow(messageListView, Priority.ALWAYS);
        messageListView.setCellFactory(listView -> new ListCell<>() {
            @Override
            protected void updateItem(String item, boolean empty) {
                super.updateItem(item, empty);

                if (empty || item == null) {
                    setText(null);
                    setStyle(null);
                } else {
                    setText(item);

                    if (item.startsWith("[SELF]")) {
                        setStyle("-fx-background-color: #d4f8e8; -fx-text-fill: #2a5934; -fx-padding: 5px;");
                    } else if (item.startsWith("[OTHER]")) {
                        setStyle("-fx-background-color: #dbe8ff; -fx-text-fill: #3a4b6d; -fx-padding: 5px;");
                    } else {//private message
                        setStyle("-fx-background-color: #dbe8ff; -fx-text-fill: #3a4b6d; -fx-padding: 5px;");

                    }
                }
            }
        });

        messageListView.getItems().add("To send a private message, start your message with '@username:'.");
        //update to latest text
        messageListView.getItems().addListener((ListChangeListener<String>) change -> {
            while (change.next()) {
                if (change.wasAdded()) {
                    Platform.runLater(() -> {
                        messageListView.layout();
                        messageListView.scrollTo(messageListView.getItems().size() - 1);
                    });
                }
            }
        });

        // Eingabezeile unten mit TextField und Send-Button
        messageInputField = new TextField();
        messageInputField.getStyleClass().add("text-field");
        messageInputField.setPromptText("Type your message...(e.g. @username: Hello for private message)");

        sendButton = new Button("Send");
        sendButton.getStyleClass().add("button");
        sendButton.setOnAction(e -> sendMessage());

        HBox inputBox = new HBox(10, messageInputField, sendButton);
        inputBox.setPadding(new Insets(10));
        inputBox.setAlignment(Pos.CENTER);
        HBox.setHgrow(messageInputField, Priority.ALWAYS);

        sendButton.prefHeightProperty().bind(messageInputField.heightProperty());

        this.getChildren().addAll(messageListView, inputBox);
        this.getStylesheets().add(getClass().getResource("/styles.css").toExternalForm());//css style
    }

    /**
     * Sends a message typed in the messageInputField to the messageListView.
     */
    private void sendMessage() {
        String message = messageInputField.getText();
        if (message != null && !message.isEmpty()) {
            messageListView.getItems().add("You " + message);
            messageInputField.clear();
        }
    }

    /**
     * Adds a formatted message to the chat.
     * @param senderName the name of the sender
     * @param message the message content
     * @param isSelf flag indicating if the sender is the user itself
     */
    public void addMessageToChat(String senderName, String message, boolean isSelf) {
        String formattedMessage = (isSelf ? "[SELF] " : "[OTHER] ") + senderName + message;

        messageListView.getItems().add(formattedMessage);
    }

    /**
     * Gets the message list view component.
     * @return the ListView component displaying messages
     */
    public ListView<String> getMessageListView() {
        return messageListView;
    }

    /**
     * Gets the send button component.
     * @return the Button used to send messages
     */
    public Button getSendButton() {
        return sendButton;
    }

    /**
     * Gets the message input field component.
     * @return the TextField used for inputting messages
     */
    public TextField getMessageInputField() {
        return messageInputField;
    }
}

