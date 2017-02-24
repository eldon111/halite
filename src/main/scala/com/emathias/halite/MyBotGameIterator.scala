package com.emathias.halite

import java.nio.file.{Files, Path}

import com.emathias.halite.model.Replay
import com.google.gson.Gson
import org.slf4j.LoggerFactory

import scala.collection.JavaConversions._
import scala.util.Random


class MyBotRandomMoveIterator(val moves: Iterator[MoveData], val seed: Long) extends Iterator[MoveData] {

  val log = LoggerFactory.getLogger(classOf[MyBotRandomMoveIterator])
  val groupSize = 1000000

  val random = Random
  random.setSeed(seed)

  val it = moves.grouped(groupSize)
    .map { group =>
      log.debug(s"shuffling $groupSize moves")
      random.shuffle(group)
    }
    .flatten

  override def hasNext = it.hasNext

  override def next() = it.next()
}

class MyBotMoveIterator(val turns: Iterator[Turn]) extends Iterator[MoveData] {

  var moveIterator = reloadIterator()

  override def hasNext = {
    moveIterator.hasNext || turns.hasNext
  }

  override def next(): MoveData = {
    if (moveIterator.hasNext) {
      moveIterator.next()
    } else {
      if (turns.hasNext) {
        moveIterator = reloadIterator()
        next()
      } else {
        throw new RuntimeException("no more moves!")
      }
    }
  }

  private def reloadIterator(): Iterator[MoveData] = {
    if (turns.hasNext) {
      val turn = turns.next()
      turn.moves.map(createMoveData(turn.turn, turn.gameMap)).iterator
    } else Nil.iterator
  }

  private def createMoveData(turn: Int, gameMap: GameMap)(entry: (Location, Move)) = {
    MoveData(turn, gameMap, entry._1, entry._2)
  }
}

object MyBotMoveIterator {
  def newIterator(replayDir: Path) = {
    new MyBotMoveIterator(new MyBotTurnIterator(new MyBotGameIterator(replayDir)))
  }
}

class MyBotTurnIterator(replays: Iterator[Replay]) extends Iterator[Turn] {

  var turnIterator = reloadIterator()

  override def hasNext = {
    turnIterator.hasNext || replays.hasNext
  }

  override def next(): Turn = {
    if (turnIterator.hasNext) {
      turnIterator.next()
    } else {
      if (replays.hasNext) {
        turnIterator = reloadIterator()
        next()
      } else {
        throw new RuntimeException("no more moves!")
      }
    }
  }

  private def reloadIterator(): Iterator[Turn] = {
    if (replays.hasNext) {
      val replay = replays.next()
      replay.frames.zip(replay.moves.toList.map(_.toMap)).zipWithIndex
        .map(createTurnData).iterator
    } else Nil.iterator
  }

  private def createTurnData(turn: ((GameMap, Map[Location, Move]), Int)) = {
    turn match {
      case ((map, moves), turnNum) => Turn(turnNum, map, moves)
    }
  }
}

class MyBotGameIterator(val replayDir: Path) extends Iterator[Replay] {

  val replayFiles = Files.list(replayDir).iterator().toIterator

  override def hasNext = replayFiles.hasNext

  override def next() = loadNextReplay()

  private def loadNextReplay(): Replay = {
    val replayFile = replayFiles.next()
    println(s"reading file ${replayFile.toString}...")

    MyBotReplayParser.parse(replayFile)
  }
}

case class Turn(turn: Int, gameMap: GameMap, moves: Map[Location, Move])

case class MoveData(turn: Int, gameMap: GameMap, location: Location, move: Move) {
  def featureArray() = {
    MyBotInputParser.parseFeatures(gameMap, location, turn)
  }

  def labelArray() = {
    MyBotInputParser.parseLabels(move)
  }

  override def toString = {
    MyBotInputParser.parseFeatures(gameMap, location, turn).toString
  }
}
