package sk.tuke.kpi.oop.game.actions;

import sk.tuke.kpi.gamelib.Actor;
import sk.tuke.kpi.gamelib.Scene;
import sk.tuke.kpi.gamelib.framework.actions.AbstractAction;
import sk.tuke.kpi.oop.game.Keeper;
import sk.tuke.kpi.oop.game.items.Backpack;
import sk.tuke.kpi.oop.game.items.Collectible;

public class Take<K extends Keeper<? extends Actor>> extends AbstractAction<K> {

    public Take() {
    }

    @Override
    public void execute(float deltaTime) {
        if (isDone()) {
            return;
        }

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

        Actor found = findCollectibleItem(scene, keeper);

        if (found == null) {
            setDone(true);
            return;
        }

        Backpack backpack = keeper.getBackpack();
        if (backpack == null) {
            setDone(true);
            return;
        }

        tryAddToBackpack(scene, found, backpack);
        setDone(true);
    }

    private Actor findCollectibleItem(Scene scene, K keeper) {
        for (Actor actor : scene.getActors()) {
            if (actor instanceof Collectible && keeper.intersects(actor)) {
                return actor;
            }
        }
        return null;
    }

    private void tryAddToBackpack(Scene scene, Actor item, Backpack backpack) {
        try {
            backpack.add((Collectible) item);
            scene.removeActor(item);
        } catch (IllegalStateException ex) {
            scene.getGame()
                .getOverlay()
                .drawText(ex.getMessage(), 100, 100)
                .showFor(2);
        }
    }
}
