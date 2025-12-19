package sk.tuke.kpi.oop.game.items;

import sk.tuke.kpi.gamelib.graphics.Animation;
import sk.tuke.kpi.oop.game.Locker;

public class Ammo extends BreakableTool<Locker.Armed> implements Collectible {

    public Ammo() {
        super(50);

        setAnimation(new Animation(
            "sprites/ammo.png",
            16, 16,
            0.1f
        ));
    }

    @Override
    public void useWith(Locker.Armed armed) {
        if (armed == null || armed.getFirearm() == null) return;

        if (getRemainingUses() > 0) {
            armed.getFirearm().reload(15);
            super.useWith(armed);
        }
    }

    @Override
    public Class<Locker.Armed> getUsingActorClass() {
        return Locker.Armed.class;
    }
}
