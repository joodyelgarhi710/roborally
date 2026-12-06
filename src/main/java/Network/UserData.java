package Network;

import Game.Position;

public class UserData {
    private String name;
    private int figure;
    private int id;
    private Position location;

    public UserData(String name, int figure, int id) {
        this.name = name;
        this.figure = figure;
        this.id = id;
    }

    public String getName() {
        return name;
    }
    public void setName(String name) {
        this.name = name;
    }
    public int getFigure() {
        return figure;
    }
    public void setFigure(int figure) {
        this.figure = figure;
    }
    public int getId() {
        return id;
    }
    public void setId(int id) {
        this.id = id;
    }
    public Position getLocation() {
        return location;
    }
    public void setLocation(Position location) {
        this.location = location;
    }
}
