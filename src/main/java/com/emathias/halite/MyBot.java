package com.emathias.halite;

import org.deeplearning4j.eval.Evaluation;
import org.deeplearning4j.nn.api.OptimizationAlgorithm;
import org.deeplearning4j.nn.conf.MultiLayerConfiguration;
import org.deeplearning4j.nn.conf.NeuralNetConfiguration;
import org.deeplearning4j.nn.conf.Updater;
import org.deeplearning4j.nn.conf.layers.DenseLayer;
import org.deeplearning4j.nn.conf.layers.OutputLayer;
import org.deeplearning4j.nn.multilayer.MultiLayerNetwork;
import org.deeplearning4j.nn.weights.WeightInit;
import org.deeplearning4j.optimize.listeners.ScoreIterationListener;
import org.deeplearning4j.util.ModelSerializer;
import org.nd4j.linalg.activations.Activation;
import org.nd4j.linalg.api.ndarray.INDArray;
import org.nd4j.linalg.factory.Nd4j;
import org.nd4j.linalg.lossfunctions.LossFunctions;
import org.slf4j.LoggerFactory;

import java.io.File;
import java.io.IOException;
import java.nio.file.Paths;
import java.util.ArrayList;
import java.util.List;
import java.util.logging.Logger;

public class MyBot {

    private static int outputNum = 5; // number of output classes
    private static int rngSeed = 123; // random number seed for reproducibility
    private static double rate = 0.00005; // learning rate
    private static int batchSize = 64; // batch size for each epoch
    private static int numEpochs = 1; // number of epochs to perform

    private static File locationToSave = new File("MyBotModel.zip");      //Where to save the network. Note: the file is in .zip format - can be opened externally

    private static void train(boolean append) throws IOException {

        MultiLayerNetwork model;
        if (append) {
            model = ModelSerializer.restoreMultiLayerNetwork(locationToSave);
        } else {
            model = initModel();
        }

        model.setListeners(new ScoreIterationListener(5));  //print the score with every iteration
//        log.info("Train model....");
        for (int i = 0; i < numEpochs; i++) {
//            log.info("Epoch " + i);
            model.fit(new MyBotDataSetIterator(batchSize, 50, Paths.get("games")));
        }

        ModelSerializer.writeModel(model, locationToSave, true);
    }

    public static void main(String[] args) throws java.io.IOException {

        org.slf4j.Logger log = LoggerFactory.getLogger(MyBot.class);

        if (args.length > 0 && args[0].equals("train")) {
            boolean append = (args.length > 1 && args[1].equals("append"));
            train(append);
            System.exit(0);
        }

        MultiLayerNetwork model = ModelSerializer.restoreMultiLayerNetwork(locationToSave);
        Evaluation eval = new Evaluation(5);

        final InitPackage iPackage = Networking.getInit();
        final int myID = iPackage.myID;
        final GameMap gameMap = iPackage.map;

        Networking.sendInit("MyJavaBot");

        while (true) {
            List<Move> moves = new ArrayList<>();

            Networking.updateFrame(gameMap);

            for (int y = 0; y < gameMap.height; y++) {
                for (int x = 0; x < gameMap.width; x++) {
                    final Location location = gameMap.getLocation(x, y);
                    final Site site = location.getSite();
                    if (site.owner == myID) {
                        INDArray inputs = Nd4j.create(MyBotInputParser.parseFeatures(gameMap, location));
                        INDArray predictions = model.output(inputs, false); //get the networks prediction
//                        moves.add(new Move(location, Direction.randomDirection()));
                        log.debug("predicted best move:" + bestMove(predictions));
                        moves.add(new Move(location, bestMove(predictions)));
                    }
                }
            }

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

    private static MultiLayerNetwork initModel() {


        MultiLayerConfiguration conf = new NeuralNetConfiguration.Builder()
            .seed(rngSeed) //include a random seed for reproducibility
            .optimizationAlgo(OptimizationAlgorithm.STOCHASTIC_GRADIENT_DESCENT) // use stochastic gradient descent as an optimization algorithm
            .iterations(1)
            .activation(Activation.RELU)
            .weightInit(WeightInit.XAVIER)
            .learningRate(rate) //specify the learning rate
            .updater(Updater.NESTEROVS).momentum(0.90) //specify the rate of change of the learning rate.
            .regularization(true).l2(rate * 0.005) // regularize learning model
            .list()
            .layer(0, new DenseLayer.Builder() //create the first input layer.
                .nIn(14)
                .nOut(10)
                .build())
            .layer(1, new OutputLayer.Builder(LossFunctions.LossFunction.NEGATIVELOGLIKELIHOOD)
                .activation(Activation.SOFTMAX)
                .nIn(10)
                .nOut(5)
                .build())
            .pretrain(false).backprop(true) //use backpropagation to adjust weights
            .build();

        MultiLayerNetwork model = new MultiLayerNetwork(conf);
        model.init();
        return model;
    }
}
