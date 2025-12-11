package sk.tuke.kpi.oop.game;

import sk.tuke.kpi.gamelib.Scene;
import sk.tuke.kpi.gamelib.actions.Invoke;
import sk.tuke.kpi.gamelib.framework.AbstractActor;
import sk.tuke.kpi.gamelib.framework.actions.Loop;
import sk.tuke.kpi.gamelib.graphics.Animation;

public class Cooler extends AbstractActor implements Switchable {

    private final Reactor reactor;
    private final Animation fanAnimation;
    private boolean on;

    public Cooler(Reactor reactor) {
        this.reactor = reactor;
        this.on = false;

        this.fanAnimation = new Animation(
            "sprites/fan.png",
            32, 32,
            0.2f,
            Animation.PlayMode.LOOP_PINGPONG
        );

        setAnimation(fanAnimation);
        fanAnimation.pause();
    }

    @Override
    public void addedToScene(Scene scene) {
        super.addedToScene(scene);
        new Loop<>(new Invoke<>(this::coolReactor)).scheduleFor(this);
    }

    @Override
    public void turnOn() {
        on = true;
        fanAnimation.play();
    }

    @Override
    public void turnOff() {
        on = false;
        fanAnimation.pause();
    }

    @Override
    public boolean isOn() {
        return on;
    }

    private void coolReactor() {
        if (on && reactor != null) {
            reactor.decreaseTemperature(1);
        }
    }
}
