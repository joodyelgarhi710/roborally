package Game;
/**
 * The {@code PlayerDistance} class represents the distance of a player from a specific point.
 * It associates a {@code Player} object with a corresponding distance value.
 */
public class PlayerDistance {
    private Player player;
    private int distance;

    public PlayerDistance(Player player , int distance){
        this.player = player;
        this.distance = distance;
    }

    public int getDistance(){
        return distance;
    }

    public Player getPlayer(){
        return player;
    }
}
