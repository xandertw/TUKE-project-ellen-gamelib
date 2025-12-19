package sk.tuke.kpi.oop.game;

import sk.tuke.kpi.gamelib.Actor;
import sk.tuke.kpi.oop.game.items.Backpack;
import sk.tuke.kpi.oop.game.weapons.Firearm;

public interface Keeper extends Actor {
    Backpack getBackpack();

    interface Movable extends Actor {
        int getSpeed();

        default void startedMoving(Direction direction) { }
        default void stoppedMoving() { }
        default void collidedWithWall() { }
    }

    interface Armed extends Actor {
        Firearm getFirearm();
        void setFirearm(Firearm weapon);
    }
}
