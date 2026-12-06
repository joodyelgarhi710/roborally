package Network;

public class SetStatusBody extends MessageBody{
    private Boolean ready;

    public SetStatusBody(Boolean ready){
        this.ready=ready;
    }
    public Boolean getReady() {
        return ready;
    }

    public void setReady(Boolean ready) {
        this.ready = ready;
    }
}
