package Network;

import Game.Position;

public class AnimationBody extends MessageBody {
    private String animationType;
    private Position position;

    public AnimationBody(String animationType) {
        this.animationType = animationType;
    }

    public String getAnimationType() {
        return animationType;
    }

    public void setAnimationType(String type) {
        this.animationType = animationType;
    }

    public Position getPosition() {
        return position;
    }
    public void setPosition(Position position) {
        this.position = position;
    }
}
