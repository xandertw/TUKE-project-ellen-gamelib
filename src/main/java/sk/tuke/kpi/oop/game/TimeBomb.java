package sk.tuke.kpi.oop.game;

import sk.tuke.kpi.gamelib.actions.ActionSequence;
import sk.tuke.kpi.gamelib.actions.Invoke;
import sk.tuke.kpi.gamelib.actions.Wait;
import sk.tuke.kpi.gamelib.framework.AbstractActor;
import sk.tuke.kpi.gamelib.graphics.Animation;

public class TimeBomb extends AbstractActor {

    private final float delay;
    private boolean activated;

    private final Animation idleAnimation;
    private final Animation activatedAnimation;
    private final Animation explosionAnimation;

    public TimeBomb(float delay) {
        this.delay = delay;
        this.activated = false;

        idleAnimation = new Animation("sprites/bomb.png", 16, 16);
        activatedAnimation = new Animation("sprites/bomb_activated.png", 16, 16, 0.1f, Animation.PlayMode.LOOP_PINGPONG);
        explosionAnimation = new Animation("sprites/small_explosion.png", 16, 16, 0.05f, Animation.PlayMode.ONCE);

        setAnimation(idleAnimation);
    }

    public void activate() {
        if (activated) return;

        activated = true;
        setAnimation(activatedAnimation);

        new ActionSequence<>(
            new Wait<>(delay),
            new Invoke<>(this::explode)
        ).scheduleFor(this);
    }

    public boolean isActivated() {
        return activated;
    }

    protected void explode() {
        setAnimation(explosionAnimation);

        new ActionSequence<>(
            new Wait<>(1f),
            new Invoke<>(() -> {
                if (getScene() != null) {
                    getScene().removeActor(this);
                }
            })
        ).scheduleFor(this);
    }
}
