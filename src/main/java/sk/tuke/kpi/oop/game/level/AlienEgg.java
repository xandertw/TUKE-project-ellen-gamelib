package sk.tuke.kpi.oop.game.scenarios.level;

import sk.tuke.kpi.gamelib.framework.AbstractActor;
import sk.tuke.kpi.gamelib.graphics.Animation;

public class AlienEgg extends AbstractActor {

    private boolean destroyed = false;

    public AlienEgg() {
        Animation animation = new Animation("sprites/alien_egg.png", 32, 32, 0.1f, Animation.PlayMode.LOOP_PINGPONG);
        setAnimation(animation);
        animation.pause();
    }

    public void destroy() {
        if (!destroyed) {
            destroyed = true;
            getAnimation().stop();
        }
    }

    public boolean isDestroyed() {
        return destroyed;
    }
}
