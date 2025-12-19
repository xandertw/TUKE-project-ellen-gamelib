package sk.tuke.kpi.oop.game.scenarios;

import org.jetbrains.annotations.NotNull;
import sk.tuke.kpi.gamelib.Scene;
import sk.tuke.kpi.gamelib.SceneListener;
import sk.tuke.kpi.oop.game.characters.Ripley;
import sk.tuke.kpi.oop.game.characters.Alien;
import sk.tuke.kpi.oop.game.controllers.KeeperController;
import sk.tuke.kpi.oop.game.controllers.MovableController;
import sk.tuke.kpi.oop.game.controllers.ShooterController;
import sk.tuke.kpi.oop.game.AmmoLocker;
import sk.tuke.kpi.oop.game.behaviours.RandomlyMoving;
import sk.tuke.kpi.oop.game.scenarios.level.SpitterAlien;
import sk.tuke.kpi.oop.game.scenarios.level.FollowPlayer;
import sk.tuke.kpi.oop.game.scenarios.level.Computer;
import sk.tuke.kpi.oop.game.scenarios.level.MissionManager;
import sk.tuke.kpi.oop.game.scenarios.level.ComputerDoor;
import sk.tuke.kpi.oop.game.scenarios.level.AlienEgg;
import sk.tuke.kpi.oop.game.scenarios.level.Mine;
import sk.tuke.kpi.oop.game.openables.Door;

public class Level implements SceneListener {

    private MissionManager missionManager;
    private AmmoLocker locker1, locker2, locker3;
    private boolean[] lockerChecked = new boolean[3];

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

        scene.addActor(new AlienEgg(), 150, 250);
        scene.addActor(new AlienEgg(), 250, 250);

        scene.addActor(new Mine(), 100, 250);
        scene.addActor(new Mine(), 100, 200);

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

        for (sk.tuke.kpi.gamelib.Actor actor : scene.getActors()) {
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

        missionManager.update(scene);
        missionManager.drawObjective(scene);
    }
}
