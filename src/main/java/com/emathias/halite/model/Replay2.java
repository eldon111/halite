package com.emathias.halite.model;

import com.emathias.halite.*;
import com.google.common.collect.Lists;
import com.google.common.collect.Maps;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class Replay2 {
//    public List<String> players;
    public final Map<Integer, String> players = Maps.newHashMap();
    public final List<GameMap> frames = Lists.newArrayList();
    public final List<Map<Location, Move>> moves = Lists.newArrayList();

//    public int num_players;
//    public int num_frames;
//    public String[] player_names;
//    public int[][] productions;
//    public int[][][][] frames;
//    public int[][][] moves;

//    public static final int PLAYER = 0;
//    public static final int STRENGTH = 1;

    public Replay2(Replay replay) {

        for (int i = 0; i < replay.num_players; i++) {
            players.put(i, replay.player_names[i]);
        }

        for (int i = 0; i < replay.num_frames; i++) {
            GameMap gameMap = new GameMap(replay.width, replay.height, replay.productions);

            for (int j = 0; j < replay.width; j++) {
                for (int k = 0; k < replay.height; k++) {
                    Site site = gameMap.getSite(gameMap.getLocation(j, k));
                    site.owner = replay.frames[i][j][k][0];
                    site.strength = replay.frames[i][j][k][1];
                }
            }

            frames.add(gameMap);

            if (i >= replay.num_frames - 1) continue;

            Map<Location, Move> turnMoves = Maps.newHashMap();
            for (int j = 0; j < replay.width; j++) {
                for (int k = 0; k < replay.height; k++) {
                    turnMoves.put(gameMap.getLocation(j, k), new Move(gameMap.getLocation(j, k), Direction.values()[replay.moves[i][j][k]]));
                }
            }

            moves.add(turnMoves);
        }
    }
}
