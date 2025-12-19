package sk.tuke.kpi.oop.game;

import sk.tuke.kpi.gamelib.Actor;
import sk.tuke.kpi.gamelib.framework.AbstractActor;
import sk.tuke.kpi.gamelib.graphics.Animation;
import sk.tuke.kpi.oop.game.characters.Ripley;
import sk.tuke.kpi.oop.game.items.Usable;
import sk.tuke.kpi.oop.game.items.AccessCard;
import sk.tuke.kpi.oop.game.weapons.Firearm;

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

        AccessCard key = new AccessCard();
        ripley.getBackpack().add(key);

        used = true;
    }

    @Override
    public Class<Ripley> getUsingActorClass() {
        return Ripley.class;
    }

    public static interface Armed extends Actor {
        Firearm getFirearm();
        void setFirearm(Firearm weapon);
    }
}
