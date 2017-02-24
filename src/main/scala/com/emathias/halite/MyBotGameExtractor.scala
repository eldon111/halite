package com.emathias.halite

import java.nio.file.{Files, Paths, StandardOpenOption}

import com.google.gson.Gson

object MyBotGameExtractor {

  val gson = new Gson()

  def main(args: Array[String]): Unit = {
    val moveIterator = MyBotMoveIterator.newIterator(Paths.get("games"))

    val trainingWriter = Files.newBufferedWriter(Paths.get("training.txt"), StandardOpenOption.CREATE, StandardOpenOption.TRUNCATE_EXISTING)
    val testingWriter = Files.newBufferedWriter(Paths.get("testing.txt"), StandardOpenOption.CREATE, StandardOpenOption.TRUNCATE_EXISTING)
    try {
      moveIterator.grouped(1000).foreach { moves =>
        testingWriter.append(gson.toJson(Inputs(moves.head.featureArray(), moves.head.labelArray())))
        testingWriter.newLine()
        moves.drop(1).foreach { move =>
          trainingWriter.append(gson.toJson(Inputs(move.featureArray(), move.labelArray())))
          trainingWriter.newLine()
        }
      }
    } finally {
      trainingWriter.close()
      testingWriter.close()
    }
  }

  case class Inputs(features: Array[Float], labels: Array[Float])
}
