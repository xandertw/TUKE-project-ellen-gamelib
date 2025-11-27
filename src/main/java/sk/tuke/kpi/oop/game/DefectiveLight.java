package sk.tuke.kpi.oop.game;

import sk.tuke.kpi.gamelib.Scene;
import sk.tuke.kpi.gamelib.actions.Invoke;
import sk.tuke.kpi.gamelib.framework.actions.Loop;

public class DefectiveLight extends Light {

    public DefectiveLight() {
        super();
    }

    private void flicker() {
        int rnd = (int) (Math.random() * 21);
        if (rnd == 1) {
            toggle();
        }
    }

    @Override
    public void addedToScene(Scene scene) {
        super.addedToScene(scene);
        new Loop<>(
            new Invoke<>(this::flicker)
        ).scheduleFor(this);
    }
}
