package sk.tuke.kpi.oop.game.characters;

import sk.tuke.kpi.gamelib.GameApplication;
import sk.tuke.kpi.gamelib.Scene;
import sk.tuke.kpi.gamelib.framework.AbstractActor;
import sk.tuke.kpi.gamelib.graphics.Animation;
import sk.tuke.kpi.gamelib.messages.Topic;
import sk.tuke.kpi.oop.game.characters.Armed;
import sk.tuke.kpi.oop.game.Direction;
import sk.tuke.kpi.oop.game.Keeper;
import sk.tuke.kpi.oop.game.Movable;
import sk.tuke.kpi.oop.game.items.Backpack;
import sk.tuke.kpi.oop.game.weapons.Firearm;
import sk.tuke.kpi.oop.game.weapons.Gun;

public class Ripley extends AbstractActor implements Movable, Keeper, Alive, Armed {

    public static final Topic<Ripley> RIPLEY_DIED =
        Topic.create("ripley died", Ripley.class);

    private final Animation dieAnimation;
    private final Health health;
    private final Backpack backpack;

    private int speed;
    private int ammo;
    private Firearm firearm;

    public Ripley() {
        super("Ellen");

        speed = 2;
        health = new Health(100);
        ammo = 0;
        firearm = new Gun(0, 500);

        Animation animation = new Animation(
            "sprites/player.png",
            32, 32,
            0.1f,
            Animation.PlayMode.LOOP_PINGPONG
        );
        setAnimation(animation);
        animation.pause();

        dieAnimation = new Animation(
            "sprites/player_die.png",
            32, 32,
            0.1f,
            Animation.PlayMode.ONCE
        );

        backpack = new Backpack("Ripley's backpack", 10);

        health.onFatigued(() -> {
            Scene scene = getScene();
            if (scene != null) {
                scene.cancelActions(this);
                setAnimation(dieAnimation);
                scene.getMessageBus().publish(RIPLEY_DIED, this);
            } else {
                setAnimation(dieAnimation);
            }
        });
    }

    @Override
    public int getSpeed() {
        return speed;
    }

    @Override
    public void startedMoving(Direction direction) {
        getAnimation().setRotation(direction.getAngle());
        getAnimation().play();
    }

    @Override
    public void stoppedMoving() {
        getAnimation().pause();
    }

    @Override
    public Health getHealth() {
        return health;
    }

    public int getAmmo() {
        return ammo;
    }

    public void setAmmo(int value) {
        int newValue = value;
        if (newValue < 0) newValue = 0;
        if (newValue > 500) newValue = 500;
        ammo = newValue;
    }

    @Override
    public Firearm getFirearm() {
        return firearm;
    }

    @Override
    public void setFirearm(Firearm weapon) {
        firearm = weapon;
    }

    @Override
    public Backpack getBackpack() {
        return backpack;
    }

    public void showRipleyState(Scene scene) {
        if (scene == null || scene.getGame() == null) return;

        int y = scene.getGame().getWindowSetup().getHeight()
            - GameApplication.STATUS_LINE_OFFSET - 20;

        scene.getGame().getOverlay().drawText(
            "Health: " + health.getValue() + "   Ammo: " + firearm.getAmmo(),
            10,
            y
        );
    }
}
