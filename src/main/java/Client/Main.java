package Client;

import javafx.application.Application;
import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Label;
import javafx.scene.layout.VBox;
import javafx.stage.Modality;
import javafx.stage.Stage;

import java.io.IOException;

/**
 * The main entry point for the JavaFX application. This class extends {@link Application} and
 * is responsible for setting up and launching the primary stage of the application.
 */
public class Main extends Application {
    /**
     * Starts the primary stage of the JavaFX application. This method is called after the application
     * has been launched. It initializes the main client interface and sets up error handling.
     *
     * @param primaryStage The primary window for this application, onto which the application scene can be set.
     */
    @Override
    public void start(Stage primaryStage) {
        try {
            // Initialize the Client
            //Client client = new Client();


            Stage popup = new Stage();
            popup.initModality(Modality.APPLICATION_MODAL);  // Modal Fenster (blockiert den Zugriff zum Hauptfenster)

            // Layout für das PopUp
            VBox popupLayout = new VBox(10);
            popupLayout.setAlignment(Pos.CENTER);

            // Label und ComboBox für die Auswahl der Figur
            Label notificationLabel = new Label("Please select a Client or AI");
            ComboBox<String> ComboBox = new ComboBox<>();
            ComboBox.getItems().addAll("Client", "Random-AI", "Bissi weniger random AI");
            ComboBox.setValue("Client");  // Standardwert setzen

            // Button zum Bestätigen der Eingabe
            javafx.scene.control.Button submitButton = new javafx.scene.control.Button("Confirm");
            submitButton.setOnAction(e -> {
                try {
                    if (ComboBox.getValue().equals("Bissi weniger random AI")) {
                        ImprovedAi improvedAi = new ImprovedAi("Bissi weniger radnom AI");
                        improvedAi.run();
                    } else if (ComboBox.getValue().equals("Random-AI")) {
                        Client_Ai cAi = new Client_Ai("Random-AI");
                        cAi.run();
                    } else {
                        Client client = new Client();
                    }
                } catch (IOException ex) {
                    throw new RuntimeException(ex);
                }
                popup.close();  // PopUp schließen
            });

            // Füge alle Elemente zum Layout hinzu
            popupLayout.getChildren().addAll(notificationLabel, ComboBox, submitButton);

            // Setze das Layout und die Szene für das PopUp
            Scene popupScene = new Scene(popupLayout, 350, 200);
            popupScene.getStylesheets().add(getClass().getResource("/styles.css").toExternalForm());
            popup.setTitle("Select a Client");
            popup.setScene(popupScene);
            popup.show();

        } catch (Exception e) {
            e.printStackTrace();
            System.exit(1); // Exit the application if initialization fails
        }
    }
    /**
     * The main method to launch the JavaFX application. This method is the entry point
     * for the JavaFX launch process, which internally calls the {@link #start} method.
     *
     * @param args Command line arguments passed to the application.
     */
    public static void main(String[] args) {
        launch(args); // Launch the JavaFX application
    }
}