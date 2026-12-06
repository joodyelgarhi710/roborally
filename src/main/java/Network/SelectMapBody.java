package Network;

import java.util.ArrayList;

public class SelectMapBody extends MessageBody{
    private ArrayList<String> availableMaps;

    public SelectMapBody(ArrayList<String> maps){
        availableMaps= maps;
    }

    public ArrayList<String> getAvailableMaps() {
        return availableMaps;
    }
    public void addMap(String map){
        availableMaps.add(map);
    }
}
