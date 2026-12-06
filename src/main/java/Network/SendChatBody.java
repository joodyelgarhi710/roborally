package Network;
//toDo: Je nach art des sendens, unterschiedliche erzeugung
public class SendChatBody extends MessageBody {
    private String message;
    private int to;

    public SendChatBody(String message, int to) {
        this.message = message;
        this.to = to;
    }

    public String getMessage() {
        return message;
    }

    public void setMessage(String message) {
        this.message = message;
    }

    public int getTo() {
        return to;
    }

    public void setTo(int to) {
        this.to = to;
    }
}
