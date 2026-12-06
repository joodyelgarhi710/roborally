package Client;
/**
 * The {@code MessageListener} interface defines a contract for handling incoming messages.
 * Classes implementing this interface must provide an implementation for processing
 * received messages from a source such as a server or another client.
 */
public interface MessageListener {
    void onMessageReceived(String message);
}
