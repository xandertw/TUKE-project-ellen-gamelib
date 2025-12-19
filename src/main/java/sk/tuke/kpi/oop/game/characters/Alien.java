package sk.tuke.kpi.oop.game.characters;

import sk.tuke.kpi.gamelib.framework.AbstractActor;
import sk.tuke.kpi.gamelib.graphics.Animation;
import sk.tuke.kpi.gamelib.actions.Invoke;
import sk.tuke.kpi.gamelib.actions.When;
import sk.tuke.kpi.oop.game.behaviours.Behaviour;
import sk.tuke.kpi.oop.game.Direction;

public class Alien extends AbstractActor implements sk.tuke.kpi.oop.game.Movable, Alive, Enemy {

    private Health health;
    private Behaviour<? super Alien> behaviour;

    public Alien() {
        this(100, null);
    }

    public Alien(int health) {
        this(health, null);
    }

    public Alien(Behaviour<? super Alien> behaviour) {
        this(100, behaviour);
    }

    public Alien(int health, Behaviour<? super Alien> behaviour) {
        this.health = new Health(health);
        this.behaviour = behaviour;
        setAnimation(new Animation("sprites/alien.png", 32, 32, 0.1f, Animation.PlayMode.LOOP_PINGPONG));
    }

    @Override
    public void addedToScene(sk.tuke.kpi.gamelib.Scene scene) {
        super.addedToScene(scene);
        if (behaviour != null) {
            behaviour.setUp(this);
        }

        new When<>(
            actor -> this.getScene() != null,
            new Invoke<>(() -> damageNearbyAlive())
        ).scheduleFor(this);
    }

    private void damageNearbyAlive() {
        if (getScene() == null) return;

        for (sk.tuke.kpi.gamelib.Actor actor : getScene().getActors()) {
            if (actor instanceof Alive && !(actor instanceof Enemy)) {
                if (this.intersects(actor)) {
                    ((Alive) actor).getHealth().drain(1);
                }
            }
        }
    }

    @Override
    public Health getHealth() {
        return health;
    }

    @Override
    public int getSpeed() {
        return 1;
    }

    @Override
    public void startedMoving(Direction direction) {
        setAnimation(new Animation("sprites/alien.png", 32, 32, 0.1f, Animation.PlayMode.LOOP_PINGPONG));
    }

    @Override
    public void stoppedMoving() {
        setAnimation(new Animation("sprites/alien.png", 32, 32, 0.1f, Animation.PlayMode.LOOP_PINGPONG));
    }
}
