package sk.tuke.kpi.oop.game.scenarios.level;

import sk.tuke.kpi.gamelib.framework.AbstractActor;
import sk.tuke.kpi.gamelib.graphics.Animation;

public class PuzzleLight extends AbstractActor {

    private boolean lit = false;

    public PuzzleLight() {
        setAnimation(new Animation("sprites/light_off.png"));
    }

    public void turnOn() {
        if (!lit) {
            lit = true;
            setAnimation(new Animation("sprites/light_on.png"));
        }
    }

    public void turnOff() {
        if (lit) {
            lit = false;
            setAnimation(new Animation("sprites/light_off.png"));
        }
    }

    public boolean isLit() {
        return lit;
    }
}
