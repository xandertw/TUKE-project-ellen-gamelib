package sk.tuke.kpi.oop.game.tools;

import sk.tuke.kpi.gamelib.framework.AbstractActor;

public abstract class BreakableTool extends AbstractActor {
    protected int remainingUses;

    public BreakableTool(int uses) {
        this.remainingUses = uses;
    }

    public int getRemainingUses() {
        return remainingUses;
    }

    public void use() {
        if (remainingUses > 0) {
            remainingUses--;
        }
        if (remainingUses == 0 && getScene() != null) {
            getScene().removeActor(this);
        }
    }
}
