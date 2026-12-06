package Network;
/**
 * Represents a message exchanged between the server and clients in the game.
 *
 * <p>A message consists of a type, a body containing the message content,
 * and an optional sender. It is a generic class that supports various
 * types of message bodies extending {@link MessageBody}.</p>
 *
 * @param <G> The type of the message body, which must extend {@link MessageBody}.
 */

public class Message<G extends MessageBody> {
    private String messageType;
    private MessageBody messageBody;
    private Object sender;



    public Message(String messageType, MessageBody messageBody ) {
        this.messageBody = messageBody;
        this.messageType = messageType;

    }
    public Message(String messageType, MessageBody messageBody, Object sender) {
        this.messageBody = messageBody;
        this.messageType = messageType;
        this.sender = sender;
    }


    public MessageBody getMessageBody() {
        return messageBody;
    }

    public void setMessageBody(MessageBody messageBody) {
        this.messageBody = messageBody;
    }

    public String getMessageType() {
        return messageType;
    }

    public void setMessageType(String messageType) {

        this.messageType = messageType;
    }

    public Object getSender() { // Add getter for the sender
        return sender;
    }


    public void setSender(Object sender) { // Add setter for the sender
        this.sender = sender;
    }

    @Override
    public String toString(){
        return "{ \"messageType\": \"" + messageType + "\", \"messageBody" + messageBody;
    }
}
