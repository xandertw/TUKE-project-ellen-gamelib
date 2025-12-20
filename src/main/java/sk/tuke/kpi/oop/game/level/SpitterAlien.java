package sk.tuke.kpi.oop.game.scenarios.level;

import sk.tuke.kpi.gamelib.graphics.Animation;
import sk.tuke.kpi.gamelib.Scene;
import sk.tuke.kpi.oop.game.characters.Alien;
import sk.tuke.kpi.oop.game.items.Hammer;
import sk.tuke.kpi.oop.game.behaviours.Behaviour;

public class SpitterAlien extends Alien {

    private static boolean hammerDropped = false;

    public SpitterAlien(Behaviour<Alien> behaviour) {
        super(50, behaviour);
        setAnimation(new Animation("sprites/spitter_alien.png", 32, 32, 0.1f, Animation.PlayMode.LOOP_PINGPONG));
        getHealth().onFatigued(() -> dropHammer());
    }

    private void dropHammer() {
        if (hammerDropped) return;
        Scene scene = getScene();
        if (scene != null) {
            Hammer hammer = new Hammer();
            scene.addActor(hammer, getPosX(), getPosY());
            hammerDropped = true;
        }
    }

    public void checkAndDropHammer() {
        if (getHealth().getValue() <= 0 && !hammerDropped) {
            dropHammer();
        }
    }
}
