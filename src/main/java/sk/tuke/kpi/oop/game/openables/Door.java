package sk.tuke.kpi.oop.game.openables;

import sk.tuke.kpi.gamelib.framework.AbstractActor;
import sk.tuke.kpi.gamelib.graphics.Animation;
import sk.tuke.kpi.gamelib.messages.Topic;
import sk.tuke.kpi.oop.game.characters.Ripley;
import sk.tuke.kpi.oop.game.items.Usable;

public class Door extends AbstractActor implements Openable, Usable<Ripley> {

    public static final Topic<Door> DOOR_OPENED = Topic.create("door opened", Door.class);
    public static final Topic<Door> DOOR_CLOSED = Topic.create("door closed", Door.class);

    private final Animation doorAnimation;
    private boolean open;

    public Door() {
        open = false;
        doorAnimation = new Animation(
            "sprites/vdoor.png",
            16, 32,
            0.1f,
            Animation.PlayMode.ONCE
        );
        setAnimation(doorAnimation);
        doorAnimation.stop();
    }

    @Override
    public void open() {
        if (open) return;
        open = true;
        doorAnimation.setPlayMode(Animation.PlayMode.ONCE);
        doorAnimation.play();

        if (getScene() != null) {
            getScene().getMessageBus().publish(DOOR_OPENED, this);
        }
    }

    @Override
    public void close() {
        if (!open) return;
        open = false;
        doorAnimation.setPlayMode(Animation.PlayMode.ONCE_REVERSED);
        doorAnimation.play();

        if (getScene() != null) {
            getScene().getMessageBus().publish(DOOR_CLOSED, this);
        }
    }

    @Override
    public boolean isOpen() {
        return open;
    }

    @Override
    public void useWith(Ripley actor) {
        if (open) close();
        else open();
    }

    @Override
    public Class<Ripley> getUsingActorClass() {
        return Ripley.class;
    }
}
