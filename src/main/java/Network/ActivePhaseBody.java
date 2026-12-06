package Network;

public class ActivePhaseBody extends MessageBody {
    private int phase;

    public ActivePhaseBody(int phase) {

        this.phase = phase;
    }

    public int getPhase() {

        return phase;
    }

    public void setPhase(int phase) {

        this.phase = phase;
    }
}
