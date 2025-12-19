package sk.tuke.kpi.oop.game;

import sk.tuke.kpi.gamelib.Actor;
import sk.tuke.kpi.oop.game.weapons.Firearm;

public interface Armed extends Actor {
    Firearm getFirearm();
    void setFirearm(Firearm weapon);
}
