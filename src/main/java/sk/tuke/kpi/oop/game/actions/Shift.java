package sk.tuke.kpi.oop.game.actions;

import sk.tuke.kpi.gamelib.Actor;
import sk.tuke.kpi.gamelib.framework.actions.AbstractAction;
import sk.tuke.kpi.oop.game.Keeper;
import sk.tuke.kpi.oop.game.items.Backpack;

public class Shift<K extends Keeper<? extends Actor>> extends AbstractAction<K> {

    public Shift() {
    }

    @Override
    public void execute(float deltaTime) {
        if (isDone()) {
            return;
        }

        K keeper = getActor();
        if (keeper != null) {
            Backpack backpack = keeper.getBackpack();
            if (backpack != null) {
                backpack.shift();
            }
        }

        setDone(true);
    }
}
