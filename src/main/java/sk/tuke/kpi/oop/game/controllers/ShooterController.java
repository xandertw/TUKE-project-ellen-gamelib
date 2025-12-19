package sk.tuke.kpi.oop.game.controllers;

import sk.tuke.kpi.gamelib.Input;
import sk.tuke.kpi.gamelib.KeyboardListener;
import sk.tuke.kpi.oop.game.Locker;
import sk.tuke.kpi.oop.game.actions.Fire;

public class ShooterController implements KeyboardListener {

    private final Locker.Armed actor;

    public ShooterController(Locker.Armed actor) {
        this.actor = actor;
    }

    @Override
    public void keyPressed(Input.Key key) {
        if (key == Input.Key.SPACE && actor != null) {
            new Fire<>().scheduleFor(actor);
        }
    }
}
