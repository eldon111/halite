package com.emathias.halite;

import com.emathias.halite.model.RawReplay;
import com.emathias.halite.model.Replay;
import com.google.common.collect.Maps;
import com.google.gson.Gson;
import org.deeplearning4j.datasets.fetchers.BaseDataFetcher;
import org.nd4j.linalg.dataset.DataSet;
import org.nd4j.linalg.factory.Nd4j;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Arrays;
import java.util.Iterator;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;
import java.util.stream.IntStream;

public class MyBotDataFetcher extends BaseDataFetcher {

    private final Iterator<Path> replayFiles;
    private final Gson gson = new Gson();

    private Replay curReplay;
    private GameMap curMap;
    private Iterator<Integer> turns;
    private Iterator<Map.Entry<Location, Move>> moves;
    private int curWinner;

    public MyBotDataFetcher(Path replayDirectory) {
        try {
            replayFiles = Files.list(replayDirectory).limit(20).iterator();
            if (replayFiles.hasNext()) {
                loadNextReplay();
            }

            numOutcomes = 5;
            inputColumns = 2;
            totalExamples = Integer.MAX_VALUE;
        } catch (Exception e) {
            throw new RuntimeException(e);
        }
    }

    @Override
    public void fetch(int numExamples) {
        float[][] featureData = new float[0][0];
        float[][] labelData = new float[0][0];

        int actualExamples = 0;
        for (int e = 0; e < numExamples; e++) {
            if (!moves.hasNext()) {
                if (!nextTurn()) {
                    cursor = totalExamples;
                    return;
                }
            }

            actualExamples++;

            Map.Entry<Location, Move> entry = moves.next();
            Location l = entry.getKey();
            Move m = entry.getValue();

            featureData = new float[numExamples][14];
            labelData = new float[numExamples][5];

            featureData[e] = MyBotInputParser.parseFeatures(curMap, l);

//                new float[] {
//                curMap.getLocation(l, Direction.NORTH).getSite().owner == curWinner ? 1f : 0f,
//                curMap.getLocation(l, Direction.SOUTH).getSite().owner == curWinner ? 1f : 0f,
//                curMap.getLocation(l, Direction.EAST).getSite().owner == curWinner ? 1f : 0f,
//                curMap.getLocation(l, Direction.WEST).getSite().owner == curWinner ? 1f : 0f,
//                curMap.getLocation(l, Direction.NORTH).getSite().production,
//                curMap.getLocation(l, Direction.SOUTH).getSite().production,
//                curMap.getLocation(l, Direction.EAST).getSite().production,
//                curMap.getLocation(l, Direction.WEST).getSite().production,
//                curMap.getLocation(l, Direction.NORTH).getSite().strength,
//                curMap.getLocation(l, Direction.SOUTH).getSite().strength,
//                curMap.getLocation(l, Direction.EAST).getSite().strength,
//                curMap.getLocation(l, Direction.WEST).getSite().strength,
//                (float)l.getSite().production / 255f,
//                (float)l.getSite().strength / 255f
//            };
//            labelData[e] = new float[] { 0f, 0f, 0f, 0f, 0f };
//            labelData[e][m.dir.ordinal()] = 1f;
            labelData[e] = MyBotInputParser.parseLabels(m);
        }

        if(actualExamples < numExamples){
            featureData = Arrays.copyOfRange(featureData,0,actualExamples);
            labelData = Arrays.copyOfRange(labelData,0,actualExamples);
        }

        curr = new DataSet(Nd4j.create(featureData), Nd4j.create(labelData));
    }

    private boolean nextTurn() {
        if (turns.hasNext()) {
            int turn = turns.next();
            moves = curReplay.getPlayerMoves(curWinner, turn).entrySet().iterator();
            curMap = curReplay.getMap(turn);
            return true;
        } else {
            return nextReplay();
        }
    }

    private boolean nextReplay() {
        if (replayFiles.hasNext()) {
            try {
                loadNextReplay();
                return true;
            } catch (IOException e) {
                throw new RuntimeException(e);
            }
        } else {
            return false;
        }
    }

    private void loadNextReplay() throws IOException {
        Path replayFile = replayFiles.next();
        System.out.println("reading file " + replayFile.toString() + "...");

        List<String> lines = Files.readAllLines(replayFile);

        RawReplay rawReplay = gson.fromJson(lines.get(0), RawReplay.class);
        curReplay = new Replay(rawReplay);

        Map<Integer, Integer> playerscores = Maps.newHashMap();
        for (Location loc : curReplay.getAllLocations(curReplay.turns - 1)) {
            int owner = loc.getSite().owner;
            if (owner > 0) {
                playerscores.put(owner, playerscores.getOrDefault(owner, 0) + 1);
            }
        }

        curWinner = playerscores.entrySet().stream().max((a, b) -> a.getValue() > b.getValue() ? 1 : 0).map(Map.Entry::getKey).orElse(0);
        turns = IntStream.range(0, curReplay.turns - 1).boxed().collect(Collectors.toList()).iterator();
        nextTurn();
    }
}
