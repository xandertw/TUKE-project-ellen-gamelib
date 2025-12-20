package sk.tuke.kpi.oop.game.characters;

import sk.tuke.kpi.gamelib.Scene;
import sk.tuke.kpi.gamelib.framework.AbstractActor;
import sk.tuke.kpi.gamelib.graphics.Animation;
import sk.tuke.kpi.gamelib.messages.Topic;
import sk.tuke.kpi.oop.game.Direction;
import sk.tuke.kpi.oop.game.Keeper;
import sk.tuke.kpi.oop.game.Movable;
import sk.tuke.kpi.oop.game.Armed;
import sk.tuke.kpi.oop.game.items.Backpack;
import sk.tuke.kpi.gamelib.GameApplication;
import sk.tuke.kpi.oop.game.weapons.Firearm;
import sk.tuke.kpi.oop.game.weapons.Gun;

public class Ripley extends AbstractActor implements Movable, Keeper, Alive, Armed {

    public static final Topic<Ripley> RIPLEY_DIED = Topic.create("ripley died", Ripley.class);

    private final Animation animation;
    private final Animation dieAnimation;
    private int speed;
    private Health health;
    private int ammo;
    private final Backpack backpack;
    private Firearm firearm;

    public Ripley() {
        super("Ellen");
        this.speed = 2;
        this.health = new Health(100);
        this.ammo = 0;
        this.firearm = new Gun(0, 500);

        this.animation = new Animation(
            "sprites/player.png",
            32, 32,
            0.1f,
            Animation.PlayMode.LOOP_PINGPONG
        );
        setAnimation(animation);
        animation.pause();

        this.dieAnimation = new Animation(
            "sprites/player_die.png",
            32, 32,
            0.1f,
            Animation.PlayMode.ONCE
        );

        this.backpack = new Backpack("Ripley's backpack", 10);

        this.health.onFatigued(() -> {
            if (getScene() != null) {
                getScene().cancelActions(this);
            }
            setAnimation(dieAnimation);
            if (getScene() != null) {
                getScene().getMessageBus().publish(RIPLEY_DIED, this);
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
        if (value < 0) value = 0;
        if (value > 500) value = 500;
        this.ammo = value;
    }

    @Override
    public Firearm getFirearm() {
        return firearm;
    }

    @Override
    public void setFirearm(Firearm weapon) {
        this.firearm = weapon;
    }

    @Override
    public Backpack getBackpack() {
        return backpack;
    }

    public void showRipleyState(Scene scene) {
        if (scene == null || scene.getGame() == null) return;

        int windowHeight = scene.getGame().getWindowSetup().getHeight();
        int y = windowHeight - GameApplication.STATUS_LINE_OFFSET - 20;

        scene.getGame().getOverlay().drawText(
            "Health: " + health.getValue() + "   Ammo: " + firearm.getAmmo(),
            10,
            y
        );
    }
}
