package sk.tuke.kpi.oop.game.openables;

import sk.tuke.kpi.gamelib.Actor;
import sk.tuke.kpi.gamelib.Scene;
import sk.tuke.kpi.gamelib.framework.AbstractActor;
import sk.tuke.kpi.gamelib.graphics.Animation;
import sk.tuke.kpi.gamelib.map.MapTile;
import sk.tuke.kpi.gamelib.messages.Topic;
import sk.tuke.kpi.oop.game.items.Usable;

public class Door extends AbstractActor implements Openable, Usable<Actor> {

    public enum Orientation {
        HORIZONTAL,
        VERTICAL
    }

    public static final Topic<Door> DOOR_OPENED = Topic.create("door opened", Door.class);
    public static final Topic<Door> DOOR_CLOSED = Topic.create("door closed", Door.class);

    private boolean isOpen;
    private Orientation orientation;

    public Door() {
        this("Door", Orientation.VERTICAL);
    }

    public Door(String name, Orientation orientation) {
        super(name);
        this.orientation = orientation;
        this.isOpen = false; // ЗАКРЫТА!

        Animation animation;
        if (orientation == Orientation.VERTICAL) {
            animation = new Animation("sprites/vdoor.png", 16, 32, 0.1f, Animation.PlayMode.ONCE);
        } else {
            animation = new Animation("sprites/hdoor.png", 32, 16, 0.1f, Animation.PlayMode.ONCE);
        }

        setAnimation(animation);
        animation.stop();
    }

    @Override
    public void open() {
        if (isOpen) return;
        isOpen = true;

        Animation anim = getAnimation();
        if (anim != null) {
            anim.setPlayMode(Animation.PlayMode.ONCE);
            anim.play();
        }

        if (getScene() != null) {
            updatePhysics();
            getScene().getMessageBus().publish(DOOR_OPENED, this);
        }
    }

    @Override
    public void close() {
        if (!isOpen) return;
        isOpen = false;

        Animation anim = getAnimation();
        if (anim != null) {
            anim.setPlayMode(Animation.PlayMode.ONCE_REVERSED);
            anim.play();
        }

        if (getScene() != null) {
            updatePhysics();
            getScene().getMessageBus().publish(DOOR_CLOSED, this);
        }
    }

    @Override
    public boolean isOpen() {
        return isOpen;
    }

    @Override
    public void addedToScene(Scene scene) {
        super.addedToScene(scene);
        updatePhysics();
    }

    private void updatePhysics() {
        Scene scene = getScene();
        if (scene == null || orientation == null) return;

        int x = getPosX() / 16;
        int y = getPosY() / 16;

        if (orientation == Orientation.VERTICAL) {
            scene.getMap().getTile(x, y).setType(isOpen ? MapTile.Type.CLEAR : MapTile.Type.WALL);
            scene.getMap().getTile(x, y + 1).setType(isOpen ? MapTile.Type.CLEAR : MapTile.Type.WALL);
        } else {
            scene.getMap().getTile(x, y).setType(isOpen ? MapTile.Type.CLEAR : MapTile.Type.WALL);
            scene.getMap().getTile(x + 1, y).setType(isOpen ? MapTile.Type.CLEAR : MapTile.Type.WALL);
        }
    }

    @Override
    public void useWith(Actor actor) {
        if (!isOpen) {
            open();
        } else {
            close();
        }
    }

    @Override
    public Class<Actor> getUsingActorClass() {
        return Actor.class;
    }
}
