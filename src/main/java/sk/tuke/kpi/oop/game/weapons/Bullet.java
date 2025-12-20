package sk.tuke.kpi.oop.game.weapons;

import sk.tuke.kpi.gamelib.Actor;
import sk.tuke.kpi.gamelib.Scene;
import sk.tuke.kpi.gamelib.actions.Invoke;
import sk.tuke.kpi.gamelib.framework.AbstractActor;
import sk.tuke.kpi.gamelib.graphics.Animation;
import sk.tuke.kpi.oop.game.Direction;
import sk.tuke.kpi.oop.game.Movable;
import sk.tuke.kpi.oop.game.characters.Alive;

public class Bullet extends AbstractActor implements Fireable, Movable {

    private int speed;
    private Actor shooter;

    public Bullet() {
        this.speed = 4;
        Animation animation = new Animation(
            "sprites/bullet.png",
            16,
            16,
            0.1f,
            Animation.PlayMode.LOOP_PINGPONG
        );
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
        Animation anim = getAnimation();
        if (anim == null) return;
        anim.setRotation(direction.getAngle());
        anim.play();
    }

    @Override
    public void stoppedMoving() {
        Animation anim = getAnimation();
        if (anim == null) return;
        anim.stop();
    }

    @Override
    public void collidedWithWall() {
        Scene scene = getScene();
        if (scene != null) {
            scene.removeActor(this);
        }
    }

    @Override
    public void addedToScene(Scene scene) {
        super.addedToScene(scene);
        checkCollisions();
    }

    private void checkCollisions() {
        Scene scene = getScene();
        if (scene == null) return;

        for (Actor actor : scene.getActors()) {
            if (actor == shooter) continue;
            if (actor instanceof Alive && intersects(actor)) {
                ((Alive) actor).getHealth().drain(15);
                scene.removeActor(this);
                return;
            }
        }

        new Invoke<>(this::checkCollisions).scheduleFor(this);
    }
}
