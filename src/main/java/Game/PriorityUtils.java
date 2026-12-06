package Game;

import java.util.ArrayList;
import java.util.List;

public class PriorityUtils {

//    public static List<Player> determinePriority(Game game){
//        Position antennaPosition = game.getAntennaPosition();
//        ArrayList<Player> players = game.getPlayers();
//
//        ArrayList<PlayerDistance> distances = new ArrayList<>();
//
//        for (Player player : players){
//            Position robotPosition = player.getRobot().getPosition();
//            int distance = calculateManhattanDistance(antennaPosition , robotPosition);
//            distances.add(new PlayerDistance(player , distance));
//        }
//
//        distances.sort((pd1 , pd2 ) -> {
//            int d1 = pd1.getDistance();
//            int d2 = pd2.getDistance();
//
//            if (d1 != d2){
//                return Integer.compare(d1 , d2);
//            }
//
//            return clockwiseComparison(
//                    antennaPosition,
//                    pd1.getPlayer().getRobot().getPosition(),
//                    pd2.getPlayer().getRobot().getPosition()
//
//            );
//        });
//
//        List<Player> sortedPlayers = new ArrayList<>();
//        for (PlayerDistance pd : distances){
//            sortedPlayers.add(pd.getPlayer());
//        }
//        return sortedPlayers;
//
//    }

    private static int clockwiseComparison(Position antenna, Position pos1, Position pos2) {
        double angle1 = Math.atan2(pos1.getY() - antenna.getY() , pos1.getX() - antenna.getX());
        double angle2 = Math.atan2(pos2.getY() - antenna.getY() , pos2.getX() - antenna.getX());

        return Double.compare(angle1 , angle2);
    }

    private static int calculateManhattanDistance(Position p1 , Position p2) {
        return Math.abs(p1.getX() - p2.getX()) + Math.abs(p1.getY() - p2.getY());
    }
}
