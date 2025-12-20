package sk.tuke.kpi.oop.game.actions;

import sk.tuke.kpi.gamelib.Actor;
import sk.tuke.kpi.gamelib.Scene;
import sk.tuke.kpi.gamelib.actions.Action;
import sk.tuke.kpi.oop.game.Direction;
import sk.tuke.kpi.oop.game.Movable;
import sk.tuke.kpi.oop.game.openables.Door;

public class Move<M extends Movable> implements Action<M> {

    private M actor;
    private final Direction direction;
    private final float duration;

    private float elapsedTime;
    private boolean done;
    private boolean started;

    public Move(Direction direction, float duration) {
        this.direction = direction;
        this.duration = duration;
        reset();
    }

    public Move(Direction direction) {
        this(direction, 0f);
    }

    @Override
    public M getActor() {
        return actor;
    }

    @SuppressWarnings("unchecked")
    @Override
    public void setActor(M actor) {
        this.actor = actor;
    }

    @Override
    public boolean isDone() {
        return done;
    }

    @Override
    public void reset() {
        elapsedTime = 0f;
        done = false;
        started = false;
    }

    @Override
    public void execute(float deltaTime) {
        if (shouldSkip()) return;

        startIfNeeded();

        int oldX = actor.getPosX();
        int oldY = actor.getPosY();

        moveStep();

        if (isBlocked((Actor) actor)) {
            rollback(oldX, oldY);
            stopInternal();
            return;
        }

        updateTime(deltaTime);
        stopIfDurationReached();
    }

    public void stop() {
        if (!done) stopInternal();
    }

    private boolean shouldSkip() {
        return done || actor == null || direction == null;
    }

    private void startIfNeeded() {
        if (!started) {
            actor.startedMoving(direction);
            started = true;
        }
    }

    private void moveStep() {
        int dx = (int) (direction.getDx() * actor.getSpeed());
        int dy = (int) (direction.getDy() * actor.getSpeed());
        actor.setPosition(actor.getPosX() + dx, actor.getPosY() + dy);
    }

    private boolean isBlocked(Actor movingActor) {
        Scene scene = movingActor.getScene();
        if (scene == null) return false;

        if (scene.getMap().intersectsWithWall(movingActor)) return true;
        return intersectsClosedDoor(scene, movingActor);
    }

    private boolean intersectsClosedDoor(Scene scene, Actor movingActor) {
        for (Actor a : scene.getActors()) {
            if (!(a instanceof Door)) continue;

            Door door = (Door) a;
            if (door.isOpen()) continue;

            if (movingActor.intersects(door)) return true;
        }
        return false;
    }

    private void rollback(int oldX, int oldY) {
        actor.setPosition(oldX, oldY);
        actor.collidedWithWall();
    }

    private void updateTime(float deltaTime) {
        elapsedTime += deltaTime;
    }

    private void stopIfDurationReached() {
        if (duration == 0f) {
            stopInternal();
            return;
        }
        if (elapsedTime + 1e-5f >= duration) {
            stopInternal();
        }
    }

    private void stopInternal() {
        done = true;
        if (actor != null) actor.stoppedMoving();
    }
}
