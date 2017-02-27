package com.emathias.halite;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.Arrays;

public class MyBotInputParser {

    public static final int FEATURE_COUNT = 31;

    private static Logger log = LoggerFactory.getLogger(MyBotInputParser.class);
    
    public static float[] parseFeatures(GameMap map, Location l, int turn) {
        Site site = l.getSite();
        int player = site.owner;
        Site north = map.getLocation(l, Direction.NORTH).getSite();
        Site south = map.getLocation(l, Direction.SOUTH).getSite();
        Site east = map.getLocation(l, Direction.EAST).getSite();
        Site west = map.getLocation(l, Direction.WEST).getSite();

        float totalTurns = 10f * (float)Math.sqrt(map.width * map.height);

        float[] values =  new float[] {
            quantile((float)turn / totalTurns, 10),

            north.owner == player ? 1f : north.owner > 0 ? -1f : 0f,
            south.owner == player ? 1f : south.owner > 0 ? -1f : 0f,
            east.owner == player ? 1f : east.owner > 0 ? -1f : 0f,
            west.owner == player ? 1f : west.owner > 0 ? -1f : 0f,
            
            quintile(l.playerProduction(Direction.NORTH)),
            quintile(l.playerProduction(Direction.SOUTH)),
            quintile(l.playerProduction(Direction.EAST)),
            quintile(l.playerProduction(Direction.WEST)),
            
            quintile(l.playerStrength(Direction.NORTH)),
            quintile(l.playerStrength(Direction.SOUTH)),
            quintile(l.playerStrength(Direction.EAST)),
            quintile(l.playerStrength(Direction.WEST)),
            
            -quintile(l.enemyProduction(Direction.NORTH)),
            -quintile(l.enemyProduction(Direction.SOUTH)),
            -quintile(l.enemyProduction(Direction.EAST)),
            -quintile(l.enemyProduction(Direction.WEST)),
            
            -quintile(l.enemyStrength(Direction.NORTH)),
            -quintile(l.enemyStrength(Direction.SOUTH)),
            -quintile(l.enemyStrength(Direction.EAST)),
            -quintile(l.enemyStrength(Direction.WEST)),

            quantile(l.overkillPossibility(Direction.NORTH), 20),
            quantile(l.overkillPossibility(Direction.SOUTH), 20),
            quantile(l.overkillPossibility(Direction.EAST), 20),
            quantile(l.overkillPossibility(Direction.WEST), 20),

            quantile(north.production, 10),
//            (float)north.strength / 255f,

            quantile(south.production, 10),
//            (float)south.strength / 255f,

            quantile(east.production, 10),
//            (float)east.strength / 255f,

            quantile(west.production, 10),
//            (float)west.strength / 255f,

            quantile((float)site.production / 255f, 20),
            quintile((float)site.strength / 255f)
        };

        return values;
    }

    public static float[] parseLabels(Move m) {
        float[] labels = new float[] { 0.0f, 0f, 0f, 0f, 0f };
        if (m.dir.ordinal() > 0) {
            labels[m.dir.ordinal()] = 10f;
        } else {
            labels[m.dir.ordinal()] = 1f;
        }
//        log.debug("output value: " + Arrays.toString(labels));
        return labels;
    }
    
    private static float quintile(float input) {
        return quantile(input, 5);
//        for (float i = .8f; i > 0f; i -= .2f) {
//            if (input > i) {
//                return input;
//            }
//        }
//        return 0f;
    }

    private static float quantile(float input, int divisions) {
        float step = 1f / divisions;
        for (float i = step; i < 1f; i += step) {
            if (input < i) {
                return i;
            }
        }
        return 1f;
    }
}
