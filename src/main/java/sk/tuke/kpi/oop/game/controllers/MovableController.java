package sk.tuke.kpi.oop.game.controllers;

import sk.tuke.kpi.gamelib.Input;
import sk.tuke.kpi.gamelib.KeyboardListener;
import sk.tuke.kpi.oop.game.Movable;
import sk.tuke.kpi.oop.game.actions.Move;
import sk.tuke.kpi.oop.game.Direction;
import sk.tuke.kpi.oop.game.characters.Ripley;

import java.util.HashSet;
import java.util.Map;
import java.util.Set;

@SuppressWarnings({"unchecked", "rawtypes"})
public class MovableController implements KeyboardListener {

    private final Movable actor;

    private final Map<Input.Key, Direction> keyDirectionMap = Map.ofEntries(
        Map.entry(Input.Key.UP, Direction.NORTH),
        Map.entry(Input.Key.DOWN, Direction.SOUTH),
        Map.entry(Input.Key.LEFT, Direction.WEST),
        Map.entry(Input.Key.RIGHT, Direction.EAST)
    );

    private final Set<Input.Key> pressedKeys = new HashSet<>();

    private Move currentMove;

    public MovableController(Movable actor) {
        this.actor = actor;
    }

    private void startMove(Direction direction) {
        if (actor == null || direction == null) return;
        if (currentMove != null && !currentMove.isDone()) {
            currentMove.stop();
        }
        currentMove = new Move(direction, Float.MAX_VALUE);
        currentMove.scheduleFor(actor);
    }

    private void stopMove() {
        if (currentMove != null && !currentMove.isDone()) {
            currentMove.stop();
        }
        currentMove = null;
    }

    private void updateMovement() {
        if (actor instanceof Ripley) {
            Ripley ripley = (Ripley) actor;
            if (ripley.getHealth().getValue() <= 0) {
                stopMove();
                return;
            }
        }

        Direction direction = computeDirection();

        if (direction == null || direction == Direction.NONE) {
            stopMove();
        } else {
            startMove(direction);
        }
    }

    private Direction computeDirection() {
        boolean up = pressedKeys.contains(Input.Key.UP);
        boolean down = pressedKeys.contains(Input.Key.DOWN);
        boolean left = pressedKeys.contains(Input.Key.LEFT);
        boolean right = pressedKeys.contains(Input.Key.RIGHT);

        if (up && right) return Direction.NORTHEAST;
        if (up && left) return Direction.NORTHWEST;
        if (down && right) return Direction.SOUTHEAST;
        if (down && left) return Direction.SOUTHWEST;
        if (up) return Direction.NORTH;
        if (down) return Direction.SOUTH;
        if (left) return Direction.WEST;
        if (right) return Direction.EAST;

        return Direction.NONE;
    }

    @Override
    public void keyPressed(Input.Key key) {
        if (!keyDirectionMap.containsKey(key) || actor == null) return;

        if (actor instanceof Ripley) {
            Ripley ripley = (Ripley) actor;
            if (ripley.getHealth().getValue() <= 0) return;
        }

        pressedKeys.add(key);
        updateMovement();
    }

    @Override
    public void keyReleased(Input.Key key) {
        if (!keyDirectionMap.containsKey(key) || actor == null) return;
        pressedKeys.remove(key);
        updateMovement();
    }
}
