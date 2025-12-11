package sk.tuke.kpi.oop.game.weapons;

public abstract class Firearm {

    private int ammo;
    private final int maxAmmo;

    public Firearm(int initialAmmo, int maxAmmo) {
        this.ammo = initialAmmo;
        this.maxAmmo = maxAmmo;
    }

    public Firearm(int ammo) {
        this(ammo, ammo);
    }

    public int getAmmo() {
        return ammo;
    }

    public void reload(int newAmmo) {
        ammo = Math.min(ammo + newAmmo, maxAmmo);
    }
}
