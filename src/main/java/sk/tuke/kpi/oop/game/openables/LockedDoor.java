package sk.tuke.kpi.oop.game.openables;

public class LockedDoor extends Door {

    private boolean locked;

    public LockedDoor() {
        super();
        this.locked = true;
    }

    public void lock() {
        this.locked = true;
        close();
    }

    public void unlock() {
        this.locked = false;
        open();
    }

    public boolean isLocked() {
        return locked;
    }

    @Override
    public void open() {
        if (locked) return;
        super.open();
    }

    @Override
    public void close() {
        if (locked) return;
        super.close();
    }
}
