package sk.tuke.kpi.oop.game.scenarios;

import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;
import sk.tuke.kpi.gamelib.Actor;
import sk.tuke.kpi.gamelib.ActorFactory;
import sk.tuke.kpi.gamelib.Scene;
import sk.tuke.kpi.gamelib.SceneListener;
import sk.tuke.kpi.gamelib.World;
import sk.tuke.kpi.gamelib.actions.ActionSequence;
import sk.tuke.kpi.gamelib.actions.Invoke;
import sk.tuke.kpi.oop.game.characters.Ripley;
import sk.tuke.kpi.oop.game.characters.Alien;
import sk.tuke.kpi.oop.game.characters.MotherAlien;
import sk.tuke.kpi.oop.game.characters.Direction;
import sk.tuke.kpi.oop.game.actions.Move;
import sk.tuke.kpi.oop.game.controllers.MovableController;
import sk.tuke.kpi.oop.game.controllers.KeeperController;
import sk.tuke.kpi.oop.game.items.Ammo;
import sk.tuke.kpi.oop.game.items.Energy;

import java.util.Random;

public class EscapeRoom implements SceneListener {

    private final Random random = new Random();

    public static class Factory implements ActorFactory {

        @Override
        public @Nullable Actor create(@Nullable String type, @Nullable String name) {
            if (name == null) return null;

            switch (name) {
                case "ellen":
                    return new Ripley();
                case "alien":
                    return new Alien();
                case "alien mother":
                    return new MotherAlien();
                case "ammo":
                    return new Ammo();
                case "energy":
                    return new Energy();
                default:
                    return null;
            }
        }
    }

    @Override
    public void sceneCreated(@NotNull Scene scene) {
        scene.getMessageBus().subscribe(World.ACTOR_ADDED_TOPIC, (actor) -> {
            if (actor instanceof Alien) {
                moveAlienRandomly((Alien) actor);
            }
        });
    }

    private void moveAlienRandomly(Alien alien) {
        Direction[] directions = Direction.values();
        Direction randomDirection = directions[random.nextInt(directions.length)];
        float randomDuration = random.nextFloat() * 2 + 1;

        new ActionSequence<>(
            new Move(randomDirection, randomDuration),
            new Invoke<>(() -> moveAlienRandomly(alien))
        ).scheduleFor(alien);
    }

    @Override
    public void sceneInitialized(@NotNull Scene scene) {
        Ripley ripley = scene.getFirstActorByType(Ripley.class);
        if (ripley != null) {
            System.out.println("Ripley found at: " + ripley.getPosX() + ", " + ripley.getPosY());
            scene.follow(ripley);
            scene.getInput().registerListener(new MovableController(ripley));
            scene.getInput().registerListener(new KeeperController(ripley));
            scene.getGame().pushActorContainer(ripley.getBackpack());
        } else {
            System.out.println("Ripley NOT found!");
        }
    }
}
