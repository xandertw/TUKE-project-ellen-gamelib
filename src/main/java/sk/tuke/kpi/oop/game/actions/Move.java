package sk.tuke.kpi.oop.game.actions;

import sk.tuke.kpi.gamelib.Actor;
import sk.tuke.kpi.gamelib.Scene;
import sk.tuke.kpi.gamelib.actions.Action;
import sk.tuke.kpi.oop.game.characters.Direction;
import sk.tuke.kpi.oop.game.characters.Movable;
import sk.tuke.kpi.oop.game.openables.Door;

public class Move implements Action<Movable> {

    private Movable actor;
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
    public Movable getActor() {
        return actor;
    }

    @Override
    public void setActor(Movable actor) {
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
        if (done || actor == null || direction == null) return;

        if (!started) {
            actor.startedMoving(direction);
            started = true;
        }

        int dx = direction.getDx() * actor.getSpeed();
        int dy = direction.getDy() * actor.getSpeed();

        int oldX = actor.getPosX();
        int oldY = actor.getPosY();
        int newX = oldX + dx;
        int newY = oldY + dy;

        actor.setPosition(newX, newY);

        Scene scene = actor.getScene();
        if (scene != null) {
            boolean blockedByWall = scene.getMap().intersectsWithWall((Actor) actor);

            boolean blockedByDoor = false;
            for (Actor other : scene.getActors()) {
                if (other instanceof Door) {
                    Door door = (Door) other;
                    if (!door.isOpen() && ((Actor) actor).intersects(door)) {
                        blockedByDoor = true;
                        break;
                    }
                }
            }

            if (blockedByWall || blockedByDoor) {
                actor.setPosition(oldX, oldY);
                if (blockedByWall) {
                    actor.collidedWithWall();
                }
                stopInternal();
                return;
            }
        }

        elapsedTime += deltaTime;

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
