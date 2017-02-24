package com.emathias.halite

import java.nio.file.{Files, Path}

import com.emathias.halite.model.{RawReplay, Replay}
import com.google.gson.Gson

import scala.collection.JavaConversions._

/**
  * Created by eldon on 2/23/17.
  */
object MyBotReplayParser {

  val gson = new Gson()

  def parse(replayFile: Path): Replay = {
    val rawInput = Files.readAllLines(replayFile).mkString

    val rawReplay = gson.fromJson(rawInput, classOf[RawReplay])
    new Replay(rawReplay)
  }
}
