package sk.tuke.kpi.oop.game;

import sk.tuke.kpi.gamelib.framework.AbstractActor;
import sk.tuke.kpi.gamelib.graphics.Animation;
import sk.tuke.kpi.gamelib.messages.Topic;
import sk.tuke.kpi.oop.game.items.Repairable;

public class Ventilator extends AbstractActor implements Repairable {

    public static final Topic<Ventilator> VENTILATOR_REPAIRED = Topic.create("ventilator repaired", Ventilator.class);

    private final Animation ventilatorAnimation;
    private boolean broken;

    public Ventilator() {
        this.broken = true;
        ventilatorAnimation = new Animation(
            "sprites/ventilator.png",
            32, 32,
            0.1f,
            Animation.PlayMode.LOOP_PINGPONG
        );
        setAnimation(ventilatorAnimation);
        ventilatorAnimation.stop();
    }

    @Override
    public boolean repair() {
        if (!broken) return false;

        broken = false;
        ventilatorAnimation.play();

        if (getScene() != null) {
            getScene().getMessageBus().publish(VENTILATOR_REPAIRED, this);
        }

        return true;
    }
}
