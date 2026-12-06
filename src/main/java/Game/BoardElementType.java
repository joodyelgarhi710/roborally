package Game;

public enum BoardElementType {
    BLUE_CONVEYOR_BELT,
    GREEN_CONVEYER_BELT,
    PUSH_PANEL,
    GEAR,
    CHECKPOINT,
    PLAYER_SHOOTING,
    WALL_SHOOTING,
    ENERGY_SPACE,
    PIT;
   // ANTENNA,
   // LASER,

    //WALL

    @Override
    public String toString(){
        return this.name();
    }
}
