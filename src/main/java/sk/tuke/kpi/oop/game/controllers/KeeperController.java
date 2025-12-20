package sk.tuke.kpi.oop.game.controllers;

import sk.tuke.kpi.gamelib.Actor;
import sk.tuke.kpi.gamelib.Input;
import sk.tuke.kpi.gamelib.KeyboardListener;
import sk.tuke.kpi.oop.game.Keeper;
import sk.tuke.kpi.oop.game.actions.Drop;
import sk.tuke.kpi.oop.game.actions.Shift;
import sk.tuke.kpi.oop.game.actions.Take;
import sk.tuke.kpi.oop.game.actions.Use;
import sk.tuke.kpi.oop.game.characters.Ripley;
import sk.tuke.kpi.oop.game.items.Collectible;
import sk.tuke.kpi.oop.game.items.Usable;

public class KeeperController implements KeyboardListener {

    private final Keeper keeper;

    public KeeperController(Keeper keeper) {
        this.keeper = keeper;
    }

    @Override
    public void keyPressed(Input.Key key) {
        if (!canHandleInput()) return;

        if (key == Input.Key.ENTER) {
            take();
            return;
        }
        if (key == Input.Key.BACKSPACE) {
            drop();
            return;
        }
        if (key == Input.Key.S) {
            shift();
            return;
        }
        if (key == Input.Key.U) {
            useNearby();
            return;
        }
        if (key == Input.Key.B) {
            useFromBackpack();
        }
    }

    private boolean canHandleInput() {
        if (keeper == null) return false;
        if (keeper instanceof Ripley) {
            return ((Ripley) keeper).getHealth().getValue() > 0;
        }
        return true;
    }

    private void take() {
        new Take<>().scheduleFor(keeper);
    }

    private void drop() {
        new Drop<>().scheduleFor(keeper);
    }

    private void shift() {
        new Shift<>().scheduleFor(keeper);
    }

    private void useNearby() {
        Actor keeperActor = asActor(keeper);
        if (keeperActor == null) return;
        if (keeperActor.getScene() == null) return;

        for (Actor a : keeperActor.getScene().getActors()) {
            Usable<Actor> usable = asUsable(a);
            if (usable != null && keeperActor.intersects(a)) {
                new Use<>(usable).scheduleForIntersectingWith(keeperActor);
                return;
            }
        }
    }

    private void useFromBackpack() {
        Actor keeperActor = asActor(keeper);
        if (keeperActor == null) return;

        Collectible item = keeper.getBackpack().peek();
        Usable<Actor> usableItem = asUsable(item);
        if (usableItem == null) return;

        new Use<>(usableItem).scheduleForIntersectingWith(keeperActor);
    }

    private Actor asActor(Object obj) {
        return (obj instanceof Actor) ? (Actor) obj : null;
    }

    @SuppressWarnings("unchecked")
    private Usable<Actor> asUsable(Object obj) {
        return (obj instanceof Usable) ? (Usable<Actor>) obj : null;
    }

    @Override
    public void keyReleased(Input.Key key) {
    }
}
