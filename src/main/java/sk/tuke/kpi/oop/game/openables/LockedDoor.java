package sk.tuke.kpi.oop.game.openables;

public class LockedDoor extends Door {

    private boolean isLocked;

    public LockedDoor() {
        this("Locked door", Orientation.VERTICAL);
    }

    public LockedDoor(String name, Orientation orientation) {
        super(name, orientation);
        this.isLocked = true;
    }

    @Override
    public void open() {
        if (!isLocked) {
            super.open();
        }
    }

    public void unlock() {
        isLocked = false;
    }

    public void lock() {
        isLocked = true;
        close();
    }

    public boolean isLocked() {
        return isLocked;
    }
}
