package com.emathias.halite

import java.nio.file.{Files, Path, Paths}

import com.emathias.halite.model.RawReplay
import com.google.gson.Gson
import org.apache.commons.math3.util.FastMath
import org.eclipse.collections.api.set.MutableSet
import org.nd4j.linalg.api.complex.IComplexNumber
import org.nd4j.linalg.api.ndarray.INDArray
import org.nd4j.linalg.api.ops.BaseTransformOp
import org.nd4j.linalg.api.rng.distribution.Distribution
import org.nd4j.linalg.factory.Nd4j
import org.nd4j.linalg.indexing.{INDArrayIndex, NDArrayIndex, SpecifiedIndex}
import org.nd4j.linalg.indexing.conditions._
import org.nd4j.linalg.ops.transforms.Transforms
import org.nd4j.linalg.util.{ArrayUtil, ComplexUtil, NDArrayUtil}
import org.nd4s.Implicits._
import play.api.libs.json.Json

import scala.collection.JavaConversions._
import scala.collection.mutable

object MyBotScalaInputParser {

  private val gson = new Gson()

  def main(args: Array[String]): Unit = {
    parseFile(Paths.get("games/shummie v86/ar1486965741-819715616.hlt"))
  }

  def parseInput(files: Seq[Path]): Seq[Array[Float]] = {
    files.flatMap(parseFile)
  }

  private def parseFile(file: Path): Array[Array[Float]] = {
    println(s"loading ${file.toString}")
    val replay = gson.fromJson(Files.readAllLines(file).mkString, classOf[RawReplay])
//    val replay = Json.parse(Files.readAllLines(file).mkString)

//    val rawFrames = (replay \ "frames").as[Array[Array[Array[Array[Float]]]]]
//    val frameShape = Array(rawFrames.length, rawFrames(0).length, rawFrames(0)(0).length, rawFrames(0)(0)(0).length)
    val frameShape = Array(replay.frames.length - 1, replay.frames(0).length, replay.frames(0)(0).length, replay.frames(0)(0)(0).length)
    val frames = Nd4j.create(ArrayUtil.flattenFloatArray(replay.frames.dropRight(1)), frameShape)

    val player = frames(->,->,->,0)
    val strength = frames(->,->,->,1)
    val prod = replay.productions.toNDArray.repmat(replay.num_frames - 1, replay.width, replay.height)

    val winner = replay.frames.takeRight(1).head.flatMap { fRow =>
      fRow.map { fCell =>
        fCell(0)
      }
    }.groupBy(player => player)
      .filter(_._1 > 0)
      .maxBy(_._2.length)
      ._1

    val extractedMoves = replay.moves.map { mFrame =>
      mFrame.map { mRow =>
        mRow.map { mCell =>
          val moveArray = Array(0f,0f,0f,0f,0f)
          moveArray.update(mCell.toInt, 1f)
          moveArray
        }
      }
    }
    val moveShape = Array(extractedMoves.length, extractedMoves(0).length, extractedMoves(0)(0).length, extractedMoves(0)(0)(0).length)
    val moves = Nd4j.create(ArrayUtil.flattenFloatArray(extractedMoves), moveShape)
//    val moves = Nd4j.create(Array.range(0, 5).map(_.toFloat)) eq Nd4j.create(ArrayUtil.flattenFloatArray(replay.moves), moveShape)(->,->,->)

    val playerSites = player.cond(new EqualsCondition(winner))
    val enemySites = player.cond(new And(new Not(new EqualsCondition(winner)), new Not(new EqualsCondition(0))))
    val ownerSites = playerSites - enemySites

    val inputs = Seq(ownerSites, prod / 20, strength / 255)
    val stackShape = Array(inputs.size) ++ moveShape.toList.dropRight(1)
//    val stacks = Nd4j.create(ArrayUtil.flattenFloatArray(???), stackShape)
    val stacks = Nd4j.create(inputs, stackShape).permute(1,0,2,3)

//    val testArr = Nd4j.rand(10, 10)
//    val testIndices1 = new SpecifiedIndex(1, 2, 3, 4, 5)
//    val testIndices2 = new SpecifiedIndex(2, 3, 4)
//    println(testArr)
////    println(testArr.get(testIndices1, testIndices2))
//    println(testArr.extract(Seq(testIndices1, testIndices2)))

    val playerIndices = playerSites.nonzero()
    val samplingRate = playerSites.mean(1,2).T.extract(Seq(playerIndices.head)) \ 1

//    println(samplingRate.shape.mkString(","))
//    println(moves.extract(playerIndices).shape.mkString(","))
//    println(moves.extract(playerIndices).dot(Nd4j.create(Array(1f,10f,10f,10f,10f)).T).shape.mkString(","))
    samplingRate.muli(moves.extract(playerIndices).dot(Nd4j.create(Array(1f,10f,10f,10f,10f)).T))
    samplingRate.divi(samplingRate.sumNumber())
    println(samplingRate)

//    playerIndices.foreach(println)
//    println(samplingRate)
    Distribution
    playerIndices
    samplingRate.dimShuffle()
    null
  }

  implicit class NDArrayHelpers(indArray: INDArray) {

    def extract(indices: Seq[INDArrayIndex]): INDArray = {
      val remainingShape = if (indArray.isRowVector) {
        Array(1)
      } else {
        indArray.shape().drop(indices.size)
      }
      val list = mutable.MutableList[INDArray]()
      while (indices.forall(_.hasNext)) {
        list += indArray.get(
          indices.map(_.next()).map(NDArrayIndex.point):_*
        )
      }
      indices.foreach(_.reset())
      Nd4j.create(list, list.length +: remainingShape)
    }

    def nonzero(): Seq[INDArrayIndex] = {

      def nonzeroHelper(arr: INDArray): Seq[Seq[Int]] = {
        val rank = if (arr.rank() > 2 || arr.size(0) > 1) arr.rank() else 1
        val indices: mutable.MutableList[Int] = mutable.MutableList.empty
        val childIndices: mutable.MutableList[mutable.MutableList[Int]] = mutable.MutableList.empty
        Range(1, rank).foreach(_ => childIndices += mutable.MutableList())

        if (rank > 1) {
          Range(0, arr.size(0)).foreach { index =>
            val newChildIndices = nonzeroHelper(arr.getRow(index))
            newChildIndices.last.foreach(_ => indices += index)
            childIndices.indices.foreach(index => childIndices(index) ++= newChildIndices(index))
          }
          indices +: childIndices
        } else {
          Seq(Range(0, arr.length())
            .filter(i => arr.getFloat(i) != 0f))
        }
      }

      nonzeroHelper(indArray)
        .map(indices => new SpecifiedIndex(indices:_*))
    }
  }

  implicit class NDArrayIndexHelpers(index: INDArrayIndex) {
    def uniqueIndices(): Array[Int] = {
      val list = mutable.MutableList[Int]()
      while (index.hasNext) {
        list += index.next()
      }
      index.reset()
      list.sorted.distinct.toArray
    }
  }
}

