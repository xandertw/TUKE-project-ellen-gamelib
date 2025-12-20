package sk.tuke.kpi.oop.game.scenarios.level;

import sk.tuke.kpi.gamelib.framework.AbstractActor;
import sk.tuke.kpi.gamelib.graphics.Animation;
import sk.tuke.kpi.oop.game.characters.Ripley;
import sk.tuke.kpi.oop.game.items.Usable;

public class PuzzleButton extends AbstractActor implements Usable<Ripley> {

    private final int buttonId;
    private boolean pressed = false;
    private PuzzleManager manager;

    public PuzzleButton(int buttonId) {
        this.buttonId = buttonId;
        setAnimation(new Animation("sprites/button_red.png"));
    }

    public void setManager(PuzzleManager manager) {
        this.manager = manager;
    }

    @Override
    public void useWith(Ripley ripley) {
        if (pressed || manager == null) return;

        pressed = true;
        setAnimation(new Animation("sprites/button_green.png"));
        manager.buttonPressed(buttonId);
    }

    @Override
    public Class<Ripley> getUsingActorClass() {
        return Ripley.class;
    }

    public void reset() {
        pressed = false;
        setAnimation(new Animation("sprites/button_red.png"));
    }

    public boolean isPressed() {
        return pressed;
    }
}
