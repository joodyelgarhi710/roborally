package Game;


import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;


import Server.GameServer;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

/**
 * Represents a player in the game with associated properties and actions.
 */
public class Player {
    private static final Logger LOGGER = LogManager.getLogger(Player.class);
    private int iD;
    private Robot robot;
   // private ArrayList<Upgrade> activeUpgrades;
    private int energy;
    private ArrayList<CheckPoint> checkpoints;
    private ArrayList<CheckPointToken> checkpointTokens = new ArrayList<>();
    private int nextCheckpoint = 1; // Track the next checkpoint the player needs to reach

    /**
     * Constructs a Player with a unique ID and a robot.
     *
     * @param id    the unique ID of the player
     * @param robot the robot associated with the player
     */
    public Player(int id, Robot robot){
        this.iD =id;
        this.robot=robot;
        this.checkpoints=new ArrayList<>();
        this.energy=5;
    }

    /**
     * Retrieves the player's unique ID.
     *
     * @return the player's ID
     */
    public int getID(){
        return iD;
    }

    /**
     * Retrieves the robot associated with the player.
     *
     * @return the player's robot
     */
    public Robot getRobot(){
        return robot;
    }

    /**
     * Retrieves the checkpoints reached by the player.
     *
     * @return a list of checkpoints reached by the player
     */
    public ArrayList<CheckPoint> getCheckpoints(){
        return checkpoints;
    }

    public boolean canCompleteCheckpoint(int checkpointNumber) {
        return checkpointNumber == nextCheckpoint;
    }

    public void completeCheckpoint(CheckPoint checkpoint) {
        if (canCompleteCheckpoint(checkpoint.getNumber())) {
            if (!checkpoints.contains(checkpoint)) { // Prevent duplicate additions
                checkpoints.add(checkpoint);
                nextCheckpoint++; // Move to the next required checkpoint
                checkpointTokens.add(new CheckPointToken(checkpoint.getNumber()));

                LOGGER.info("Player {} completed checkpoint {} and received a token. Next checkpoint: {}",
                        iD, checkpoint.getNumber(), nextCheckpoint);
            } else {
                LOGGER.warn("Player {} already completed checkpoint {}.", iD, checkpoint.getNumber());
            }
        } else {
            LOGGER.warn("Player {} cannot complete checkpoint {} out of order. Next required: {}",
                    iD, checkpoint.getNumber(), nextCheckpoint);
        }
    }



    public void addCheckpointToken(CheckPointToken token) {
        checkpointTokens.add(token);
        LOGGER.info("Player {} received a checkpoint token for checkpoint {}", iD, token.getCheckpointNumber());
    }

    /**
     * Retrieves the current energy level of the player.
     *
     * @return the player's energy level
     */
    public int getEnergy(){
        return energy;
    }

    /**
     * Sets the energy level for the player.
     *
     * @param energy the new energy level
     */
    public void setEnergy(int energy){
        this.energy=energy;
    }

    /**
     * Sets the direction of the player's robot.
     *
     * @param direction the new direction for the robot
     */
    public void setDirection(Direction direction){
        robot.setDirection(direction);
    }

    /**
     * Adds a checkpoint to the player's list of reached checkpoints.
     *
     * @param checkpoint the checkpoint to add
     */
    public void addCheckpoint(CheckPoint checkpoint) {
        if (!checkpoints.contains(checkpoint)) {
            checkpoints.add(checkpoint);
            LOGGER.info("Player {} reached checkpoint {}.", iD, checkpoint.getNumber());
        }
    }


//    public List<String> getDiscardPile() {
//        return discardPile;
//    }
//    public void addToDiscardPile(List<String> cards) {
////        this.discardPile.addAll(cards);
//    }

//    public void resetProgramming(){
//        Arrays.fill(register.toArray(), null);
//        System.out.println("Programming reset for Player " + iD);
//    }


    public void reachCheckpoint(CheckPoint checkpoint) {
        if (!checkpoints.contains(checkpoint)) {
            checkpoints.add(checkpoint);
            LOGGER.info("Player {} reached checkpoint {}.", iD, checkpoint.getNumber());
        }
    }

    /**
     * Attempts to spend the specified amount of energy.
     *
     * @param amount the amount of energy to spend
     * @return {@code true} if the energy was successfully spent, {@code false} otherwise
     */
    public boolean spendEnergy(int amount){
        if(energy>+amount){
            energy-=amount;
            LOGGER.info("Player {} spent {} energy. Remaining energy: {}", iD, amount, energy);
            return true;
        }
        else{
            LOGGER.warn("Player {} does not have enough energy to spend. Required: {}, Available: {}", iD, amount, energy);
            return false;
        }
    }

    /**
     * Increases the player's energy level by a specified amount.
     *
     * @param amount the amount of energy to add
     * @param source the source of the energy gain
     */
    public void gainEnergy(int amount, EnergySource source) {
        energy += amount;
        LOGGER.info("Player {} gained {} energy from {}. Total energy: {}", iD, amount, source, energy);
    }


    public int getNextCheckpointNumber() {
        return nextCheckpoint;
    }


    /**
     * Restores health to the player's robot by reducing its damage level.
     *
     * @param amount the amount of health to restore
     */
    public void regainHealth(int amount){
        if (robot.getDamage() > 0){
            robot.setDamage(Math.max(0, robot.getDamage()-amount));
            LOGGER.info("Player {} regained {} health Current Damage: {}", iD, amount, robot.getDamage());

        }
    }


}
