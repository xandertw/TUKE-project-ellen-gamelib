package sk.tuke.kpi.oop.game;

import sk.tuke.kpi.gamelib.Scene;
import sk.tuke.kpi.gamelib.framework.AbstractActor;
import sk.tuke.kpi.gamelib.graphics.Animation;
import sk.tuke.kpi.oop.game.actions.PerpetualReactorHeating;
import sk.tuke.kpi.oop.game.items.Repairable;

import java.util.HashSet;
import java.util.Set;

public class Reactor extends AbstractActor implements Switchable, Repairable {
    private int temperature;
    private int damage;
    private boolean isOn;
    private Set<EnergyConsumer> devices;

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

        devices = new HashSet<>();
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

    @Override
    public void turnOn() {
        if (damage < 100) {
            isOn = true;
            updateAnimation();
            updateElectricityFlow();
        }
    }

    @Override
    public void turnOff() {
        isOn = false;
        updateAnimation();
        updateElectricityFlow();
    }

    @Override
    public boolean isOn() {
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

    @Override
    public boolean repair() {
        if (damage <= 0 || damage >= 100) return false;

        int oldTemperature = temperature;
        int helperDamage = damage - 50;

        damage = Math.max(0, helperDamage);

        int candidateTemperature = 2000 + helperDamage * 40;
        if (candidateTemperature < 0) candidateTemperature = 0;

        if (candidateTemperature < oldTemperature) {
            temperature = candidateTemperature;
        }

        updateAnimation();
        updateElectricityFlow();
        return true;
    }

    public boolean extinguish() {
        if (damage < 100) return false;

        if (temperature > 4000) {
            temperature = 4000;
        }

        updateAnimation();
        updateElectricityFlow();
        return true;
    }

    public void addDevice(EnergyConsumer device) {
        if (device == null) return;
        devices.add(device);
        updateElectricityFlow();
    }

    public void removeDevice(EnergyConsumer device) {
        if (device == null) return;
        if (devices.remove(device)) {
            device.setPowered(false);
        }
    }

    private void updateElectricityFlow() {
        boolean hasElectricity = isOn && damage < 100;
        for (EnergyConsumer device : devices) {
            device.setPowered(hasElectricity);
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
