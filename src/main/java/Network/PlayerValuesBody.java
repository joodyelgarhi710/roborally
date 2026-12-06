package Network;

public class PlayerValuesBody extends MessageBody{
    private String name;
    private int figure;

    public PlayerValuesBody(String name, int figure){
        this.name=name;
        this.figure=figure;
    }

    public void setName(String name) {
        this.name = name;
    }

    public void setFigure(int figure) {
        this.figure = figure;
    }

    public int getFigure() {
        return figure;
    }

    public String getName() {
        return name;
    }
}
