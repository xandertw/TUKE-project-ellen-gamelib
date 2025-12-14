package sk.tuke.kpi.oop.game.weapons;

import sk.tuke.kpi.gamelib.Scene;
import sk.tuke.kpi.gamelib.Actor;
import sk.tuke.kpi.gamelib.framework.AbstractActor;
import sk.tuke.kpi.gamelib.graphics.Animation;
import sk.tuke.kpi.oop.game.characters.Movable;
import sk.tuke.kpi.oop.game.characters.Direction;
import sk.tuke.kpi.oop.game.characters.Alive;
import sk.tuke.kpi.gamelib.actions.Invoke;

public class Bullet extends AbstractActor implements Fireable, Movable {

    private final Animation animation;
    private int speed;
    private Actor shooter;

    public Bullet() {
        this.speed = 4;
        this.animation = new Animation("sprites/bullet.png", 16, 16, 0.1f, Animation.PlayMode.LOOP_PINGPONG);
        setAnimation(animation);
    }

    public void setShooter(Actor shooter) {
        this.shooter = shooter;
    }

    @Override
    public int getSpeed() {
        return speed;
    }

    @Override
    public void startedMoving(Direction direction) {
        getAnimation().setRotation(direction.getAngle());
        getAnimation().play();
    }

    @Override
    public void stoppedMoving() {
        getAnimation().stop();
    }

    @Override
    public void collidedWithWall() {
        if (getScene() != null) {
            getScene().removeActor(this);
        }
    }

    @Override
    public void addedToScene(Scene scene) {
        super.addedToScene(scene);
        checkCollisions();
    }

    private void checkCollisions() {
        if (getScene() == null) return;

        for (Actor actor : getScene().getActors()) {
            if (actor == shooter) continue;
            if (actor instanceof Alive && this.intersects(actor)) {
                ((Alive) actor).getHealth().drain(15);
                getScene().removeActor(this);
                return;
            }
        }

        new Invoke<>(this::checkCollisions).scheduleFor(this);
    }
}
