package sk.tuke.kpi.oop.game.scenarios;

import org.jetbrains.annotations.NotNull;
import sk.tuke.kpi.gamelib.Actor;
import sk.tuke.kpi.gamelib.ActorFactory;
import sk.tuke.kpi.gamelib.Scene;
import sk.tuke.kpi.gamelib.SceneListener;
import sk.tuke.kpi.gamelib.Disposable;
import sk.tuke.kpi.gamelib.actions.ActionSequence;
import sk.tuke.kpi.gamelib.actions.Invoke;
import sk.tuke.kpi.gamelib.actions.Wait;
import sk.tuke.kpi.oop.game.characters.Ripley;
import sk.tuke.kpi.oop.game.controllers.KeeperController;
import sk.tuke.kpi.oop.game.controllers.MovableController;
import sk.tuke.kpi.oop.game.items.Energy;
import sk.tuke.kpi.oop.game.items.Usable;
import sk.tuke.kpi.oop.game.items.AccessCard;
import sk.tuke.kpi.oop.game.actions.Use;
import sk.tuke.kpi.oop.game.openables.Door;
import sk.tuke.kpi.oop.game.openables.LockedDoor;
import sk.tuke.kpi.oop.game.Ventilator;
import sk.tuke.kpi.oop.game.Locker;

public class MissionImpossible implements SceneListener {

    private Disposable contamination;
    private boolean ripleyDied = false;

    @Override
    public void sceneInitialized(@NotNull Scene scene) {
        Ripley ripley = scene.getFirstActorByType(Ripley.class);
        if (ripley == null) return;

        scene.follow(ripley);
        scene.getInput().registerListener(new MovableController(ripley));
        scene.getInput().registerListener(new KeeperController(ripley));
        scene.getGame().pushActorContainer(ripley.getBackpack());

        scene.getMessageBus().subscribe(Door.DOOR_OPENED, (door) -> {
            if (contamination == null) {
                contaminationLoop(ripley);
            }
        });

        scene.getMessageBus().subscribe(Ripley.RIPLEY_DIED, (deadRipley) -> {
            ripleyDied = true;
        });

        scene.getMessageBus().subscribe(Ventilator.VENTILATOR_REPAIRED, (ventilator) -> {
            if (contamination != null) {
                contamination.dispose();
                contamination = null;
            }
        });
    }

    private void contaminationLoop(Ripley ripley) {
        contamination = new ActionSequence<>(
            new Wait<>(1),
            new Invoke<>(() -> {
                ripley.getHealth().drain(1);
                if (ripley.getHealth().getValue() > 0) {
                    contaminationLoop(ripley);
                }
            })
        ).scheduleFor(ripley);
    }

    @Override
    public void sceneUpdating(@NotNull Scene scene) {
        Ripley ripley = scene.getFirstActorByType(Ripley.class);
        if (ripley == null) return;

        ripley.showRipleyState(scene);

        if (ripleyDied) {
            int windowWidth = scene.getGame().getWindowSetup().getWidth();
            int windowHeight = scene.getGame().getWindowSetup().getHeight();
            scene.getGame().getOverlay().drawText("GAME OVER", windowWidth / 2 - 50, windowHeight / 2);
        }

        if (ripley.getHealth().getValue() >= 100) return;

        for (Actor actor : scene.getActors()) {
            if (!(actor instanceof Energy)) continue;
            if (!ripley.intersects(actor)) continue;

            @SuppressWarnings("unchecked")
            Usable<Ripley> usable = (Usable<Ripley>) actor;
            new Use<>(usable).scheduleFor(ripley);
            break;
        }
    }

    public static class Factory implements ActorFactory {

        @Override
        public Actor create(String type, String name) {
            if (name == null) return null;

            switch (name) {
                case "ellen":
                    return new Ripley();
                case "door":
                    return new LockedDoor();
                case "access card":
                    return new AccessCard();
                case "energy":
                    return new Energy();
                case "ventilator":
                    return new Ventilator();
                case "locker":
                    return new Locker();
                default:
                    return null;
            }
        }
    }
}
