package com.emathias.halite.model;

import com.emathias.halite.*;
import com.google.common.collect.Lists;
import com.google.common.collect.Maps;
import org.nd4j.linalg.factory.Nd4j;

import java.util.List;
import java.util.Map;

public class Replay {

    public final int width;
    public final int height;
    public final int turns;
    public final int playerCount;
    public final int winner;
    public final String winnerName;
    public final Map<Integer, String> players = Maps.newHashMap();
    public final List<GameMap> frames = Lists.newArrayList();
    public final List<Map<Location, Move>> moves = Lists.newArrayList();

    public GameMap getMap(int turn) {
        return frames.get(turn);
    }

    public Map<Location, Move> getPlayerMoves(int player, int turn) {
        return getMoves(turn, getPlayerLocations(player, turn));
    }

    public Map<Location, Move> getMoves(int turn, List<Location> locations) {
        Map<Location, Move> allTurnMoves = moves.get(turn);
        Map<Location, Move> turnMoves = Maps.newHashMap();
        for (Location location : locations) {
            turnMoves.put(location, allTurnMoves.get(location));
        }
//        for (Map.Entry<Location, Move> move : allTurnMoves.entrySet()) {
//            turnMoves.put(move.getKey(), move.getValue());
//        }
        return turnMoves;
    }

    public List<Location> getPlayerLocations(int player, int turn) {
        GameMap map = frames.get(turn);
        List<Location> playerLocations = Lists.newArrayList();
        for (int i = 0; i < width; i++) {
            for (int j = 0; j < height; j++) {
                Location l = map.getLocation(i, j);
                if (l.getSite().owner == player) {
                    playerLocations.add(l);
                }
            }
        }
        return playerLocations;
    }

    public List<Location> getAllLocations(int turn) {
        GameMap map = frames.get(turn);
        List<Location> locations = Lists.newArrayList();
        for (int i = 0; i < width; i++) {
            for (int j = 0; j < height; j++) {
                locations.add(map.getLocation(i, j));
            }
        }
        return locations;
    }

//    public Move getMove(int turn, int x, int y, int player) {
//        frames.get(turn).getLocation(x, y).
//    }

    public Replay(RawReplay rawReplay) {

        width = rawReplay.width;
        height = rawReplay.height;
        turns = rawReplay.num_frames;
        playerCount = rawReplay.num_players;

        for (int i = 0; i < rawReplay.num_players; i++) {
            players.put(i + 1, rawReplay.player_names[i]);
        }

        for (int i = 0; i < rawReplay.num_frames; i++) {
            int[][] productions = new int[width][height];
            for (int j = 0; j < width; j++) {
                for (int k = 0; k < height; k++) {
                    productions[j][k] = (int) rawReplay.productions[k][j];
                }
            }

            GameMap gameMap = new GameMap(rawReplay.width, rawReplay.height, productions);

            for (int j = 0; j < rawReplay.height; j++) {
                for (int k = 0; k < rawReplay.width; k++) {
                    Site site = gameMap.getSite(gameMap.getLocation(k, j));
                    site.owner = (int) rawReplay.frames[i][j][k][0];
                    site.strength = (int) rawReplay.frames[i][j][k][1];
                }
            }

            for (int k = 0; k < gameMap.height; k++) {
                for (int j = 0; j < gameMap.width; j++) {
                    gameMap.getLocation(j, k).initSurroundings(gameMap);
                }
            }

            frames.add(gameMap);

            if (i >= rawReplay.num_frames - 1) continue;

            Map<Location, Move> turnMoves = Maps.newHashMap();
            for (int j = 0; j < rawReplay.height; j++) {
                for (int k = 0; k < rawReplay.width; k++) {
                    int direction = (int) rawReplay.moves[i][j][k];
                    if (direction > 4) direction = 0;
                    turnMoves.put(gameMap.getLocation(k, j), new Move(gameMap.getLocation(k, j), Direction.values()[direction]));
                }
            }

            moves.add(turnMoves);
        }

        Map<Integer, Integer> playerScores = Maps.newHashMap();
        for (Location loc : getAllLocations(turns - 1)) {
            int owner = loc.getSite().owner;
            if (owner > 0) {
                playerScores.put(owner, playerScores.getOrDefault(owner, 0) + 1);
            }
        }

        winner = playerScores.entrySet().stream().max((a, b) -> a.getValue() > b.getValue() ? 1 : 0).map(Map.Entry::getKey).orElse(0);
        winnerName = players.get(winner);
    }
}
