package com.emathias.halite

import org.deeplearning4j.scalnet.layers.{Dense, DenseOutput}
import org.deeplearning4j.scalnet.models.{Model, Sequential}
import org.deeplearning4j.scalnet.regularizers.L2
import org.nd4j.linalg.activations.Activation
import org.nd4j.linalg.lossfunctions.LossFunctions.LossFunction

object MyBotScalaModelFactory {

//  private val inputNum = MyBotInputParser.FEATURE_COUNT
  private val outputNum = 5 // number of output classes

  val VISIBLE_DISTANCE = 4
  val input_dim = 4 * (2 * VISIBLE_DISTANCE + 1) * (2 * VISIBLE_DISTANCE + 1)

  def initModel(rate: Double, rngSeed: Int): Model = {
    val model = new Sequential(rngSeed)
    model.add(new Dense(512, input_dim, activation = Activation.LEAKYRELU.name(), regularizer = L2()))
    model.add(new Dense(512, input_dim, activation = Activation.LEAKYRELU.name(), regularizer = L2()))
    model.add(new Dense(512, input_dim, activation = Activation.LEAKYRELU.name(), regularizer = L2()))
    model.add(new DenseOutput(outputNum, activation = Activation.SOFTMAX.name(), lossFunction = LossFunction.RECONSTRUCTION_CROSSENTROPY))
//    model.compile(LossFunction.RECONSTRUCTION_CROSSENTROPY)
    model
  }
}
