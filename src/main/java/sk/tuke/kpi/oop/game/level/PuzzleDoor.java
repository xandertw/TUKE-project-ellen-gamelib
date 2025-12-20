package sk.tuke.kpi.oop.game.scenarios.level;

import sk.tuke.kpi.oop.game.openables.Door;

public class PuzzleDoor extends Door {

    private boolean unlocked = false;

    public PuzzleDoor(String name, Orientation orientation) {
        super(name, orientation);
        close();
    }

    @Override
    public void open() {
        if (unlocked) {
            super.open();
        }
    }

    public void unlock() {
        unlocked = true;
        super.open();
    }

    public boolean isUnlocked() {
        return unlocked;
    }
}
