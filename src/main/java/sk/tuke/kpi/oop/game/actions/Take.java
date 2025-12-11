package sk.tuke.kpi.oop.game.actions;

import sk.tuke.kpi.gamelib.Actor;
import sk.tuke.kpi.gamelib.Scene;
import sk.tuke.kpi.gamelib.framework.actions.AbstractAction;
import sk.tuke.kpi.oop.game.Keeper;
import sk.tuke.kpi.oop.game.items.Backpack;
import sk.tuke.kpi.oop.game.items.Collectible;

public class Take<K extends Keeper<?>> extends AbstractAction<K> {

    @Override
    public void execute(float deltaTime) {
        if (isDone()) return;

        K keeper = getActor();
        if (keeper == null) {
            setDone(true);
            return;
        }

        Scene scene = keeper.getScene();
        if (scene == null) {
            setDone(true);
            return;
        }

        Actor found = null;
        for (Actor actor : scene.getActors()) {
            if (actor instanceof Collectible && keeper.intersects(actor)) {
                found = actor;
                break;
            }
        }

        if (found == null) {
            setDone(true);
            return;
        }

        Backpack backpack = keeper.getBackpack();
        if (backpack == null) {
            setDone(true);
            return;
        }

        try {
            backpack.add((Collectible) found);
            scene.removeActor(found);
        } catch (IllegalStateException ex) {
            scene.getGame()
                .getOverlay()
                .drawText(ex.getMessage(), 100, 100)
                .showFor(2);
        }

        setDone(true);
    }
}
