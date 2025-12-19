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
        if (keeper == null) return;

        if (keeper instanceof Ripley) {
            Ripley ripley = (Ripley) keeper;
            if (ripley.getHealth().getValue() <= 0) return;
        }

        switch (key) {
            case ENTER:
                new Take<>().scheduleFor(keeper);
                break;

            case BACKSPACE:
                new Drop<>().scheduleFor(keeper);
                break;

            case S:
                new Shift<>().scheduleFor(keeper);
                break;

            case U: {
                Actor keeperActor = (Actor) keeper;
                if (keeperActor.getScene() == null) break;

                for (Actor a : keeperActor.getScene().getActors()) {
                    if (a instanceof Usable && keeperActor.intersects(a)) {
                        @SuppressWarnings("unchecked")
                        Usable<Actor> usable = (Usable<Actor>) a;
                        new Use<>(usable).scheduleForIntersectingWith(keeperActor);
                        break;
                    }
                }
                break;
            }

            case B: {
                Collectible item = keeper.getBackpack().peek();
                if (!(item instanceof Usable)) break;

                @SuppressWarnings("unchecked")
                Usable<Actor> usableItem = (Usable<Actor>) item;

                new Use<>(usableItem).scheduleForIntersectingWith((Actor) keeper);
                break;
            }

            default:
                break;
        }
    }

    @Override
    public void keyReleased(Input.Key key) {
    }
}
