package com.emathias.halite;

public class MyBotInputParser {
    
    public static float[] parseFeatures(GameMap map, Location l) {
        Site site = l.getSite();
        int player = site.owner;
        Site north = map.getLocation(l, Direction.NORTH).getSite();
        Site south = map.getLocation(l, Direction.SOUTH).getSite();
        Site east = map.getLocation(l, Direction.EAST).getSite();
        Site west = map.getLocation(l, Direction.WEST).getSite();
        return new float[] {
            north.owner == player ? 1f : 0f,
            south.owner == player ? 1f : 0f,
            east.owner == player ? 1f : 0f,
            west.owner == player ? 1f : 0f,
            north.production,
            south.production,
            east.production,
            west.production,
            north.strength,
            south.strength,
            east.strength,
            west.strength,
            (float)site.production / 255f,
            (float)site.strength / 255f
        };
    }

    public static float[] parseLabels(Move m) {
        float[] labels = new float[] { 0f, 0f, 0f, 0f, 0f };
        labels[m.dir.ordinal()] = 1f;
        return labels;
    }
}
