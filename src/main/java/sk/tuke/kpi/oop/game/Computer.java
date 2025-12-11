package sk.tuke.kpi.oop.game;

import sk.tuke.kpi.gamelib.framework.AbstractActor;
import sk.tuke.kpi.gamelib.graphics.Animation;

public class Computer extends AbstractActor implements EnergyConsumer {

    private final Animation computerAnimation;
    private boolean powered;

    public Computer() {
        this.computerAnimation = new Animation(
            "sprites/computer.png",
            80, 48,
            0.2f,
            Animation.PlayMode.LOOP_PINGPONG
        );

        setAnimation(this.computerAnimation);

        this.powered = false;
        updateAnimation();
    }

    @Override
    public void setPowered(boolean powered) {
        this.powered = powered;
        updateAnimation();
    }

    private void updateAnimation() {
        if (powered) {
            computerAnimation.play();
        } else {
            computerAnimation.pause();
        }
    }

    public int add(int a, int b) {
        return powered ? a + b : 0;
    }

    public float add(float a, float b) {
        return powered ? a + b : 0f;
    }

    public int sub(int a, int b) {
        return powered ? a - b : 0;
    }

    public float sub(float a, float b) {
        return powered ? a - b : 0f;
    }
}
