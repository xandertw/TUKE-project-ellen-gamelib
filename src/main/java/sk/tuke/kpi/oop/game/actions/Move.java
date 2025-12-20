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
        this.elapsedTime = 0f;
        this.done = false;
        this.started = false;
    }

    public Move(Direction direction) {
        this(direction, 0f);
    }

    @Override
    public M getActor() {
        return actor;
    }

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
        if (done || direction == null) return;

        if (actor == null) {
            done = true;
            return;
        }

        if (actor instanceof Actor) {
            if (((Actor) actor).getScene() == null) {
                done = true;
                return;
            }
        }

        if (!started) {
            actor.startedMoving(direction);
            started = true;
        }

        int oldX = ((Actor) actor).getPosX();
        int oldY = ((Actor) actor).getPosY();

        int dx = (int) (direction.getDx() * actor.getSpeed());
        int dy = (int) (direction.getDy() * actor.getSpeed());
        ((Actor) actor).setPosition(oldX + dx, oldY + dy);

        if (isBlocked(oldX, oldY)) return;

        elapsedTime += deltaTime;

        if (duration == 0f || elapsedTime + 1e-5f >= duration) {
            stopInternal();
        }
    }

    private boolean isBlocked(int oldX, int oldY) {
        Scene scene = ((Actor) actor).getScene();
        if (scene == null) return false;

        boolean blockedByWall = scene.getMap().intersectsWithWall((Actor) actor);
        boolean blockedByDoor = isBlockedByClosedDoor(scene);

        if (blockedByWall || blockedByDoor) {
            ((Actor) actor).setPosition(oldX, oldY);
            if (blockedByWall) actor.collidedWithWall();
            stopInternal();
            return true;
        }

        return false;
    }

    private boolean isBlockedByClosedDoor(Scene scene) {
        for (Actor other : scene.getActors()) {
            if (other instanceof Door) {
                Door door = (Door) other;
                if (!door.isOpen() && ((Actor) actor).intersects(door)) {
                    return true;
                }
            }
        }
        return false;
    }

    private void stopInternal() {
        done = true;
        if (actor == null) return;
        actor.stoppedMoving();
    }

    public void stop() {
        if (!done) stopInternal();
    }
}
