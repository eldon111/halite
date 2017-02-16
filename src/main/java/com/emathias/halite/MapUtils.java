package com.emathias.halite;

import com.google.common.collect.Lists;

import java.util.List;

public class MapUtils {

    public static List<Location> getLocations(GameMap map) {
        List<Location> locations = Lists.newArrayList();

        for (int i = 0; i < map.width; i++) {
            for (int j = 0; j < map.height; j++) {
                locations.add(map.getLocation(i, j));
            }
        }

        return locations;
    }
}
