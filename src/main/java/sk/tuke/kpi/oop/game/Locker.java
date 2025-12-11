package sk.tuke.kpi.oop.game;

import sk.tuke.kpi.gamelib.framework.AbstractActor;
import sk.tuke.kpi.gamelib.graphics.Animation;
import sk.tuke.kpi.gamelib.Scene;
import sk.tuke.kpi.oop.game.characters.Ripley;
import sk.tuke.kpi.oop.game.items.Usable;
import sk.tuke.kpi.oop.game.items.Hammer;

public class Locker extends AbstractActor implements Usable<Ripley> {

    private boolean used;

    public Locker() {
        this.used = false;
        setAnimation(new Animation("sprites/locker.png"));
    }

    @Override
    public void useWith(Ripley ripley) {
        if (used) return;
        if (ripley == null) return;

        Scene scene = getScene();
        if (scene == null) return;

        Hammer hammer = new Hammer();
        scene.addActor(hammer, getPosX(), getPosY());

        used = true;
    }

    @Override
    public Class<Ripley> getUsingActorClass() {
        return Ripley.class;
    }
}
