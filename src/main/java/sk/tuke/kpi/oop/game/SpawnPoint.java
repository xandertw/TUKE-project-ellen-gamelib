package sk.tuke.kpi.oop.game;

import sk.tuke.kpi.gamelib.Scene;
import sk.tuke.kpi.gamelib.framework.AbstractActor;
import sk.tuke.kpi.gamelib.graphics.Animation;
import sk.tuke.kpi.gamelib.actions.Invoke;
import sk.tuke.kpi.gamelib.actions.ActionSequence;
import sk.tuke.kpi.gamelib.actions.Wait;
import sk.tuke.kpi.gamelib.framework.actions.Loop;
import sk.tuke.kpi.gamelib.Disposable;
import sk.tuke.kpi.oop.game.characters.Alien;
import sk.tuke.kpi.oop.game.characters.Ripley;

public class SpawnPoint extends AbstractActor {

    private int maxAliens;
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
        if (getScene() == null) return;

        Ripley ripley = getScene().getFirstActorByType(Ripley.class);
        if (ripley == null) return;

        int dx = ripley.getPosX() + ripley.getWidth() / 2 - (getPosX() + getWidth() / 2);
        int dy = ripley.getPosY() + ripley.getHeight() / 2 - (getPosY() + getHeight() / 2);
        double distance = Math.sqrt(dx * dx + dy * dy);

        if (distance <= 50 && canSpawn && spawnedCount < maxAliens) {
            spawnAlien();
        }
    }

    private void spawnAlien() {
        if (spawnedCount >= maxAliens) {
            deactivate();
            return;
        }
        if (getScene() == null) return;
        if (!canSpawn) return;

        Alien alien = new Alien();
        spawnedCount++;

        getScene().addActor(alien, getPosX(), getPosY());

        canSpawn = false;

        new ActionSequence<>(
            new Wait<>(3f),
            new Invoke<>(() -> canSpawn = true)
        ).scheduleFor(this);

        if (spawnedCount >= maxAliens) {
            deactivate();
        }
    }

    private void deactivate() {
        if (checkDisposable != null) {
            checkDisposable.dispose();
        }
    }
}
