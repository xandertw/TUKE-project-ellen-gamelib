package sk.tuke.kpi.oop.game;

import sk.tuke.kpi.gamelib.framework.AbstractActor;
import sk.tuke.kpi.gamelib.graphics.Animation;
import sk.tuke.kpi.oop.game.characters.Ripley;
import sk.tuke.kpi.oop.game.items.Usable;

public class AmmoLocker extends AbstractActor implements Usable<Ripley> {

    private boolean used;

    public AmmoLocker() {
        this.used = false;
        setAnimation(new Animation("sprites/locker.png"));
    }

    @Override
    public void useWith(Ripley ripley) {
        if (used || ripley == null) return;
        if (ripley.getFirearm() == null) return;

        ripley.getFirearm().reload(15);
        used = true;
    }

    @Override
    public Class<Ripley> getUsingActorClass() {
        return Ripley.class;
    }

    public boolean isUsed() {
        return used;
    }
}
