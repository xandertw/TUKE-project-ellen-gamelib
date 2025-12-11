package sk.tuke.kpi.oop.game;

import sk.tuke.kpi.gamelib.actions.Invoke;
import sk.tuke.kpi.gamelib.framework.AbstractActor;
import sk.tuke.kpi.gamelib.framework.Player;
import sk.tuke.kpi.gamelib.framework.actions.Loop;
import sk.tuke.kpi.gamelib.graphics.Animation;

public class Helicopter extends AbstractActor {
    private int newPositionX = 0, newPositionY = 0;
    private int hitCooldown = 0;
    private static final int MIN_DISTANCE = 120;

    public Helicopter() {
        setAnimation(new Animation("sprites/heli.png", 64, 64, 0.2f, Animation.PlayMode.LOOP_PINGPONG));
    }

    public void searchAndDestroy() {
        new Loop<>(new Invoke<>(this::searchActor)).scheduleFor(this);
    }

    private void searchActor() {
        Player refActor = getScene().getLastActorByType(Player.class);
        if (refActor == null) return;

        int playerX = refActor.getPosX();
        int playerY = refActor.getPosY();

        int dx = playerX - getPosX();
        int dy = playerY - getPosY();

        int dist2 = dx * dx + dy * dy;
        int minDist2 = MIN_DISTANCE * MIN_DISTANCE;

        if (dist2 > minDist2) {
            if (dx > 0) {
                newPositionX = getPosX() + 1;
            } else if (dx < 0) {
                newPositionX = getPosX() - 1;
            } else {
                newPositionX = getPosX();
            }

            if (dy > 0) {
                newPositionY = getPosY() + 1;
            } else if (dy < 0) {
                newPositionY = getPosY() - 1;
            } else {
                newPositionY = getPosY();
            }

            setPosition(newPositionX, newPositionY);
        } else {
            newPositionX = getPosX();
            newPositionY = getPosY();
        }

        hitCooldown++;

        if (hitCooldown >= 200 && intersects(refActor)) {
            refActor.setEnergy(refActor.getEnergy() - 1);
            hitCooldown = 0;
        }
    }
}
