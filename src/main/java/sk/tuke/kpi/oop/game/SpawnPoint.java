package sk.tuke.kpi.oop.game;

import sk.tuke.kpi.gamelib.Disposable;
import sk.tuke.kpi.gamelib.Scene;
import sk.tuke.kpi.gamelib.actions.ActionSequence;
import sk.tuke.kpi.gamelib.actions.Invoke;
import sk.tuke.kpi.gamelib.actions.Wait;
import sk.tuke.kpi.gamelib.framework.AbstractActor;
import sk.tuke.kpi.gamelib.framework.actions.Loop;
import sk.tuke.kpi.gamelib.graphics.Animation;
import sk.tuke.kpi.oop.game.behaviours.RandomlyMoving;
import sk.tuke.kpi.oop.game.characters.Alien;
import sk.tuke.kpi.oop.game.characters.Ripley;

public class SpawnPoint extends AbstractActor {

    private final int maxAliens;
    private int spawnedCount;
    private boolean canSpawn;
    private Disposable checkDisposable;

    public SpawnPoint(int maxAliens) {
        this.maxAliens = maxAliens;
        this.spawnedCount = 0;
        this.canSpawn = true;

        Animation animation = new Animation("sprites/spawn.png", 16, 16);
        setAnimation(animation);
    }

    public int getSpawnedCount() {
        return spawnedCount;
    }

    @Override
    public void addedToScene(Scene scene) {
        super.addedToScene(scene);

        Loop<SpawnPoint> checkLoop = new Loop<>(
            new ActionSequence<>(
                new Invoke<>(this::checkRipleyDistance),
                new Wait<>(0.1f)
            )
        );

        checkDisposable = checkLoop.scheduleFor(this);
    }

    private void checkRipleyDistance() {
        Scene scene = getScene();
        if (scene == null) return;

        if (!canSpawn) return;
        if (spawnedCount >= maxAliens) {
            deactivate();
            return;
        }

        Ripley ripley = scene.getFirstActorByType(Ripley.class);
        if (ripley == null) return;

        int dx = (ripley.getPosX() + ripley.getWidth() / 2) - (getPosX() + getWidth() / 2);
        int dy = (ripley.getPosY() + ripley.getHeight() / 2) - (getPosY() + getWidth() / 2);
        double distance = Math.sqrt(dx * dx + dy * dy);

        if (distance <= 50) {
            spawnAlien();
        }
    }

    private void spawnAlien() {
        Scene scene = getScene();
        if (scene == null) return;

        if (!canSpawn) return;
        if (spawnedCount >= maxAliens) {
            deactivate();
            return;
        }

        Alien alien = new Alien(new RandomlyMoving());
        scene.addActor(alien, getPosX(), getPosY());
        spawnedCount++;

        if (spawnedCount >= maxAliens) {
            deactivate();
            return;
        }

        canSpawn = false;

        new ActionSequence<>(
            new Wait<>(3f),
            new Invoke<>(() -> canSpawn = true)
        ).scheduleFor(this);
    }

    private void deactivate() {
        if (checkDisposable != null) {
            checkDisposable.dispose();
            checkDisposable = null;
        }
    }
}
