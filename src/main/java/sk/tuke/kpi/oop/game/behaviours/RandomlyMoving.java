package sk.tuke.kpi.oop.game.behaviours;

import sk.tuke.kpi.gamelib.actions.ActionSequence;
import sk.tuke.kpi.gamelib.actions.Invoke;
import sk.tuke.kpi.gamelib.actions.Wait;
import sk.tuke.kpi.oop.game.Movable;
import sk.tuke.kpi.oop.game.Direction;
import sk.tuke.kpi.oop.game.actions.Move;

import java.util.Random;

public class RandomlyMoving implements Behaviour<Movable> {

    private final Random random = new Random();

    @Override
    public void setUp(Movable actor) {
        if (actor == null) return;

        moveRandomly(actor);
    }

    @SuppressWarnings("unchecked")
    private void moveRandomly(Movable actor) {
        Direction dir = getRandomDirection();
        float dur = getRandomDuration();

        new ActionSequence<>(
            new Move<>(dir, dur),
            new Wait<>(0.1f),
            new Invoke<>(() -> moveRandomly(actor))
        ).scheduleFor(actor);
    }

    private Direction getRandomDirection() {
        Direction[] directions = Direction.values();
        return directions[random.nextInt(directions.length)];
    }

    private float getRandomDuration() {
        return random.nextFloat() * 2 + 1;
    }
}
