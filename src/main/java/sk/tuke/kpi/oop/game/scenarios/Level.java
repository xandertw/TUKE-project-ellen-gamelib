package sk.tuke.kpi.oop.game.scenarios;

import org.jetbrains.annotations.NotNull;
import sk.tuke.kpi.gamelib.Scene;
import sk.tuke.kpi.gamelib.SceneListener;
import sk.tuke.kpi.gamelib.actions.ActionSequence;
import sk.tuke.kpi.gamelib.actions.Invoke;
import sk.tuke.kpi.gamelib.actions.Wait;
import sk.tuke.kpi.oop.game.AmmoLocker;
import sk.tuke.kpi.oop.game.behaviours.RandomlyMoving;
import sk.tuke.kpi.oop.game.characters.Alien;
import sk.tuke.kpi.oop.game.characters.Ripley;
import sk.tuke.kpi.oop.game.controllers.KeeperController;
import sk.tuke.kpi.oop.game.controllers.MovableController;
import sk.tuke.kpi.oop.game.controllers.ShooterController;
import sk.tuke.kpi.oop.game.openables.Door;
import sk.tuke.kpi.oop.game.scenarios.level.*;
import sk.tuke.kpi.oop.game.items.Energy;

public class Level implements SceneListener {

    private MissionManager missionManager;
    private AmmoLocker locker1, locker2, locker3;
    private final boolean[] lockerChecked = new boolean[3];

    private boolean spawnStarted = false;
    private int spawnedNormal = 0;
    private int spawnedSpitter = 0;

    @Override
    public void sceneInitialized(@NotNull Scene scene) {
        missionManager = new MissionManager();

        Ripley ripley = scene.getFirstActorByType(Ripley.class);
        if (ripley == null) {
            ripley = new Ripley();
            scene.addActor(ripley, 450, 50);
        }

        locker1 = new AmmoLocker();
        locker2 = new AmmoLocker();
        locker3 = new AmmoLocker();

        scene.addActor(locker1, 336, 16);
        scene.addActor(locker2, 336, 48);
        scene.addActor(locker3, 336, 80);

        scene.addActor(new Alien(new RandomlyMoving()), 400, 190);
        scene.addActor(new Alien(new RandomlyMoving()), 400, 180);
        scene.addActor(new Alien(new RandomlyMoving()), 400, 220);

        scene.addActor(new SpitterAlien(new FollowPlayer()), 400, 230);
        scene.addActor(new Computer(), 350, 180);

        scene.addActor(new AlienEgg(), 150, 240);
        scene.addActor(new AlienEgg(), 270, 240);

        scene.addActor(new Mine(), 100, 250);
        scene.addActor(new Mine(), 100, 200);

        scene.addActor(new AmmoLocker(), 64, 200);
        scene.addActor(new AmmoLocker(), 64, 232);
        scene.addActor(new AmmoLocker(), 64, 264);

        scene.addActor(new Energy(), 200, 200);

        PuzzleButton button1 = new PuzzleButton(1);
        PuzzleButton button2 = new PuzzleButton(2);
        PuzzleButton button3 = new PuzzleButton(3);

        scene.addActor(button1, 170, 50);
        scene.addActor(button2, 220, 50);
        scene.addActor(button3, 270, 50);

        PuzzleLight light1 = new PuzzleLight();
        PuzzleLight light2 = new PuzzleLight();
        PuzzleLight light3 = new PuzzleLight();

        scene.addActor(light1, 170, 20);
        scene.addActor(light2, 220, 20);
        scene.addActor(light3, 270, 20);

        PuzzleDoor puzzleDoor = new PuzzleDoor("puzzle", Door.Orientation.VERTICAL);
        scene.addActor(puzzleDoor, 112, 16);

        int[] correctSequence = {1, 3, 2};

        new PuzzleManager(
            correctSequence,
            new PuzzleButton[]{button1, button2, button3},
            new PuzzleLight[]{light1, light2, light3},
            puzzleDoor
        );

        ComputerDoor exitDoor = new ComputerDoor("exit", Door.Orientation.VERTICAL);
        scene.addActor(exitDoor, 320, 270);

        scene.follow(ripley);
        scene.getInput().registerListener(new MovableController(ripley));
        scene.getInput().registerListener(new KeeperController(ripley));
        scene.getInput().registerListener(new ShooterController(ripley));
        scene.getGame().pushActorContainer(ripley.getBackpack());
    }

    @Override
    public void sceneUpdating(@NotNull Scene scene) {
        Ripley ripley = scene.getFirstActorByType(Ripley.class);
        if (ripley != null) {
            ripley.showRipleyState(scene);
        }

        for (var actor : scene.getActors()) {
            if (actor instanceof SpitterAlien) {
                ((SpitterAlien) actor).checkAndDropHammer();
            }
        }

        if (!lockerChecked[0] && locker1.isUsed()) {
            missionManager.lockerLooted();
            lockerChecked[0] = true;
        }
        if (!lockerChecked[1] && locker2.isUsed()) {
            missionManager.lockerLooted();
            lockerChecked[1] = true;
        }
        if (!lockerChecked[2] && locker3.isUsed()) {
            missionManager.lockerLooted();
            lockerChecked[2] = true;
        }

        if (!spawnStarted) {
            long eggsLeft = scene.getActors().stream().filter(a -> a instanceof AlienEgg).count();
            if (eggsLeft == 0) {
                spawnStarted = true;
                startSpawning(scene);
            }
        }

        missionManager.update(scene);
        missionManager.drawObjective(scene);
    }

    private void startSpawning(Scene scene) {
        Ripley scheduler = scene.getFirstActorByType(Ripley.class);
        if (scheduler == null) return;
        spawnNext(scene, scheduler);
    }

    private void spawnNext(Scene scene, Ripley scheduler) {
        if (spawnedNormal >= 2 && spawnedSpitter >= 2) return;

        new ActionSequence<>(
            new Wait<>(1f),
            new Invoke<>(() -> {
                if (spawnedNormal < 2) {
                    scene.addActor(new Alien(new RandomlyMoving()), 215, 150);
                    spawnedNormal++;
                } else if (spawnedSpitter < 2) {
                    scene.addActor(new SpitterAlien(new FollowPlayer()), 215, 150);
                    spawnedSpitter++;
                }
                spawnNext(scene, scheduler);
            })
        ).scheduleFor(scheduler);
    }
}
