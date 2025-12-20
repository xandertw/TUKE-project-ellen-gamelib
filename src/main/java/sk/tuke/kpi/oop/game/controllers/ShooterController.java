package sk.tuke.kpi.oop.game.controllers;

import sk.tuke.kpi.gamelib.Input;
import sk.tuke.kpi.gamelib.KeyboardListener;
import sk.tuke.kpi.oop.game.characters.Armed;
import sk.tuke.kpi.oop.game.actions.Fire;

public class ShooterController implements KeyboardListener {

    private final Armed actor;

    public ShooterController(Armed actor) {
        this.actor = actor;
    }

    @Override
    public void keyPressed(Input.Key key) {
        if (key == Input.Key.SPACE && actor != null) {
            new Fire<>().scheduleFor(actor);
        }
    }

    @Override
    public void keyReleased(Input.Key key) {
    }
}
