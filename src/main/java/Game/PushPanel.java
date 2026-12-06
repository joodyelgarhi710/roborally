package Game;

import java.util.ArrayList;
import java.util.List;
/**
 * The {@code PushPanel} class represents a field on the game board that pushes players in a specified direction.
 * It extends the {@code OrientatedField} class and includes registers that determine when the panel is active.
 */
public class PushPanel extends OrientatedField{

    private List<Integer> registers;

    public PushPanel(String isOnBoard, String orientation, Boolean one) {
        super("PushPanel", isOnBoard, orientation);
        registers = new ArrayList<Integer>();
        if(one){
            registers.add(1);
            registers.add(3);
            registers.add(5);
        } else {
            registers.add(2);
            registers.add(4);
        }
    }

    public List<Integer> getRegisters() {
        return registers;
    }
}
