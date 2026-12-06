package Client;
import javafx.beans.binding.Bindings;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.control.*;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.layout.*;

import java.util.ArrayList;
import java.util.List;

/**
 * ChooseCardView manages a visual selection of cards for players in a game. This class displays cards in two rows,
 * tracks selected cards, and supports interactive card selection. It dynamically adjusts its appearance using
 * custom styling and binding to improve user interaction and experience.
 */
public class ChooseCardView extends VBox {

    static final int TOTAL_CARDS = 9;
    static final int CARDS_TO_SELECT = 5;

    private HBox cardRow1;
    private HBox cardRow2;
    private HBox selectedCardsBox;
    private List<Button> chosenCards;
    private List<Button> cardButtons;
    private Label instructionLabel;


    /**
     * Constructs a ChooseCardView, initializing the user interface components and layout.
     */
    public ChooseCardView() {
        chosenCards = new ArrayList<>();
        cardButtons = new ArrayList<>();
        instructionLabel = new Label("Choose " + CARDS_TO_SELECT + " cards in order:");
        instructionLabel.getStyleClass().add("label");

        // 9 cards for hand
        cardRow1 = new HBox(10);
        cardRow2 = new HBox(10);
        cardRow1.setAlignment(Pos.CENTER);
        cardRow2.setAlignment(Pos.CENTER);


        selectedCardsBox = new HBox(10);
        selectedCardsBox.setAlignment(Pos.CENTER);
        selectedCardsBox.setPadding(new Insets(10));

        Label selectedLabel = new Label("Selected:");
        VBox selectedContainer = new VBox(10, selectedLabel, selectedCardsBox);
        selectedContainer.setAlignment(Pos.CENTER);

        this.setSpacing(20);
        this.setAlignment(Pos.CENTER);
        this.setPadding(new Insets(20));

        this.getChildren().addAll(instructionLabel, cardRow1, cardRow2, selectedContainer);
    }
    /**
     * Creates a card button with specified text.
     *
     * @param text the text to display on the card button.
     * @return the newly created card button.
     */
    public Button createCardButton(String text) {

        Button cardButton = new Button(text);
        cardButton.getStyleClass().add("card-button");
        cardButton.setPrefSize(200, 150); // initial size
        cardButton.setMinSize(100, 100);
        cardButton.setWrapText(true);

//        Label textLabel = new Label(text);
//        textLabel.setWrapText(true);
//        textLabel.setAlignment(Pos.CENTER);
//        textLabel.setMaxWidth(cardButton.getPrefWidth() - 20);
//
//        // dynamic change of font size
//        textLabel.prefWidthProperty().bind(cardButton.widthProperty().subtract(10));
//        textLabel.styleProperty().bind(
//                Bindings.concat("-fx-font-size: ", Bindings.divide(cardButton.widthProperty(), 10).asString(), "px;")
//        );


        return cardButton;
    }

    /**
     * Returns the box that contains the selected cards.
     *
     * @return the HBox containing the selected cards.
     */
    public HBox getSelectedCardsBox() {
        return selectedCardsBox;
    }



    /**
     * Retrieves the list of all card buttons.
     *
     * @return a list of buttons representing all the cards.
     */
    public List<Button> getCardButtons() {
        return cardButtons;
    }

    /**
     * Retrieves the list of buttons for the cards that have been selected.
     *
     * @return a list of buttons representing the selected cards.
     */
    public List<Button> getChosenCardsButtons() {
        return chosenCards;
    }

    /**
     * Retrieves the HBox that contains the card buttons for the first row.
     *
     * @return the HBox containing the first row of card buttons.
     */
    public HBox getCardRow1() {
        return cardRow1;
    }

    /**
     * Retrieves the HBox that contains the card buttons for the second row.
     *
     * @return the HBox containing the second row of card buttons.
     */
    public HBox getCardRow2() {
        return cardRow2;
    }

}


