package sk.tuke.kpi.oop.game.controllers;

import sk.tuke.kpi.gamelib.Actor;
import sk.tuke.kpi.gamelib.Input;
import sk.tuke.kpi.gamelib.KeyboardListener;
import sk.tuke.kpi.gamelib.Scene;
import sk.tuke.kpi.oop.game.Keeper;
import sk.tuke.kpi.oop.game.actions.Drop;
import sk.tuke.kpi.oop.game.actions.Shift;
import sk.tuke.kpi.oop.game.actions.Take;
import sk.tuke.kpi.oop.game.actions.Use;
import sk.tuke.kpi.oop.game.items.Usable;
import sk.tuke.kpi.oop.game.items.Collectible;
import sk.tuke.kpi.oop.game.items.Repairable;
import sk.tuke.kpi.oop.game.characters.Ripley;
import sk.tuke.kpi.oop.game.openables.LockedDoor;
import sk.tuke.kpi.oop.game.openables.Door;

public class KeeperController implements KeyboardListener {

    private final Keeper<?> keeper;

    public KeeperController(Keeper<?> keeper) {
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

            case U:
                if (!(keeper instanceof Ripley)) break;

                Ripley ripley = (Ripley) keeper;
                Scene scene = ripley.getScene();
                if (scene == null) break;

                Usable<Ripley> closestUsable = null;
                double closestDistance = Double.MAX_VALUE;

                for (Actor actor : scene.getActors()) {
                    if (!(actor instanceof Usable<?>)) continue;

                    int dx = actor.getPosX() - ripley.getPosX();
                    int dy = actor.getPosY() - ripley.getPosY();
                    double distance = Math.sqrt(dx * dx + dy * dy);

                    if (distance < 50 && distance < closestDistance) {
                        @SuppressWarnings("unchecked")
                        Usable<Ripley> usable = (Usable<Ripley>) actor;
                        closestUsable = usable;
                        closestDistance = distance;
                    }
                }

                if (closestUsable != null) {
                    new Use<>(closestUsable).scheduleFor(ripley);
                }
                break;

            case B:
                Collectible item = keeper.getBackpack().peek();
                if (item == null) break;
                if (!(item instanceof Usable<?>)) break;

                Actor keeperActor = (Actor) keeper;
                Scene keeperScene = keeperActor.getScene();
                if (keeperScene == null) break;

                Usable<?> usableItem = (Usable<?>) item;
                Class<?> targetClass = usableItem.getUsingActorClass();

                Actor closestTarget = null;
                double closestTargetDistance = Double.MAX_VALUE;

                for (Actor actor : keeperScene.getActors()) {
                    if (!targetClass.isInstance(actor)) continue;

                    int dx = actor.getPosX() - keeperActor.getPosX();
                    int dy = actor.getPosY() - keeperActor.getPosY();
                    double distance = Math.sqrt(dx * dx + dy * dy);

                    if (distance < 50 && distance < closestTargetDistance) {
                        closestTarget = actor;
                        closestTargetDistance = distance;
                    }
                }

                if (closestTarget != null) {
                    if (targetClass == Repairable.class && closestTarget instanceof Repairable) {
                        @SuppressWarnings("unchecked")
                        Usable<Repairable> hammer = (Usable<Repairable>) usableItem;
                        hammer.useWith((Repairable) closestTarget);
                    } else if (targetClass == LockedDoor.class && closestTarget instanceof LockedDoor) {
                        @SuppressWarnings("unchecked")
                        Usable<LockedDoor> card = (Usable<LockedDoor>) usableItem;
                        card.useWith((LockedDoor) closestTarget);
                    }
                }
                break;

            default:
                break;
        }
    }

    @Override
    public void keyReleased(Input.Key key) {
    }
}
