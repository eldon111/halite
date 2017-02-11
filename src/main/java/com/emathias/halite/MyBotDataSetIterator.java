package com.emathias.halite;

import org.deeplearning4j.datasets.fetchers.BaseDataFetcher;
import org.deeplearning4j.datasets.iterator.BaseDatasetIterator;

public class MyBotDataSetIterator extends BaseDatasetIterator {

    public MyBotDataSetIterator(int batch, int numExamples) {
        this(batch, numExamples, new MyBotDataFetcher(""));
    }

    private MyBotDataSetIterator(int batch, int numExamples, BaseDataFetcher fetcher) {
        super(batch, numExamples, fetcher);
    }
}
