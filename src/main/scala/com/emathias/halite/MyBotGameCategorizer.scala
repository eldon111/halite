package com.emathias.halite

import java.nio.file.{Files, Path, Paths}

import scala.collection.JavaConversions._

/**
  * Created by eldon on 2/23/17.
  */
object MyBotGameCategorizer {

  def main(args: Array[String]): Unit = {
    println("starting categorizer in dir: games")
    categorize(Paths.get("games"))
  }

  def categorize(replayDir: Path) = {
    val replayFiles = Files.list(replayDir).iterator().filterNot(_.toFile.isDirectory)

    replayFiles.foreach { replayFile =>
      println(s"processing file: ${replayFile.getFileName}...")
      val replay = MyBotReplayParser.parse(replayFile)
      try {
        println(s" winning player: ${replay.winnerName} (${replay.winner})")
        val playerDir = replayDir.resolve(replay.winnerName)
        if (!playerDir.toFile.exists()) {
          Files.createDirectory(playerDir)
        }
        Files.move(replayFile, playerDir.resolve(replayFile.getFileName))
        println(s" moved to ${replay.winnerName}.")
      } catch {
        case e: Exception => println(" error processing file.")
      }
    }
  }
}
