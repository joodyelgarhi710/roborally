package Network;

public class HelloServerBody extends MessageBody{
    private final String group = "knorrige korrelate";
    private Boolean isAi;
    private String protocol;

    public HelloServerBody(Boolean isAi, String protocol){
        this.isAi=isAi;
        this.protocol=protocol;
    }

    public String getProtocol() {
        return protocol;
    }

    public Boolean getAi() {
        return isAi;
    }

    public String getGroup() {
        return group;
    }

}
