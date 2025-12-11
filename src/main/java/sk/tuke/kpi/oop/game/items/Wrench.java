package sk.tuke.kpi.oop.game.items;

import sk.tuke.kpi.gamelib.Actor;
import sk.tuke.kpi.gamelib.graphics.Animation;

public class Wrench extends BreakableTool<Actor> implements Collectible {

    public Wrench() {
        super(2);
        setAnimation(new Animation("sprites/wrench.png", 16, 16));
    }

    @Override
    public void useWith(Actor actor) {
        if (actor == null) return;
        super.useWith(actor);
    }

    @Override
    public Class<Actor> getUsingActorClass() {
        return Actor.class;
    }
}
