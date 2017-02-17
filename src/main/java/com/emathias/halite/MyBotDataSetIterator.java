package com.emathias.halite;

import org.deeplearning4j.datasets.fetchers.BaseDataFetcher;
import org.deeplearning4j.datasets.iterator.BaseDatasetIterator;

import java.nio.file.Path;

public class MyBotDataSetIterator extends BaseDatasetIterator {

    public MyBotDataSetIterator(int batch, int numExamples, Path replayDirectory) {
        super(batch, numExamples, new MyBotDataFetcher(replayDirectory));
    }
}
