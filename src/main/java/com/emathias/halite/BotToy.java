package com.emathias.halite;

import org.deeplearning4j.gym.StepReply;
import org.deeplearning4j.rl4j.learning.NeuralNetFetchable;
import org.deeplearning4j.rl4j.mdp.MDP;
import org.deeplearning4j.rl4j.network.dqn.IDQN;
import org.deeplearning4j.rl4j.space.ArrayObservationSpace;
import org.deeplearning4j.rl4j.space.DiscreteSpace;
import org.deeplearning4j.rl4j.space.ObservationSpace;
import org.json.JSONObject;
import org.nd4j.linalg.api.ndarray.INDArray;
import org.nd4j.linalg.factory.Nd4j;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public class BotToy implements MDP<BotToyState, Direction, DirectionSpace> {

    private Logger log = LoggerFactory.getLogger("BotToy");
    private final int maxStep;
    private DirectionSpace actionSpace = new DirectionSpace();
    private ObservationSpace<BotToyState> observationSpace = new ArrayObservationSpace<>(new int[]{1});
    private BotToyState BotToyState;
    private NeuralNetFetchable<IDQN> fetchable;

    public BotToy(int maxStep) {
        this.maxStep = maxStep;
    }

//    public void printTest(int maxStep) {
//        INDArray input = Nd4j.create(maxStep, 1);
//
//        for (int output = 0; output < maxStep; ++output) {
//            input.putRow(output, Nd4j.create((new BotToyState(output, output)).toArray()));
//        }
//
//        INDArray var4 = this.fetchable.getNeuralNet().output(input);
//        this.log.info(var4.toString());
//    }

    public void close() {
    }

    public boolean isDone() {
        return this.BotToyState.getStep() == this.maxStep;
    }

    public BotToyState reset() {
//        if (this.fetchable != null) {
//            this.printTest(this.maxStep);
//        }

        this.BotToyState.myLocation.getSite().owner = 0;

        return this.BotToyState;// = new BotToyState(0, 0);
    }

    public StepReply<BotToyState> step(Direction d) {
        double reward = 0d;//this.BotToyState.getStep() % 2 == 0 ? (double) (1 - d) : (double) d;

//        this.BotToyState = new BotToyState(this.BotToyState.getI() + 1, this.BotToyState.getStep() + 1);

        return new StepReply<>(this.BotToyState, reward, this.isDone(), new JSONObject("{}"));
    }

    public BotToy newInstance() {
        BotToy BotToy = new BotToy(this.maxStep);
        BotToy.setFetchable(this.fetchable);
        return BotToy;
    }

    public DirectionSpace getActionSpace() {
        return this.actionSpace;
    }

    public ObservationSpace<BotToyState> getObservationSpace() {
        return this.observationSpace;
    }

    public void setFetchable(NeuralNetFetchable<IDQN> fetchable) {
        this.fetchable = fetchable;
    }
}