package sk.tuke.kpi.oop.game.items;

import sk.tuke.kpi.gamelib.Actor;
import sk.tuke.kpi.gamelib.graphics.Animation;

public class Mjolnir extends BreakableTool<Actor> implements Collectible {

    public Mjolnir() {
        super(4);
        setAnimation(new Animation("sprites/mjolnir.png", 16, 16));
    }

    @Override
    public Class<Actor> getUsingActorClass() {
        return Actor.class;
    }
}
