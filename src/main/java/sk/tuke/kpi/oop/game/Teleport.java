package sk.tuke.kpi.oop.game;

import sk.tuke.kpi.gamelib.Scene;
import sk.tuke.kpi.gamelib.actions.Invoke;
import sk.tuke.kpi.gamelib.framework.AbstractActor;
import sk.tuke.kpi.gamelib.framework.Player;
import sk.tuke.kpi.gamelib.framework.actions.Loop;
import sk.tuke.kpi.gamelib.graphics.Animation;

public class Teleport extends AbstractActor {

    private Teleport destination;
    private boolean playerWasInside;
    private boolean justTeleported;

    public Teleport(Teleport destination) {
        setAnimation(new Animation("sprites/lift.png", 48, 48));
        setDestination(destination);
    }

    public Teleport getDestination() {
        return destination;
    }

    public void setDestination(Teleport destinationTeleport) {
        if (destinationTeleport == this) return;
        this.destination = destinationTeleport;
    }

    @Override
    public void addedToScene(Scene scene) {
        super.addedToScene(scene);
        new Loop<>(new Invoke<>(this::checkAndTeleport)).scheduleFor(this);
    }

    private void checkAndTeleport() {
        Scene scene = getScene();
        if (scene == null) return;

        Player player = scene.getFirstActorByType(Player.class);
        if (player == null || player.getAnimation() == null || getAnimation() == null) return;

        float playerCenterX = player.getPosX() + player.getAnimation().getWidth() / 2f;
        float playerCenterY = player.getPosY() + player.getAnimation().getHeight() / 2f;

        float x = getPosX();
        float y = getPosY();
        float w = getAnimation().getWidth();
        float h = getAnimation().getHeight();

        boolean inside = playerCenterX >= x && playerCenterX <= x + w
            && playerCenterY >= y && playerCenterY <= y + h;

        if (!inside) {
            playerWasInside = false;
            justTeleported = false;
            return;
        }

        if (destination == null || destination == this) {
            playerWasInside = true;
            return;
        }

        if (justTeleported) {
            playerWasInside = true;
            return;
        }

        if (!playerWasInside) {
            destination.teleportPlayer(player);
            destination.justTeleported = true;
            playerWasInside = true;
        }
    }

    public void teleportPlayer(Player player) {
        if (player == null || getAnimation() == null || player.getAnimation() == null) return;

        float centerX = getPosX() + getAnimation().getWidth() / 2f;
        float centerY = getPosY() + getAnimation().getHeight() / 2f;

        int newX = (int) (centerX - player.getAnimation().getWidth() / 2f);
        int newY = (int) (centerY - player.getAnimation().getHeight() / 2f);

        player.setPosition(newX, newY);
    }
}
