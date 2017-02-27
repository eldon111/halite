package com.emathias.halite;

import org.deeplearning4j.nn.api.OptimizationAlgorithm;
import org.deeplearning4j.nn.conf.MultiLayerConfiguration;
import org.deeplearning4j.nn.conf.NeuralNetConfiguration;
import org.deeplearning4j.nn.conf.Updater;
import org.deeplearning4j.nn.conf.layers.BatchNormalization;
import org.deeplearning4j.nn.conf.layers.DenseLayer;
import org.deeplearning4j.nn.conf.layers.OutputLayer;
import org.deeplearning4j.nn.layers.convolution.ConvolutionLayer;
import org.deeplearning4j.nn.multilayer.MultiLayerNetwork;
import org.deeplearning4j.nn.weights.WeightInit;
import org.nd4j.linalg.activations.Activation;
import org.nd4j.linalg.lossfunctions.LossFunctions;

public class MyBotModelFactory {

    private static final int inputNum = MyBotInputParser.FEATURE_COUNT; // number of input classes
    private static final int outputNum = 5; // number of output classes

    public static MultiLayerNetwork initModel(double rate, int rngSeed) {

        MultiLayerConfiguration conf = new NeuralNetConfiguration.Builder()
            .seed(rngSeed) //include a random seed for reproducibility
            .optimizationAlgo(OptimizationAlgorithm.STOCHASTIC_GRADIENT_DESCENT) // use stochastic gradient descent as an optimization algorithm
            .iterations(1)
            .activation(Activation.TANH)
            .weightInit(WeightInit.XAVIER_UNIFORM)
            .learningRate(rate) //specify the learning rate
//            .updater(Updater.NESTEROVS).momentum(0.90) //specify the rate of change of the learning rate.
            .updater(Updater.RMSPROP).rmsDecay(0.9) //specify the rate of change of the learning rate.
//            .updater(Updater.ADAGRAD) //specify the rate of change of the learning rate.
//            .regularization(true).l1(1e-4) // regularize learning model
            .regularization(true).l2(1e-4) // regularize learning model
//            .regularization(true).dropOut(.75) // regularize learning model
            .list()
//            .layer(0, new ConvolutionLayer())
            .layer(0, new DenseLayer.Builder()
                .nIn(inputNum)
                .nOut((inputNum + outputNum) / 2)
//                .nOut(inputNum)
                .build())
            .layer(1, new DenseLayer.Builder()
                .nIn((inputNum + outputNum) / 2)
                .nOut((inputNum + outputNum) / 2 - 4)
//                .nOut(inputNum)
                .build())
//            .layer(2, new DenseLayer.Builder()
//                .nIn((inputNum + outputNum) / 2 - 2)
//                .nOut((inputNum + outputNum) / 2 - 4)
////                .nOut(inputNum)
//                .build())
//            .layer(1, new DenseLayer.Builder()
//                .nIn(inputNum)
//                .nOut(inputNum)
//                .build())
//            .layer(1, new BatchNormalization.Builder()
//                .nIn(inputNum)
//                .nOut(inputNum)
//                .build())
            .layer(2, new OutputLayer.Builder(LossFunctions.LossFunction.RECONSTRUCTION_CROSSENTROPY)
//                .nIn(10)
                .nIn((inputNum + outputNum) / 2 - 4)
//                .nIn(inputNum)
                .nOut(outputNum)
                .activation(Activation.SOFTMAX)
                .build())
            .pretrain(false).backprop(true) //use backpropagation to adjust weights
            .build();

        MultiLayerNetwork model = new MultiLayerNetwork(conf);
        model.init();
        return model;
    }
}
