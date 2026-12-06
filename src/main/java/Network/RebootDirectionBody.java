package Network;

import Game.Direction;

public class RebootDirectionBody extends MessageBody {
    private Direction direction;

    public RebootDirectionBody(String direction) {
        this.direction = Direction.valueOf(direction);
    }



    public Direction getDirection() {
        return direction;
    }

    public void setDirection(Direction direction) {
        this.direction=direction;
    }

}

