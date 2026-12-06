package Network;

public class MapSelectedBody extends MessageBody{
    private String map;
    public MapSelectedBody(String map){
        this.map = map;
    }
    public String getMap() {
        return map;
    }

    public void setMap(String map) {
        this.map = map;
    }
}
