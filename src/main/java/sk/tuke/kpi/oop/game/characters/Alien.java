package sk.tuke.kpi.oop.game.characters;

import sk.tuke.kpi.gamelib.Actor;
import sk.tuke.kpi.gamelib.Scene;
import sk.tuke.kpi.gamelib.actions.ActionSequence;
import sk.tuke.kpi.gamelib.actions.Invoke;
import sk.tuke.kpi.gamelib.actions.Wait;
import sk.tuke.kpi.gamelib.framework.AbstractActor;
import sk.tuke.kpi.gamelib.graphics.Animation;
import sk.tuke.kpi.oop.game.Direction;
import sk.tuke.kpi.oop.game.Movable;
import sk.tuke.kpi.oop.game.behaviours.Behaviour;

public class Alien extends AbstractActor implements Movable, Enemy, Alive {

    private final Health health;
    private final Behaviour<? super Alien> behaviour;

    public Alien() {
        this(100, null);
    }

    public Alien(int healthValue) {
        this(healthValue, null);
    }

    public Alien(Behaviour<? super Alien> behaviour) {
        this(100, behaviour);
    }

    public Alien(int healthValue, Behaviour<? super Alien> behaviour) {
        this.health = new Health(healthValue);
        this.behaviour = behaviour;

        Animation animation = new Animation(
            "sprites/alien.png",
            32, 32,
            0.1f,
            Animation.PlayMode.LOOP_PINGPONG
        );
        setAnimation(animation);
        animation.pause();

        this.health.onFatigued(() -> {
            Scene scene = getScene();
            if (scene != null) {
                scene.removeActor(this);
            }
        });
    }

    @Override
    public int getSpeed() {
        return 1;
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

        if (behaviour != null) {
            behaviour.setUp(this);
        }

        drainHealthLoop();
    }

    private void drainHealthLoop() {
        new ActionSequence<>(
            new Wait<>(0.1f),
            new Invoke<>(this::drainIntersecting),
            new Invoke<>(this::drainHealthLoop)
        ).scheduleFor(this);
    }

    private void drainIntersecting() {
        Scene scene = getScene();
        if (scene == null) return;

        for (Actor actor : scene.getActors()) {
            if (actor instanceof Alive && !(actor instanceof Enemy) && intersects(actor)) {
                ((Alive) actor).getHealth().drain(1);
            }
        }
    }
}
