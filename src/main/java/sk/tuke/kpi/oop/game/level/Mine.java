package sk.tuke.kpi.oop.game.scenarios.level;

import sk.tuke.kpi.gamelib.framework.AbstractActor;
import sk.tuke.kpi.gamelib.graphics.Animation;
import sk.tuke.kpi.gamelib.Scene;
import sk.tuke.kpi.gamelib.actions.Invoke;
import sk.tuke.kpi.gamelib.actions.Wait;
import sk.tuke.kpi.gamelib.actions.ActionSequence;
import sk.tuke.kpi.oop.game.characters.Ripley;
import sk.tuke.kpi.oop.game.items.Collectible;
import sk.tuke.kpi.oop.game.items.Usable;

public class Mine extends AbstractActor implements Collectible, Usable<Ripley> {

    public Mine() {
        setAnimation(new Animation("sprites/bomb.png"));
    }

    @Override
    public void useWith(Ripley ripley) {
        if (ripley == null) return;

        Scene scene = ripley.getScene();
        if (scene == null) return;

        AlienEgg nearbyEgg = null;
        double closestDistance = Double.MAX_VALUE;

        for (sk.tuke.kpi.gamelib.Actor actor : scene.getActors()) {
            if (actor instanceof AlienEgg && !((AlienEgg) actor).isDestroyed()) {
                int dx = actor.getPosX() - ripley.getPosX();
                int dy = actor.getPosY() - ripley.getPosY();
                double distance = Math.sqrt(dx * dx + dy * dy);

                if (distance < 100 && distance < closestDistance) {
                    nearbyEgg = (AlienEgg) actor;
                    closestDistance = distance;
                }
            }
        }

        if (nearbyEgg != null) {
            ripley.getBackpack().remove(this);

            if (getScene() != null) {
                scene.removeActor(this);
            }

            BombActivated bomb = new BombActivated();
            scene.addActor(bomb, ripley.getPosX(), ripley.getPosY());

            AlienEgg eggToDestroy = nearbyEgg;

            new ActionSequence<>(
                new Wait<>(1.5f),
                new Invoke<>(() -> {
                    scene.removeActor(bomb);

                    Explosion explosion = new Explosion();
                    scene.addActor(explosion, bomb.getPosX(), bomb.getPosY());

                    eggToDestroy.destroy();
                    scene.removeActor(eggToDestroy);

                    new ActionSequence<>(
                        new Wait<>(0.8f),
                        new Invoke<>(() -> scene.removeActor(explosion))
                    ).scheduleFor(explosion);
                })
            ).scheduleFor(bomb);
        }
    }

    @Override
    public Class<Ripley> getUsingActorClass() {
        return Ripley.class;
    }

    private static class BombActivated extends AbstractActor {
        public BombActivated() {
            setAnimation(new Animation("sprites/bomb_activated.png", 16, 16, 0.1f, Animation.PlayMode.LOOP_PINGPONG));
        }
    }

    private static class Explosion extends AbstractActor {
        public Explosion() {
            setAnimation(new Animation("sprites/small_explosion.png", 16, 16, 0.1f, Animation.PlayMode.ONCE));
        }
    }
}
