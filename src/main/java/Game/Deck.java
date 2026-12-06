package Game;

import java.util.*;
/**
 * The Deck class represents a collection of cards used in the game.
 * It supports drawing cards, adding cards to the deck, shuffling, and retrieving the size of the deck.
 */
public class Deck {
    private Stack<Card> stack;

    /**
     * Draws (removes) and returns the top card from the deck.
     *
     * @return The card at the top of the stack.
     */
    public Card draw(){
        return stack.pop();
    }

    /**
     * Adds a card to the deck.
     *
     * @param card The card to be added to the deck.
     */
    public void add(Card card){
        stack.add(card);
    }

    /**
     * Shuffles the cards in the deck, randomly reordering them.
     */
    public void shuffle(){
        Collections.shuffle(stack);
    }

    /**
     * Returns the number of cards currently in the deck.
     *
     * @return The size of the deck (number of cards).
     */
    public int getSize(){
        return stack.size();
    }

    /**
     * Adds all cards from another deck to this deck and shuffles the combined deck.
     *
     * @param addedDeck The deck whose cards are to be added to this deck.
     */
    public void addDeck(Deck addedDeck){
        for(int i=0; i<addedDeck.getSize(); i++){
            add(addedDeck.draw());
        }
        shuffle();
    }

}
