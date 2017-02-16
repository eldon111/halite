package com.emathias.halite;

public class GlobalMap {

    public static GameMap map;

    public static Location[] getMeaningfulLocations(int x, int y) {
        Location myLoc = map.getLocation(x, y);
        Location north = map.getLocation(myLoc, Direction.NORTH);
        Location east = map.getLocation(myLoc, Direction.EAST);
        Location south = map.getLocation(myLoc, Direction.SOUTH);
        Location west = map.getLocation(myLoc, Direction.WEST);
        return new Location[] {
            map.getLocation(north, Direction.WEST),
            north,
            map.getLocation(north, Direction.EAST),
            east,
            map.getLocation(south, Direction.EAST),
            south,
            map.getLocation(south, Direction.WEST),
            west
        };
    }

    public static int getEnemyStrength() {
        return 0;
    }
}
