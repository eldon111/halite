package com.emathias.halite;

import com.google.common.collect.Lists;
import org.deeplearning4j.rl4j.mdp.toy.SimpleToyState;
import org.deeplearning4j.rl4j.space.Encodable;

import java.beans.ConstructorProperties;
import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;

public class BotToyState implements Encodable {

    int i;
    int step;

//    final int w;
//    final int h;
    final Location myLocation;
    final Location[] locations;
//    final double[][] powerProximities;

    static GameMap gameMap = null;
    static final List<BotToyState> states = Lists.newArrayList();
    static Iterator<BotToyState> it = states.iterator();
    static final List<Move> moves = Lists.newArrayList();

    static void start() {
        final InitPackage iPackage = Networking.getInit();
        final int myID = iPackage.myID;
        final GameMap gameMap = iPackage.map;

        // populate states

        Networking.sendInit("MyJavaBot");

        while (true) {
            List<Move> moves = new ArrayList<>();

            Networking.updateFrame(gameMap);

            for (int y = 0; y < gameMap.height; y++) {
                for (int x = 0; x < gameMap.width; x++) {
                    final Location location = gameMap.getLocation(x, y);
                    final Site site = location.getSite();
                    if (site.owner == myID) {
                        moves.add(new Move(location, Direction.randomDirection()));
                    }
                }
            }
            Networking.sendFrame(moves);
        }
    }

    static BotToyState nextState(BotToyState state, Direction d) {
        moves.add(new Move(state.myLocation, d));

        if (it.hasNext()) {
            return it.next();
        } else {
            Networking.sendFrame(moves);

            moves.clear();
            states.clear();

            Networking.updateFrame(gameMap);
        }

        return null;
    }

    static void populateStates() {

    }

    public BotToyState(GameMap map, Location myLocation, Location[] locations) {
//        w = gameMap.width;
//        h = gameMap.height;
//        MapUtils.getLocations(gameMap);
        gameMap = map;
        this.myLocation = myLocation;
        this.locations = locations;
    }

//    @ConstructorProperties({"i", "step"})
//    public BotToyState(int i, int step) {
//        this.i = i;
//        this.step = step;
//    }

    private int getDistance(int x1, int y1, int x2, int y2) {
        return Math.abs(x1 - x2) + Math.abs(y1 - y2);
    }

    @Override
    public double[] toArray() {
        double[] ar = new double[1];
        ar[0] = (20-i);
        return ar;
    }

    public int getI() {
        return this.i;
    }

    public int getStep() {
        return this.step;
    }

    public boolean equals(Object o) {
        if(o == this) {
            return true;
        } else if(!(o instanceof SimpleToyState)) {
            return false;
        } else {
            SimpleToyState other = (SimpleToyState)o;
            return this.getI() == other.getI() && this.getStep() == other.getStep();
        }
    }

    public int hashCode() {
        boolean PRIME = true;
        byte result = 1;
        int result1 = result * 59 + this.getI();
        result1 = result1 * 59 + this.getStep();
        return result1;
    }

    public String toString() {
        return "BotToyState(i=" + this.getI() + ", step=" + this.getStep() + ")";
    }

}
