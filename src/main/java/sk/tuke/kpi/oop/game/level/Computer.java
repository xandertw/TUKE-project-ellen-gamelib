package sk.tuke.kpi.oop.game.scenarios.level;

import sk.tuke.kpi.gamelib.framework.AbstractActor;
import sk.tuke.kpi.gamelib.graphics.Animation;
import sk.tuke.kpi.gamelib.Scene;
import sk.tuke.kpi.oop.game.characters.Ripley;
import sk.tuke.kpi.oop.game.items.Usable;
import sk.tuke.kpi.oop.game.items.Hammer;
import sk.tuke.kpi.oop.game.items.Collectible;

public class Computer extends AbstractActor implements Usable<Ripley> {

    private boolean repaired = false;
    private boolean doorOpened = false;

    public Computer() {
        setAnimation(new Animation("sprites/computer.png", 80, 48, 0.2f, Animation.PlayMode.LOOP_PINGPONG));
    }

    @Override
    public void useWith(Ripley ripley) {
        if (ripley == null) return;

        if (!repaired) {
            Collectible item = ripley.getBackpack().peek();
            if (item instanceof Hammer) {
                ripley.getBackpack().remove(item);
                repaired = true;
            }
            return;
        }

        if (repaired && !doorOpened) {
            Scene scene = getScene();
            if (scene != null) {
                for (sk.tuke.kpi.gamelib.Actor actor : scene.getActors()) {
                    if (actor instanceof ComputerDoor) {
                        ((ComputerDoor) actor).unlock();
                        doorOpened = true;
                    }
                }
            }
        }
    }

    @Override
    public Class<Ripley> getUsingActorClass() {
        return Ripley.class;
    }

    public boolean isRepaired() {
        return repaired;
    }

    public boolean isDoorOpened() {
        return doorOpened;
    }
}
