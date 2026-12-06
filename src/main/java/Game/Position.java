package Game;

import java.util.Objects;
/**
 * The {@code Position} class represents a coordinate in a two-dimensional space.
 * It is used to store and manipulate the x and y coordinates of objects on the game board.
 */
public class Position {
    private int x;
    private int y;

    public Position(int x, int y){
        this.x=x;
        this.y=y;
    }

    public int getX(){
        return x;
    }

    public void setX(int x){
        this.x=x;
    }

    public int getY(){
        return y;
    }

    public void setY(int y) {
        this.y = y;
    }

    @Override
    public String toString(){
        return "(" + x + ", "+ y+ ")";
    }

    @Override
    public boolean equals(Object obj) {
        if (this == obj) return true;
        if (obj == null || getClass() != obj.getClass()) return false;
        Position position = (Position) obj;
        return x == position.x && y == position.y;
    }

    // Override hashCode to match equals
    @Override
    public int hashCode() {
        return Objects.hash(x, y);
    }
}
