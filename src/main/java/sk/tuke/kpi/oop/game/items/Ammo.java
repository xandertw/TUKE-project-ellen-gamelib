package sk.tuke.kpi.oop.game.items;

import sk.tuke.kpi.gamelib.graphics.Animation;
import sk.tuke.kpi.oop.game.characters.Armed;

public class Ammo extends BreakableTool<Armed> implements Collectible {

    public Ammo() {
        super(50);
        setAnimation(new Animation("sprites/ammo.png", 16, 16, 0.1f));
    }

    @Override
    public void useWith(Armed armed) {
        if (armed == null || armed.getFirearm() == null) return;

        if (getRemainingUses() > 0) {
            armed.getFirearm().reload(15);
            super.useWith(armed);

            if (getRemainingUses() <= 0 && getScene() != null) {
                getScene().removeActor(this);
            }
        }
    }

    @Override
    public Class<Armed> getUsingActorClass() {
        return Armed.class;
    }
}
