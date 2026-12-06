package Client;

import javafx.beans.property.ObjectProperty;
import javafx.beans.property.SimpleObjectProperty;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.layout.HBox;
import javafx.scene.layout.VBox;

import java.util.ArrayList;
import java.util.List;

/**
 * A visual component for selecting cards within a JavaFX application.
 * This class manages the display and interaction of a set of selectable card buttons,
 * allowing the user to choose a subset of these cards.
 */
public class SelectedCardsView extends VBox {

    private static final int TOTAL_CARDS = 9;
    private static final int CARDS_TO_SELECT = 5;

    private HBox cardRow1;
    private HBox cardRow2;
    private HBox selectedCardsBox;
    private Button confirmButton;
    private Button resetButton;

    private ObjectProperty<List<String>> chosenCards;
    private List<Button> cardButtons;
    private Label instructionLabel;

    private Runnable onConfirm;

    /**
     * Constructs a new instance of the SelectedCardsView, setting up the layout and interactive components.
     */
    public SelectedCardsView() {
        chosenCards = new SimpleObjectProperty<>(new ArrayList<>());
        cardButtons = new ArrayList<>();

        instructionLabel = new Label("Choose " + CARDS_TO_SELECT + " cards in order:");

        // 9 cards for hand
        cardRow1 = new HBox(5);
        cardRow2 = new HBox(5);
        cardRow1.setAlignment(Pos.CENTER);
        cardRow2.setAlignment(Pos.CENTER);

        for (int i = 1; i <= TOTAL_CARDS; i++) {
            Button cardButton = new Button("Card " + i);
            cardButton.setPrefSize(80, 100);
            cardButtons.add(cardButton);

            if (i <= 5) {
                cardRow1.getChildren().add(cardButton);
            } else {
                cardRow2.getChildren().add(cardButton);
            }
        }

        selectedCardsBox = new HBox(5);
        selectedCardsBox.setAlignment(Pos.CENTER);
        selectedCardsBox.setPadding(new Insets(10));
        Label selectedLabel = new Label("Selected:");
        VBox selectedContainer = new VBox(5, selectedLabel, selectedCardsBox);
        selectedContainer.setAlignment(Pos.CENTER);

        confirmButton = new Button("Confirm");
        confirmButton.setDisable(true); // refuse until 5 cards are chosen
        confirmButton.setOnAction(e -> {
            if (onConfirm != null) {
                onConfirm.run();
            }
        });




        this.setSpacing(20);
        this.setAlignment(Pos.CENTER);
        this.setPadding(new Insets(20));

        this.getChildren().addAll(instructionLabel, cardRow1, cardRow2, selectedContainer);
    }







    /**
     * Sets the action to perform when the confirm button is clicked.
     *
     * @param onConfirm The runnable to execute upon confirmation.
     */
    public void setOnConfirm(Runnable onConfirm) {
        this.onConfirm = onConfirm;
    }

    /**
     * Returns the confirm button for additional configuration or use outside this component.
     *
     * @return The confirm button.
     */
    public Button getConfirmButton() {
        return confirmButton;
    }

    /**
     * Provides access to the list of card buttons for additional manipulation or setup.
     *
     * @return A list of all card buttons.
     */
    public List<Button> getCardButtons() {
        return cardButtons;
    }

    /**
     * Returns the property for tracking changes to the chosen cards.
     *
     * @return The property representing the list of chosen cards.
     */
    public ObjectProperty<List<String>> chosenCardsProperty() {
        return chosenCards;
    }
}

