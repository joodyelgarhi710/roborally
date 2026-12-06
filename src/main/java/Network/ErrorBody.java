package Network;

public class ErrorBody extends MessageBody {
    private String error;

    public ErrorBody(String error) {
        this.error = error;
    }

    public String getError() {
        return error;
    }

     //braucht es dann nicht
    public void setError(String error) {
        this.error = error;
    }
}
