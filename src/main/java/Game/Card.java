package Game;
/**
 * The {@code Card} class represents an abstract base class for all game cards.
 * Each card has a type and a value, and it defines an abstract method for execution
 * that must be implemented by subclasses.
 */
public abstract class Card {
     private CardType type;
     private String value;

     public abstract void execute(Robot robot);

     public CardType getType() {
          return type;
     }

     public String getValue() {
          return value;
     }
}
