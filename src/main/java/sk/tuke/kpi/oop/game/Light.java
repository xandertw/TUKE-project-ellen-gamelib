package sk.tuke.kpi.oop.game;

import sk.tuke.kpi.gamelib.framework.AbstractActor;
import sk.tuke.kpi.gamelib.graphics.Animation;

public class Light extends AbstractActor implements Switchable, EnergyConsumer {

    private boolean isOn;
    private boolean isPowered;

    private final Animation lightOnAnimation;
    private final Animation lightOffAnimation;

    public Light() {
        this.isOn = false;
        this.isPowered = false;

        this.lightOnAnimation = new Animation("sprites/light_on.png", 16, 16);
        this.lightOffAnimation = new Animation("sprites/light_off.png", 16, 16);

        setAnimation(lightOffAnimation);
    }

    @Override
    public void turnOn() {
        this.isOn = true;
        updateAnimation();
    }

    @Override
    public void turnOff() {
        this.isOn = false;
        updateAnimation();
    }

    @Override
    public boolean isOn() {
        return isOn;
    }

    @Override
    public void setPowered(boolean powered) {
        this.isPowered = powered;
        updateAnimation();
    }

    // Needed by DefectiveLight
    public void toggle() {
        this.isOn = !this.isOn;
        updateAnimation();
    }

    private void updateAnimation() {
        if (isOn && isPowered) {
            setAnimation(lightOnAnimation);
        } else {
            setAnimation(lightOffAnimation);
        }
    }
}
