package sk.tuke.kpi.oop.game.characters;

import sk.tuke.kpi.gamelib.Scene;
import sk.tuke.kpi.gamelib.Actor;
import sk.tuke.kpi.gamelib.framework.AbstractActor;
import sk.tuke.kpi.gamelib.graphics.Animation;
import sk.tuke.kpi.gamelib.actions.Invoke;
import sk.tuke.kpi.gamelib.actions.ActionSequence;
import sk.tuke.kpi.gamelib.actions.Wait;

public class Alien extends AbstractActor implements Movable, Enemy, Alive {

    private final Animation animation;
    private int speed;
    private Health health;

    public Alien() {
        this(100);
    }

    public Alien(int healthValue) {
        this.speed = 1;
        this.health = new Health(healthValue);

        this.animation = new Animation(
            "sprites/alien.png",
            32, 32,
            0.1f,
            Animation.PlayMode.LOOP_PINGPONG
        );

        setAnimation(animation);
        animation.pause();

        this.health.onFatigued(() -> {
            if (getScene() != null) {
                getScene().removeActor(this);
            }
        });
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
        getAnimation().pause();
    }

    @Override
    public Health getHealth() {
        return health;
    }

    @Override
    public void addedToScene(Scene scene) {
        super.addedToScene(scene);
        drainHealthLoop();
    }

    private void drainHealthLoop() {
        new ActionSequence<>(
            new Invoke<>(() -> {
                if (getScene() == null) return;

                for (Actor actor : getScene().getActors()) {
                    if (actor instanceof Alive && !(actor instanceof Enemy)) {
                        if (this.intersects(actor)) {
                            ((Alive) actor).getHealth().drain(1);
                        }
                    }
                }
            }),
            new Wait<>(1),
            new Invoke<>(this::drainHealthLoop)
        ).scheduleFor(this);
    }
}
