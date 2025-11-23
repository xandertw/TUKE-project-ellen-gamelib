package sk.tuke.kpi.oop.game;

import sk.tuke.kpi.gamelib.Scene;
import sk.tuke.kpi.gamelib.framework.Scenario;
import sk.tuke.kpi.oop.game.tools.Hammer;

public class Gameplay extends Scenario {

    @Override
    public void setupPlay(Scene scene) {
        var markers = scene.getMap().getMarkers();
        var reactorMarker = markers.get("reactor-area-1");

        Reactor reactor = new Reactor();

        int reactorX;
        int reactorY;

        if (reactorMarker != null) {
            reactorX = reactorMarker.getPosX();
            reactorY = reactorMarker.getPosY();
        } else {
            reactorX = 100;
            reactorY = 100;
        }

        scene.addActor(reactor, reactorX, reactorY);

        reactor.turnOn();
        reactor.increaseTemperature(4000);

        Hammer hammer1 = new Hammer();
        Hammer hammer2 = new Hammer();
        Hammer hammer3 = new Hammer();

        scene.addActor(hammer1, reactorX + 50, reactorY);
        scene.addActor(hammer2, reactorX + 100, reactorY);
        scene.addActor(hammer3, reactorX + 150, reactorY);
    }
}
