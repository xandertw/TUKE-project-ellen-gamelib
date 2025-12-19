package sk.tuke.kpi.oop.game.actions;

import sk.tuke.kpi.gamelib.Actor;
import sk.tuke.kpi.gamelib.Scene;
import sk.tuke.kpi.gamelib.actions.Action;
import sk.tuke.kpi.oop.game.Direction;
import sk.tuke.kpi.oop.game.Keeper;
import sk.tuke.kpi.oop.game.openables.Door;

public class Move implements Action<Keeper.Movable> {

    private Keeper.Movable actor;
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
    public Keeper.Movable getActor() {
        return actor;
    }

    @Override
    public void setActor(Keeper.Movable actor) {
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
        if (shouldSkipExecution()) {
            return;
        }

        handleMovementStart();

        int oldX = actor.getPosX();
        int oldY = actor.getPosY();

        moveActorInDirection();

        if (isBlocked(oldX, oldY)) {
            return;
        }

        updateElapsedTime(deltaTime);
        checkDurationComplete();
    }

    private boolean shouldSkipExecution() {
        return done || actor == null || direction == null;
    }

    private void handleMovementStart() {
        if (!started) {
            actor.startedMoving(direction);
            started = true;
        }
    }

    private void moveActorInDirection() {
        int dx = direction.getDx() * actor.getSpeed();
        int dy = direction.getDy() * actor.getSpeed();
        int newX = actor.getPosX() + dx;
        int newY = actor.getPosY() + dy;
        actor.setPosition(newX, newY);
    }

    private boolean isBlocked(int oldX, int oldY) {
        Scene scene = actor.getScene();
        if (scene == null) {
            return false;
        }

        boolean blockedByWall = scene.getMap().intersectsWithWall((Actor) actor);
        boolean blockedByDoor = isBlockedByClosedDoor(scene);

        if (blockedByWall || blockedByDoor) {
            handleCollision(oldX, oldY, blockedByWall);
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

    private void handleCollision(int oldX, int oldY, boolean wasWall) {
        actor.setPosition(oldX, oldY);
        if (wasWall) {
            actor.collidedWithWall();
        }
        stopInternal();
    }

    private void updateElapsedTime(float deltaTime) {
        elapsedTime += deltaTime;
    }

    private void checkDurationComplete() {
        if (duration == 0f || elapsedTime + 1e-5f >= duration) {
            stopInternal();
        }
    }

    private void stopInternal() {
        done = true;
        if (actor != null) {
            actor.stoppedMoving();
        }
    }

    public void stop() {
        if (!done) {
            stopInternal();
        }
    }
}
