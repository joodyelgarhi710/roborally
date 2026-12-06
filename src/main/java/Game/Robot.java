package Game;

import java.util.List;

import Client.Client;
import Server.*;

import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

/**
 * The Robot class represents a robot in the game.
 * It tracks the robot's position, direction, damage status, and provides methods for interacting with other game entities.
 */
public class Robot {
   private static final Logger LOGGER = LogManager.getLogger(Robot.class);
   private int damage;
   private Position position;
   private Direction direction;
   private int ID;


   /**
    * Constructor to initialize the robot with a specific ID.
    * Default constructor initializing the robot with a default direction (RIGHT)
    *
    * @param ID The ID of the robot.
    */
   public Robot(int ID, String direction){
      this.ID=ID;
      this.direction= Direction.valueOf(direction.toUpperCase());
   }



   public Robot(int ID){
      this.ID=ID;
      this.direction= Direction.RIGHT;;
   }

   /**
    * Gets the ID of the robot.
    *
    * @return The robot's ID.
    */
   public int getID(){
      return ID;
   }

   /**
    * Gets the current position of the robot.
    *
    * @return The robot's position.
    */
   public Position getPosition(){
      return position;
   }

   /**
    * Sets the position of the robot.
    *
    * @param position The new position to set for the robot.
    */
   public void setPosition(Position position){
      this.position=position;
   }

   /**
    * Returns a string representation of the robot, including its ID and position.
    *
    * @return A string describing the robot's ID and position.
    */
   @Override
   public String toString(){
      return "Robot" + ID + " at " + position;
   }

   /**
    * Takes damage and increments the robot's damage counter.
    * If the robot's damage reaches 10 or more, it is considered destroyed.
    *
    * @param damage The amount of damage to apply to the robot.
    */
   public void takeDamage(int damage){
       this.damage += damage;
      if (this.damage >= 10) {
        LOGGER.info("Robot{} has been destroyed." , ID);

      }
   }

   /**
    * Gets the current damage of the robot.
    *
    * @return The robot's current damage.
    */
   public int getDamage() {
      return damage;
   }

   /**
    * Sets the robot's damage to a specific value.
    *
    * @param damage The new damage value to set.
    */
   public void setDamage(int damage) {
      this.damage = damage;
   }

   /**
    * Gets the current direction the robot is facing.
    *
    * @return The robot's direction.
    */
   public Direction getDirection(){
      return direction;
   }

   /**
    * Sets the robot's direction to a new direction.
    *
    * @param direction The new direction to set for the robot.
    */
   public void setDirection(Direction direction){
      this.direction = direction;
   }

}





