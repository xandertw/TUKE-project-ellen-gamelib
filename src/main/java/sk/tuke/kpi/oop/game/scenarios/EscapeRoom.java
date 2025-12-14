package sk.tuke.kpi.oop.game.scenarios;

import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;
import sk.tuke.kpi.gamelib.Actor;
import sk.tuke.kpi.gamelib.ActorFactory;
import sk.tuke.kpi.gamelib.Scene;
import sk.tuke.kpi.gamelib.SceneListener;
import sk.tuke.kpi.oop.game.characters.Ripley;
import sk.tuke.kpi.oop.game.characters.Alien;
import sk.tuke.kpi.oop.game.characters.MotherAlien;
import sk.tuke.kpi.oop.game.controllers.MovableController;
import sk.tuke.kpi.oop.game.controllers.KeeperController;
import sk.tuke.kpi.oop.game.controllers.ShooterController;
import sk.tuke.kpi.oop.game.items.Ammo;
import sk.tuke.kpi.oop.game.items.Energy;
import sk.tuke.kpi.oop.game.items.Usable;
import sk.tuke.kpi.oop.game.actions.Use;
import sk.tuke.kpi.oop.game.Reactor;
import sk.tuke.kpi.oop.game.Cooler;
import sk.tuke.kpi.oop.game.Ventilator;
import sk.tuke.kpi.oop.game.openables.Door;
import sk.tuke.kpi.oop.game.behaviours.RandomlyMoving;
import sk.tuke.kpi.oop.game.behaviours.Observing;
import sk.tuke.kpi.oop.game.SpawnPoint;

public class EscapeRoom implements SceneListener {

    private boolean ripleyDied = false;
    private boolean gameWon = false;

    public static class Factory implements ActorFactory {

        @Override
        public @Nullable Actor create(@Nullable String type, @Nullable String name) {
            if (name == null) return null;

            switch (name) {
                case "ellen":
                    return new Ripley();
                case "alien":
                    if ("running".equals(type)) {
                        return new Alien(new RandomlyMoving());
                    } else if ("waiting1".equals(type)) {
                        return new Alien(
                            new Observing<>(
                                Door.DOOR_OPENED,
                                door -> door.getName().equals("front door"),
                                new RandomlyMoving()
                            )
                        );
                    } else if ("waiting2".equals(type)) {
                        return new Alien(
                            new Observing<>(
                                Door.DOOR_OPENED,
                                door -> door.getName().equals("back door"),
                                new RandomlyMoving()
                            )
                        );
                    } else {
                        return new Alien(null);
                    }
                case "alien mother":
                    return new MotherAlien(
                        new Observing<>(
                            Door.DOOR_OPENED,
                            door -> door.getName().equals("back door"),
                            new RandomlyMoving()
                        )
                    );
                case "ammo":
                    return new Ammo();
                case "energy":
                    return new Energy();
                case "reactor":
                    return new Reactor();
                case "cooler":
                    return new Cooler(null);
                case "ventilator":
                    return new Ventilator();
                case "front door":
                case "back door":
                case "exit door":
                    if ("vertical".equals(type)) {
                        return new Door(name, Door.Orientation.VERTICAL);
                    }
                    if ("horizontal".equals(type)) {
                        return new Door(name, Door.Orientation.HORIZONTAL);
                    }
                    return new Door(name, Door.Orientation.VERTICAL);
                default:
                    return null;
            }
        }
    }

    @Override
    public void sceneCreated(@NotNull Scene scene) {
    }

    @Override
    public void sceneInitialized(@NotNull Scene scene) {
        Ripley ripley = scene.getFirstActorByType(Ripley.class);
        if (ripley == null) return;

        SpawnPoint spawn = new SpawnPoint(3);
        scene.addActor(spawn, 256, 256);

        scene.follow(ripley);
        scene.getInput().registerListener(new MovableController(ripley));
        scene.getInput().registerListener(new KeeperController(ripley));
        scene.getInput().registerListener(new ShooterController(ripley));
        scene.getGame().pushActorContainer(ripley.getBackpack());

        scene.getMessageBus().subscribe(Ripley.RIPLEY_DIED, r -> ripleyDied = true);

        scene.getMessageBus().subscribe(Door.DOOR_OPENED, door -> {
            if (door.getName().equals("exit door")) {
                gameWon = true;
            }
        });
    }

    @Override
    public void sceneUpdating(@NotNull Scene scene) {
        if (gameWon) {
            int w = scene.getGame().getWindowSetup().getWidth();
            int h = scene.getGame().getWindowSetup().getHeight();
            scene.getGame().getOverlay().drawText("WELL DONE!", w / 2 - 60, h / 2);
            return;
        }

        if (ripleyDied) {
            int w = scene.getGame().getWindowSetup().getWidth();
            int h = scene.getGame().getWindowSetup().getHeight();
            scene.getGame().getOverlay().drawText("GAME OVER", w / 2 - 50, h / 2);
            return;
        }

        Ripley ripley = scene.getFirstActorByType(Ripley.class);
        if (ripley == null) return;

        ripley.showRipleyState(scene);

        if (ripley.getHealth().getValue() >= 100) return;

        for (Actor actor : scene.getActors()) {
            if (actor instanceof Energy || actor instanceof Ammo) {
                if (ripley.intersects(actor)) {
                    @SuppressWarnings("unchecked")
                    Usable<Ripley> u = (Usable<Ripley>) actor;
                    new Use<>(u).scheduleFor(ripley);
                    break;
                }
            }
        }
    }
}
