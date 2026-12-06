package Network;

import java.util.List;

public class TimerEndedBody extends MessageBody {
    private List<Integer> clientIDs;

    public TimerEndedBody(List<Integer> clientIDs) {
        this.clientIDs = clientIDs;
    }

    public List<Integer> getClientIDs() {
        return clientIDs;
    }

    public void setClientIDs(List<Integer> clientIDs) {
        this.clientIDs = clientIDs;
    }
}
