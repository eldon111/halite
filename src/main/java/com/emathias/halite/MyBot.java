package com.emathias.halite;

import joptsimple.OptionParser;
import joptsimple.OptionSet;
import org.deeplearning4j.api.storage.StatsStorage;
import org.deeplearning4j.nn.multilayer.MultiLayerNetwork;
import org.deeplearning4j.optimize.listeners.ScoreIterationListener;
import org.deeplearning4j.ui.api.UIServer;
import org.deeplearning4j.ui.stats.StatsListener;
import org.deeplearning4j.ui.storage.InMemoryStatsStorage;
import org.deeplearning4j.util.ModelSerializer;
import org.nd4j.linalg.api.ndarray.INDArray;
import org.nd4j.linalg.factory.Nd4j;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.io.File;
import java.io.IOException;
import java.nio.file.Paths;
import java.util.ArrayList;
import java.util.List;

@SuppressWarnings("InfiniteLoopStatement")
public class MyBot {

    private static final Logger log = LoggerFactory.getLogger(MyBot.class);

    private static final double DEFAULT_RATE = .001; // learning rate
    private static final int DEFAULT_SEED = 123; // randomizer seed for consistency
    private static final int DEFAULT_BATCH = 16; // batch size for each epoch
    private static final int DEFAULT_EPOCHS = 2; // number of epochs to perform
    private static final int DEFAULT_EXAMPLES = -1; // number of examples to process

    private static final String DEFAULT_REPLAY_DIR = "games/shummie v86"; //Paths.get("games/mzotkiew v34");      //Where to load replays from
    private static final String DEFAULT_INPUT = "MyBotModel.zip"; //Paths.get("MyBotModel.zip");      //Where to load the network. Note: the file is in .zip format - can be opened externally
    private static final String DEFAULT_OUTPUT = "MyBotModel.zip"; //Paths.get("MyBotModel.zip");      //Where to save the network. Note: the file is in .zip format - can be opened externally

    private static final OptionParser parser = new OptionParser();
    private static OptionSet opts;

    static {
        parser.accepts("rate").withRequiredArg().ofType(Double.class).defaultsTo(DEFAULT_RATE);
        parser.accepts("seed").withRequiredArg().ofType(Integer.class).defaultsTo(DEFAULT_SEED);
        parser.accepts("batch").withRequiredArg().ofType(Integer.class).defaultsTo(DEFAULT_BATCH);
        parser.accepts("epochs").withRequiredArg().ofType(Integer.class).defaultsTo(DEFAULT_EPOCHS);
        parser.accepts("examples").withRequiredArg().ofType(Integer.class).defaultsTo(DEFAULT_EXAMPLES);
        parser.accepts("replay-dir").withRequiredArg().defaultsTo(DEFAULT_REPLAY_DIR);
        parser.accepts("input").withRequiredArg().defaultsTo(DEFAULT_INPUT);
        parser.accepts("output").withRequiredArg().defaultsTo(DEFAULT_OUTPUT);
        parser.accepts("append");
        parser.accepts("play");
    }

    @SuppressWarnings("unchecked")
    private static <T> T getOpt(String name) {
        return ((T) opts.valueOf(name));
    }

//    @SuppressWarnings("unchecked")
//    private static <T> T getOpt(OptionSet opts, String name, T defaultValue) {
//        return ((Optional<T>) getOpt(opts, name)).orElse(defaultValue);
//    }

    public static void main(String[] args) throws java.io.IOException {

        opts = parser.parse(args);

        if (opts.has("play")) {
            play(getOpt("input"));
            System.exit(0);
        }

        train(getOpt("rate"),
            getOpt("seed"),
            getOpt("batch"),
            getOpt("epochs"),
            getOpt("examples"),
            getOpt("replay-dir"),
            getOpt("input"),
            getOpt("output"),
            opts.has("append"));
    }

    private static void train(double rate, int seed, int batch, int epochs, int examples,
                              String replayDir, String input, String output, boolean append) throws IOException {

        MultiLayerNetwork model;
        if (append) {
            model = ModelSerializer.restoreMultiLayerNetwork(new File(input));
        } else {
            model = MyBotModelFactory.initModel(rate, seed);
        }

//        UIServer uiServer = UIServer.getInstance();
//        StatsStorage statsStorage = new InMemoryStatsStorage();
//        uiServer.attach(statsStorage);
//        model.setListeners(new StatsListener(statsStorage), new ScoreIterationListener(100));

        model.setListeners(new ScoreIterationListener(1000));

        try {
            log.info("Train model....");
            for (int i = 0; i < epochs; i++) {
                log.info("Epoch " + i);
                model.fit(new MyBotDataSetIterator(batch, examples, Paths.get(replayDir), seed));
            }
        } finally {
            ModelSerializer.writeModel(model, new File(output), true);
        }
    }

    private static void play(String input) throws IOException {
        MultiLayerNetwork model = ModelSerializer.restoreMultiLayerNetwork(new File(input));
//        Evaluation eval = new Evaluation(5);

        final InitPackage iPackage = Networking.getInit();
        final int myID = iPackage.myID;
        final GameMap gameMap = iPackage.map;

        for (int y = 0; y < gameMap.height; y++) {
            for (int x = 0; x < gameMap.width; x++) {
                gameMap.getLocation(x, y).initSurroundings(gameMap);
            }
        }

        Networking.sendInit("MyJavaBot");

        int turn = 0;
        while (true) {
            List<Move> moves = new ArrayList<>();

            Networking.updateFrame(gameMap);
            log.debug("got turn update");

            for (int y = 0; y < gameMap.height; y++) {
                for (int x = 0; x < gameMap.width; x++) {
                    final Location location = gameMap.getLocation(x, y);
                    final Site site = location.getSite();
                    if (site.owner == myID) {
                        INDArray inputs = Nd4j.create(MyBotInputParser.parseFeatures(gameMap, location, turn));
                        log.debug("inputs: " + inputs.toString());
                        INDArray predictions = model.output(inputs, false); //get the networks prediction


                        log.debug("predicted best move:" + bestMove(predictions));
                        moves.add(new Move(location, bestMove(predictions)));
//                        moves.add(new Move(location, Direction.randomDirection()));
                    }
                }
            }

            turn++;

            Networking.sendFrame(moves);
        }
    }

    private static Direction bestMove(INDArray predictions) {
        int dir = 0;
        float max = 0;
        for (int i = 0; i < Direction.DIRECTIONS.length; i++) {
            if (predictions.getFloat(i) > max) {
                dir = i;
                max = predictions.getFloat(i);
            }
        }
        return Direction.values()[dir];
    }
}
