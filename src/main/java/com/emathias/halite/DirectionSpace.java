package com.emathias.halite;

import org.deeplearning4j.rl4j.space.ActionSpace;

public class DirectionSpace implements ActionSpace<Direction> {

    //size of the space also defined as the number of different actions
    private final int size;

    public DirectionSpace() {
        this.size = Direction.DIRECTIONS.length;
    }

    @Override
    public Direction randomAction() {
        return Direction.randomDirection();
    }

    @Override
    public Object encode(Direction a) {
        return a;
    }

    @Override
    public Direction noOp() {
        return Direction.STILL;
    }

    @Override
    public int getSize() {
        return size;
    }

}
