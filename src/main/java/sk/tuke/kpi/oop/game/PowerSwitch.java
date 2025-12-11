package sk.tuke.kpi.oop.game;

import sk.tuke.kpi.gamelib.framework.AbstractActor;
import sk.tuke.kpi.gamelib.graphics.Animation;
import sk.tuke.kpi.gamelib.graphics.Color;
import sk.tuke.kpi.gamelib.Scene;

public class PowerSwitch extends AbstractActor {

    private Switchable device;

    public PowerSwitch(Switchable device) {
        this.device = device;

        Animation switchAnimation =
            new Animation("sprites/switch.png", 16, 16);
        setAnimation(switchAnimation);
    }

    @Override
    public void addedToScene(Scene scene) {
        super.addedToScene(scene);
        updateTint();
    }

    public Switchable getDevice() {
        return device;
    }

    public void switchOn() {
        if (device == null) return;
        device.turnOn();
        updateTint();
    }

    public void switchOff() {
        if (device == null) return;
        device.turnOff();
        updateTint();
    }

    public void toggle() {
        if (device == null) return;

        if (device.isOn()) {
            device.turnOff();
        } else {
            device.turnOn();
        }
        updateTint();
    }

    private void updateTint() {
        if (getAnimation() == null) return;

        if (device != null && !device.isOn()) {
            getAnimation().setTint(Color.GRAY);
        } else {
            getAnimation().setTint(Color.WHITE);
        }
    }
}
