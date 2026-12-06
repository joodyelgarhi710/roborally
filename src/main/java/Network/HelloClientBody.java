package Network;

public class HelloClientBody extends MessageBody{
    private String protocol;

    public HelloClientBody(String protocol){
        this.protocol = protocol;
    }

    public String getProtocol() {
        return protocol;
    }
}
