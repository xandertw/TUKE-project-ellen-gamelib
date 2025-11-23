package sk.tuke.kpi.oop.game;

import sk.tuke.kpi.gamelib.framework.AbstractActor;
import sk.tuke.kpi.gamelib.graphics.Animation;

public class Light extends AbstractActor {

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

    public void toggle() {
        this.isOn = !this.isOn;
        updateAnimation();
    }

    public void setElectricityFlow(boolean electricity) {
        this.isPowered = electricity;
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
