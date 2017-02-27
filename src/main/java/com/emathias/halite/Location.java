package com.emathias.halite;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class Location {

    // Public for backward compability
    public final int x, y;
    private final Site site;

    private final Map<Direction, List<Location>> locations = new HashMap<>();
    private final Map<Direction, List<Location>> overKillLocations = new HashMap<>();
    private final Map<Direction, Float> productions = new HashMap<>();
    private final float DIRECTIONAL_CELL_COUNT = 10f;
    private final float DIRECTIONAL_CELL_MAX = DIRECTIONAL_CELL_COUNT * 255f;
    private final float DIRECTIONAL_CELL_MAX2 = DIRECTIONAL_CELL_COUNT * 20f;
    private final float OVERKILL_MAX = 3f * 255f;

    public Location(int x, int y, Site site) {
        this.x = x;
        this.y = y;
        this.site = site;
    }

    public int getX() {
        return x;
    }

    public int getY() {
        return y;
    }

    public Site getSite() {
        return site;
    }

    public float production(Direction dir) {
        return productions.get(dir);
    }

    public float overkillPossibility(Direction dir) {
        return overKillLocations.get(dir).stream()
            .map(Location::getSite)
            .filter(site -> site.owner > 0 && site.owner != this.site.owner)
            .mapToInt(site -> site.strength > this.site.strength ? (site.strength - this.site.strength) : site.strength)
            .sum() / OVERKILL_MAX;
    }

    public float enemyStrength(Direction dir) {
        return (float) locations.get(dir).stream()
            .map(Location::getSite)
            .filter(site -> site.owner > 0 && site.owner != this.site.owner)
            .mapToDouble(site -> site.strength)
            .sum() / DIRECTIONAL_CELL_MAX;
    }

    public float playerStrength(Direction dir) {
        return (float) locations.get(dir).stream()
            .map(Location::getSite)
            .filter(site -> site.owner == this.site.owner)
            .mapToDouble(site -> site.strength)
            .sum() / DIRECTIONAL_CELL_MAX;
    }

    public float enemyProduction(Direction dir) {
        return (float) locations.get(dir).stream()
            .map(Location::getSite)
            .filter(site -> site.owner > 0 && site.owner != this.site.owner)
            .mapToDouble(site -> site.production)
            .sum() / DIRECTIONAL_CELL_MAX2;
    }

    public float playerProduction(Direction dir) {
        return (float) locations.get(dir).stream()
            .map(Location::getSite)
            .filter(site -> site.owner == this.site.owner)
            .mapToDouble(site -> site.production)
            .sum() / DIRECTIONAL_CELL_MAX2;
    }

    public void initSurroundings(GameMap gameMap) {
        Location north1 = gameMap.getLocation(this, Direction.NORTH);
        Location north2 = gameMap.getLocation(north1, Direction.NORTH);
        Location north3 = gameMap.getLocation(north2, Direction.NORTH);
        Location north4 = gameMap.getLocation(north3, Direction.NORTH);
        List<Location> northLocations = new ArrayList<>();
        northLocations.add(north1);
        northLocations.add(gameMap.getLocation(north1, Direction.WEST));
        northLocations.add(gameMap.getLocation(north1, Direction.EAST));
        northLocations.add(north2);
        northLocations.add(gameMap.getLocation(north2, Direction.WEST));
        northLocations.add(gameMap.getLocation(north2, Direction.EAST));
        northLocations.add(north3);
        northLocations.add(gameMap.getLocation(north3, Direction.WEST));
        northLocations.add(gameMap.getLocation(north3, Direction.EAST));
        northLocations.add(north4);

        Location south1 = gameMap.getLocation(this, Direction.SOUTH);
        Location south2 = gameMap.getLocation(south1, Direction.SOUTH);
        Location south3 = gameMap.getLocation(south2, Direction.SOUTH);
        Location south4 = gameMap.getLocation(south3, Direction.SOUTH);
        List<Location> southLocations = new ArrayList<>();
        southLocations.add(south1);
        southLocations.add(gameMap.getLocation(south1, Direction.WEST));
        southLocations.add(gameMap.getLocation(south1, Direction.EAST));
        southLocations.add(south2);
        southLocations.add(gameMap.getLocation(south2, Direction.WEST));
        southLocations.add(gameMap.getLocation(south2, Direction.EAST));
        southLocations.add(south3);
        southLocations.add(gameMap.getLocation(south3, Direction.WEST));
        southLocations.add(gameMap.getLocation(south3, Direction.EAST));
        southLocations.add(south4);

        Location east1 = gameMap.getLocation(this, Direction.EAST);
        Location east2 = gameMap.getLocation(east1, Direction.EAST);
        Location east3 = gameMap.getLocation(east2, Direction.EAST);
        Location east4 = gameMap.getLocation(east3, Direction.EAST);
        List<Location> eastLocations = new ArrayList<>();
        eastLocations.add(east1);
        eastLocations.add(gameMap.getLocation(east1, Direction.NORTH));
        eastLocations.add(gameMap.getLocation(east1, Direction.SOUTH));
        eastLocations.add(east2);
        eastLocations.add(gameMap.getLocation(east2, Direction.NORTH));
        eastLocations.add(gameMap.getLocation(east2, Direction.SOUTH));
        eastLocations.add(east3);
        eastLocations.add(gameMap.getLocation(east3, Direction.NORTH));
        eastLocations.add(gameMap.getLocation(east3, Direction.SOUTH));
        eastLocations.add(east4);

        Location west1 = gameMap.getLocation(this, Direction.WEST);
        Location west2 = gameMap.getLocation(west1, Direction.WEST);
        Location west3 = gameMap.getLocation(west2, Direction.WEST);
        Location west4 = gameMap.getLocation(west3, Direction.WEST);
        List<Location> westLocations = new ArrayList<>();
        westLocations.add(west1);
        westLocations.add(gameMap.getLocation(west1, Direction.NORTH));
        westLocations.add(gameMap.getLocation(west1, Direction.SOUTH));
        westLocations.add(west2);
        westLocations.add(gameMap.getLocation(west2, Direction.NORTH));
        westLocations.add(gameMap.getLocation(west2, Direction.SOUTH));
        westLocations.add(west3);
        westLocations.add(gameMap.getLocation(west3, Direction.NORTH));
        westLocations.add(gameMap.getLocation(west3, Direction.SOUTH));
        westLocations.add(west4);

        locations.put(Direction.NORTH, northLocations);
        locations.put(Direction.SOUTH, southLocations);
        locations.put(Direction.EAST, eastLocations);
        locations.put(Direction.WEST, westLocations);

        overKillLocations.put(Direction.NORTH, northLocations.subList(1, 4));
        overKillLocations.put(Direction.SOUTH, southLocations.subList(1, 4));
        overKillLocations.put(Direction.EAST, eastLocations.subList(1, 4));
        overKillLocations.put(Direction.WEST, westLocations.subList(1, 4));

        productions.put(Direction.NORTH, (float) northLocations.stream()
            .mapToDouble(loc -> loc.getSite().production)
            .sum() / DIRECTIONAL_CELL_MAX2);
        productions.put(Direction.SOUTH, (float) southLocations.stream()
            .mapToDouble(loc -> loc.getSite().production)
            .sum() / DIRECTIONAL_CELL_MAX2);
        productions.put(Direction.EAST, (float) eastLocations.stream()
            .mapToDouble(loc -> loc.getSite().production)
            .sum() / DIRECTIONAL_CELL_MAX2);
        productions.put(Direction.WEST, (float) westLocations.stream()
            .mapToDouble(loc -> loc.getSite().production)
            .sum() / DIRECTIONAL_CELL_MAX2);
    }
}
