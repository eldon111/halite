package com.emathias.halite;

import org.deeplearning4j.datasets.fetchers.BaseDataFetcher;

import java.nio.file.Path;
import java.nio.file.Paths;

public class MyBotDataFetcher extends BaseDataFetcher {

    private final Path srcPath;

    public MyBotDataFetcher(String srcDir) {
        srcPath = Paths.get(srcDir);
    }

    @Override
    public void fetch(int numExamples) {

    }
}
