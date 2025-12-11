package sk.tuke.kpi.oop.game.items;

import sk.tuke.kpi.gamelib.graphics.Animation;

public class Hammer extends BreakableTool<Repairable> implements Collectible {

    public Hammer() {
        super(4);
        setAnimation(new Animation("sprites/hammer.png"));
    }

    @Override
    public void useWith(Repairable repairable) {
        if (repairable == null) return;

        if (repairable.repair()) {
            super.useWith(repairable);
        }
    }

    @Override
    public Class<Repairable> getUsingActorClass() {
        return Repairable.class;
    }
}
