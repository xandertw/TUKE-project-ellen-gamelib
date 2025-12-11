package sk.tuke.kpi.oop.game;

import sk.tuke.kpi.gamelib.Scene;
import sk.tuke.kpi.gamelib.actions.Invoke;
import sk.tuke.kpi.gamelib.actions.Wait;
import sk.tuke.kpi.gamelib.actions.ActionSequence;
import sk.tuke.kpi.gamelib.framework.actions.Loop;
import sk.tuke.kpi.oop.game.items.Repairable;

public class DefectiveLight extends Light implements Repairable {

    private boolean broken = true;

    public DefectiveLight() {
        super();
    }

    private void flicker() {
        if (!broken) return;

        int rnd = (int) (Math.random() * 21);
        if (rnd == 1) {
            toggle();
        }
    }

    @Override
    public void addedToScene(Scene scene) {
        super.addedToScene(scene);
        new Loop<>(new Invoke<>(this::flicker)).scheduleFor(this);
    }

    @Override
    public boolean repair() {
        if (!broken) return false;

        broken = false;

        new ActionSequence<>(
            new Wait<>(10),
            new Invoke<>(() -> broken = true)
        ).scheduleFor(this);

        return true;
    }
}
