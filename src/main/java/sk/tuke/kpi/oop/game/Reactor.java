package sk.tuke.kpi.oop.game;

import sk.tuke.kpi.gamelib.Scene;
import sk.tuke.kpi.gamelib.framework.AbstractActor;
import sk.tuke.kpi.gamelib.graphics.Animation;
import sk.tuke.kpi.oop.game.actions.PerpetualReactorHeating;
import sk.tuke.kpi.oop.game.tools.FireExtinguisher;
import sk.tuke.kpi.oop.game.tools.Hammer;

public class Reactor extends AbstractActor {
    private int temperature;
    private int damage;
    private boolean isOn;
    private Light light;

    private final Animation offAnimation;
    private final Animation normalAnimation;
    private final Animation hotAnimation;
    private final Animation brokenAnimation;
    private final Animation extinguishedAnimation;

    public Reactor() {
        this.temperature = 0;
        this.damage = 0;
        this.isOn = false;

        this.offAnimation = new Animation("sprites/reactor.png", 80, 80);
        this.normalAnimation = new Animation("sprites/reactor_on.png", 80, 80, 0.1f, Animation.PlayMode.LOOP_PINGPONG);
        this.hotAnimation = new Animation("sprites/reactor_hot.png", 80, 80, 0.05f);
        this.brokenAnimation = new Animation("sprites/reactor_broken.png", 80, 80, 0.1f);
        this.extinguishedAnimation = new Animation("sprites/reactor_extinguished.png", 80, 80, 0.1f);

        setAnimation(this.offAnimation);
    }

    @Override
    public void addedToScene(Scene scene) {
        super.addedToScene(scene);
        new PerpetualReactorHeating(1).scheduleFor(this);
    }

    public int getTemperature() {
        return temperature;
    }

    public int getDamage() {
        return damage;
    }

    public void turnOn() {
        if (damage < 100) {
            isOn = true;
            updateAnimation();
            updateElectricityFlow();
        }
    }

    public void turnOff() {
        isOn = false;
        updateAnimation();
        updateElectricityFlow();
    }

    public boolean isRunning() {
        return isOn;
    }

    public void increaseTemperature(int increment) {
        if (!isOn) return;
        if (increment <= 0) return;
        if (damage >= 100) return;

        int effectiveIncrement = increment;

        if (damage >= 33 && damage <= 66) {
            effectiveIncrement = (int) Math.ceil(increment * 1.5f);
        } else if (damage > 66) {
            effectiveIncrement = (int) Math.ceil(increment * 2.0f);
        }

        temperature += effectiveIncrement;

        if (temperature >= 6000) {
            damage = 100;
            turnOff();
            return;
        } else if (temperature > 2000) {
            damage = (temperature - 2000) / 40;
        } else {
            damage = 0;
        }

        updateAnimation();
        updateElectricityFlow();
    }

    public void decreaseTemperature(int decrement) {
        if (!isOn) return;
        if (decrement <= 0) return;
        if (damage >= 100) return;

        int effectiveDecrement = decrement;

        if (damage >= 50) {
            effectiveDecrement /= 2;
        }

        temperature = Math.max(0, temperature - effectiveDecrement);

        updateAnimation();
        updateElectricityFlow();
    }

    public void repairWith(Hammer hammer) {
        if (hammer == null) return;
        if (damage <= 0 || damage >= 100) return;

        int oldTemperature = temperature;
        int helperDamage = damage - 50;

        hammer.use();

        damage = Math.max(0, helperDamage);

        int candidateTemperature = 2000 + helperDamage * 40;
        if (candidateTemperature < 0) candidateTemperature = 0;

        if (candidateTemperature < oldTemperature) {
            temperature = candidateTemperature;
        }

        updateAnimation();
        updateElectricityFlow();
    }

    public void extinguishWith(FireExtinguisher extinguisher) {
        if (extinguisher == null) return;
        if (damage < 100) return;

        extinguisher.use();

        if (temperature > 4000) {
            temperature = 4000;
        }

        updateAnimation();
        updateElectricityFlow();
    }

    public void addLight(Light light) {
        if (light == null) return;
        this.light = light;
        updateElectricityFlow();
    }

    public void removeLight() {
        if (this.light != null) {
            this.light.setElectricityFlow(false);
            this.light = null;
        }
    }

    private void updateElectricityFlow() {
        if (light != null) {
            boolean hasElectricity = isOn && damage < 100;
            light.setElectricityFlow(hasElectricity);
        }
    }

    private void updateAnimation() {
        if (damage >= 100) {
            if (temperature > 4000) {
                setAnimation(brokenAnimation);
            } else {
                setAnimation(extinguishedAnimation);
            }
        } else if (!isOn) {
            setAnimation(offAnimation);
        } else if (temperature > 4000) {
            setAnimation(hotAnimation);
        } else {
            setAnimation(normalAnimation);
        }
    }
}
