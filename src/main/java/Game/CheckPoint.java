package Game;
/**
 * The {@code CheckPoint} class represents a checkpoint on the game board.
 * A checkpoint is associated with a specific number and position.
 */
public class CheckPoint implements BoardElements {

    private int number;
    private Position position;


    public CheckPoint(int number,Position position){
        this.number=number;
        this.position=position;

    }

    public int getNumber(){
        return number;
    }

    public Position getPosition(){
        return position;
    }



    @Override
    public String toString(){
        return "CheckPoint " + number + " at "+ position;
    }



}
