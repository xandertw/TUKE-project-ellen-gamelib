package sk.tuke.kpi.oop.game.weapons;

import sk.tuke.kpi.gamelib.framework.AbstractActor;
import sk.tuke.kpi.gamelib.graphics.Animation;
import sk.tuke.kpi.oop.game.characters.Movable;
import sk.tuke.kpi.oop.game.characters.Direction;

public class Bullet extends AbstractActor implements Fireable, Movable {

    private final Animation animation;
    private int speed;

    public Bullet() {
        this.speed = 4;

        this.animation = new Animation(
            "sprites/bullet.png",
            16, 16,
            0.1f,
            Animation.PlayMode.LOOP_PINGPONG
        );

        setAnimation(animation);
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
}
