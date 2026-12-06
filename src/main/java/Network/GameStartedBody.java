package Network;
import Game.Field;

import java.util.LinkedList;
import java.util.List;

public class GameStartedBody extends MessageBody {
    private int energy;
    private LinkedList<List<List<Field>>> gameMap;

    public GameStartedBody(int energy, LinkedList<List<List<Field>>> gameMap) {
        this.energy = energy;
        this.gameMap = gameMap;
    }

    public int getEnergy() {
        return energy;
    }

    public void setEnergy(int energy) {
        this.energy = energy;
    }

    public LinkedList<List<List<Field>>> getGameMap() {
        return gameMap;
    }

    public void setGameMap(LinkedList<List<List<Field>>> gameMap) {
        this.gameMap = gameMap;
    }
}
