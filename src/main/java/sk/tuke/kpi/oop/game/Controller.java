package sk.tuke.kpi.oop.game;

import sk.tuke.kpi.gamelib.framework.AbstractActor;
import sk.tuke.kpi.gamelib.graphics.Animation;

public class Controller extends AbstractActor {

    private Reactor reactor;

    public Controller(Reactor reactor) {
        this.reactor = reactor;

        Animation switchAnimation =
            new Animation("sprites/switch.png", 16, 16);
        setAnimation(switchAnimation);
    }

    public void toggle() {
        if (reactor == null) return;

        if (reactor.isRunning()) {
            reactor.turnOff();
        } else {
            reactor.turnOn();
        }
    }
}
