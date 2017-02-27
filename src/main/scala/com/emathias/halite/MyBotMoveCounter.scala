package com.emathias.halite

import java.nio.file.{Files, Paths, StandardOpenOption}

import com.google.gson.Gson

object MyBotMoveCounter {

  val gson = new Gson()

  def main(args: Array[String]): Unit = {
    val moveIterator = new MyBotRandomMoveIterator(MyBotMoveIterator.newIterator(Paths.get("games/shummie v86")), 123)

    var count = 0
    moveIterator.grouped(1000).foreach { moves =>
      count += moves.size
    }

    println(count)
  }
}
