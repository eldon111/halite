package com.emathias.halite;

import org.deeplearning4j.datasets.fetchers.BaseDataFetcher;
import org.nd4j.linalg.dataset.DataSet;
import org.nd4j.linalg.factory.Nd4j;
import scala.collection.JavaConversions;

import java.nio.file.Path;
import java.util.Arrays;
import java.util.Iterator;

public class MyBotDataFetcher extends BaseDataFetcher {

    private Iterator<MoveData> moveIterator;

    public MyBotDataFetcher(Path replayDirectory, long seed) {

//        moveIterator = JavaConversions.asJavaIterator(new MyBotRandomMoveIterator(MyBotMoveIterator.newIterator(replayDirectory), seed));
        moveIterator = JavaConversions.asJavaIterator(MyBotMoveIterator.newIterator(replayDirectory));

        numOutcomes = 5;
        inputColumns = MyBotInputParser.FEATURE_COUNT;
//        totalExamples = 20840846;
//        totalExamples = 24840846;
        totalExamples = Integer.MAX_VALUE;
//        cursor = 0;
    }

    @Override
    public void fetch(int numExamples) {
        float[][] featureData = new float[0][0];
        float[][] labelData = new float[0][0];

        int actualExamples = 0;
        for (int e = 0; e < numExamples; e++, cursor++) {

            if (!moveIterator.hasNext()) {
                log.debug("move iterator is empty");
                cursor = totalExamples;
                return;
            }

            actualExamples++;

            MoveData moveData = moveIterator.next();

            featureData = new float[numExamples][MyBotInputParser.FEATURE_COUNT];
            labelData = new float[numExamples][5];

            featureData[e] = moveData.featureArray(); // MyBotInputParser.parseFeatures(curMap, l, curTurn);
            labelData[e] = moveData.labelArray(); // MyBotInputParser.parseLabels(m);
        }

        if(actualExamples < numExamples){
            featureData = Arrays.copyOfRange(featureData,0, actualExamples);
            labelData = Arrays.copyOfRange(labelData,0, actualExamples);
        }

        curr = new DataSet(Nd4j.create(featureData), Nd4j.create(labelData));
    }
}
