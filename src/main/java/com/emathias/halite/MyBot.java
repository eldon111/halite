package com.emathias.halite;

import com.emathias.halite.model.Replay;
import com.emathias.halite.model.Replay2;
import com.google.gson.Gson;
import org.deeplearning4j.nn.api.OptimizationAlgorithm;
import org.deeplearning4j.nn.conf.MultiLayerConfiguration;
import org.deeplearning4j.nn.conf.NeuralNetConfiguration;
import org.deeplearning4j.nn.conf.Updater;
import org.deeplearning4j.nn.conf.layers.DenseLayer;
import org.deeplearning4j.nn.multilayer.MultiLayerNetwork;
import org.deeplearning4j.nn.weights.WeightInit;
import org.deeplearning4j.optimize.listeners.ScoreIterationListener;
import org.deeplearning4j.rl4j.learning.sync.qlearning.QLearning;
import org.deeplearning4j.rl4j.learning.sync.qlearning.discrete.QLearningDiscreteDense;
import org.deeplearning4j.rl4j.network.dqn.DQNFactoryStdDense;
import org.deeplearning4j.rl4j.policy.DQNPolicy;
import org.deeplearning4j.rl4j.util.DataManager;
import org.nd4j.linalg.activations.Activation;

import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

public class MyBot {

    static QLearning.QLConfiguration qlConfiguration =
        new QLearning.QLConfiguration(
            123,    //Random seed
            200,    //Max step By epoch
            150000, //Max step
            150000, //Max size of experience replay
            32,     //size of batches
            500,    //target update (hard)
            10,     //num step noop warmup
            0.01,   //reward scaling
            0.99,   //gamma
            1.0,    //td-error clipping
            0.1f,   //min epsilon
            1000,   //num step for eps greedy anneal
            true    //double DQN
        );

    static DQNFactoryStdDense.Configuration configuration =
        new DQNFactoryStdDense.Configuration(
            3,         //number of layers
            16,        //number of hidden nodes
            0.001,     //learning rate
            0.00       //l2 regularization
        );

    public static void test(String[] args) {

        //record the training data in rl4j-data in a new folder (save)
        DataManager manager = new DataManager(true);

        //define the mdp from gym (name, render)
//        BotToy<Box, Integer, DiscreteSpace> mdp = new BotToy("CartPole-v0", false, false);
        BotToy mdp = new BotToy(100);

//        //define the training
//        QLearningDiscreteDense<BotToyState> dql = new QLearningDiscreteDense<BotToyState>(mdp, configuration, qlConfiguration, manager);
//
//        //train
//        dql.train();
//
//        //get the final policy
//        DQNPolicy<BotToyState> pol = dql.getPolicy();
//
//        //serialize and save (serialization showcase, but not required)
//        pol.save("/tmp/pol1");
//
//        //close the mdp (close http)
//        mdp.close();
//
//        System.exit(0);
    }

    public static void main(String[] args) throws java.io.IOException {

        Path path = Paths.get("games/ar1487027372-2321273563.hlt");
        List<String> lines = Files.readAllLines(path);

        Gson gson = new Gson();
        Replay replay = gson.fromJson(lines.get(0), Replay.class);
        Replay2 parsed = new Replay2(replay);
        System.out.println(Arrays.toString(replay.player_names));

        test(args);

        final InitPackage iPackage = Networking.getInit();
        final int myID = iPackage.myID;
        final GameMap gameMap = iPackage.map;



        int outputNum = 10; // number of output classes
        int batchSize = 64; // batch size for each epoch
        int rngSeed = 123; // random number seed for reproducibility
        int numEpochs = 15; // number of epochs to perform
        double rate = 0.0015; // learning rate

        MultiLayerConfiguration conf = new NeuralNetConfiguration.Builder()
            .seed(rngSeed) //include a random seed for reproducibility
            .optimizationAlgo(OptimizationAlgorithm.STOCHASTIC_GRADIENT_DESCENT) // use stochastic gradient descent as an optimization algorithm
            .iterations(1)
            .activation(Activation.RELU)
            .weightInit(WeightInit.XAVIER)
            .learningRate(rate) //specify the learning rate
            .updater(Updater.NESTEROVS).momentum(0.98) //specify the rate of change of the learning rate.
            .regularization(true).l2(rate * 0.005) // regularize learning model
            .list()
            .layer(0, new DenseLayer.Builder() //create the first input layer.
                .nIn(50)
                .nOut(5)
                .build())
            .pretrain(false).backprop(true) //use backpropagation to adjust weights
            .build();

        MultiLayerNetwork model = new MultiLayerNetwork(conf);
        model.init();
        model.setListeners(new ScoreIterationListener(5));  //print the score with every iteration

//        log.info("Train model....");
        for (int i = 0; i < numEpochs; i++) {
//            log.info("Epoch " + i);
//            model.fit(new MyBotDataSetIterator(batchSize, 50));
        }


        Networking.sendInit("MyJavaBot");

        while (true) {
            List<Move> moves = new ArrayList<>();

            Networking.updateFrame(gameMap);

            for (int y = 0; y < gameMap.height; y++) {
                for (int x = 0; x < gameMap.width; x++) {
                    final Location location = gameMap.getLocation(x, y);
                    final Site site = location.getSite();
                    if (site.owner == myID) {
                        moves.add(new Move(location, Direction.randomDirection()));
                    }
                }
            }
            Networking.sendFrame(moves);
        }
    }
}
