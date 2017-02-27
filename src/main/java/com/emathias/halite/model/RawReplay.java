package com.emathias.halite.model;

public class RawReplay {
    public int version;
    public int width;
    public int height;
    public int num_players;
    public int num_frames;
    public String[] player_names;
    public float[][] productions;
    public float[][][][] frames;
    public float[][][] moves;

    public static final int PLAYER = 0;
    public static final int STRENGTH = 1;
}
