package sk.tuke.kpi.oop.game.scenarios;

import sk.tuke.kpi.gamelib.Scene;
import sk.tuke.kpi.gamelib.framework.Scenario;
import sk.tuke.kpi.gamelib.framework.Player;
import sk.tuke.kpi.gamelib.actions.Invoke;
import sk.tuke.kpi.gamelib.actions.Wait;
import sk.tuke.kpi.gamelib.actions.ActionSequence;
import sk.tuke.kpi.gamelib.actions.When;
import sk.tuke.kpi.oop.game.*;
import sk.tuke.kpi.oop.game.items.Hammer;

public class TrainingGameplay extends Scenario {

    @Override
    public void setupPlay(Scene scene) {
        var markers = scene.getMap().getMarkers();
        var reactorMarker1 = markers.get("reactor-area-1");
        var coolerMarker1  = markers.get("cooler-area-1");
        var reactorMarker2 = markers.get("reactor-area-2");
        var coolerMarker2  = markers.get("cooler-area-2");
        var coolerMarker3  = markers.get("cooler-area-3");
        var computerMarker = markers.get("computer-area");

        // ----- нижний реактор -----
        Reactor reactor = new Reactor();

        int reactorX;
        int reactorY;

        if (reactorMarker1 != null) {
            reactorX = reactorMarker1.getPosX();
            reactorY = reactorMarker1.getPosY();
        } else {
            reactorX = 64;
            reactorY = 64;
        }

        scene.addActor(reactor, reactorX, reactorY);
        reactor.turnOn();

        int coolerX = (coolerMarker1 != null) ? coolerMarker1.getPosX() : reactorX;
        int coolerY = (coolerMarker1 != null) ? coolerMarker1.getPosY() : (reactorY + 80);

        Cooler cooler = new Cooler(reactor);
        scene.addActor(cooler, coolerX, coolerY);

        new ActionSequence<>(
            new Wait<>(5),
            new Invoke<>(cooler::turnOn)
        ).scheduleFor(cooler);

        Player player = scene.getFirstActorByType(Player.class);
        if (player != null) {
            player.setEnergy(100);
        }

        DefectiveLight defectiveLight = new DefectiveLight();
        scene.addActor(defectiveLight, reactorX + 80, reactorY);
        reactor.addDevice(defectiveLight);

        Helicopter helicopter = new Helicopter();
        scene.addActor(helicopter, reactorX + 300, reactorY);
        helicopter.searchAndDestroy();

        Hammer hammer1 = new Hammer();
        scene.addActor(hammer1, reactorX + 50, reactorY);

        new When<>(
            () -> reactor.getDamage() >= 70,
            new Invoke<>(() -> hammer1.useWith(reactor))
        ).scheduleFor(reactor);

        if (reactorMarker2 != null) {
            int r2x = reactorMarker2.getPosX();
            int r2y = reactorMarker2.getPosY();

            Reactor reactor2 = new Reactor();
            scene.addActor(reactor2, r2x, r2y);
            reactor2.turnOn();

            int c2x = (coolerMarker2 != null) ? coolerMarker2.getPosX() : r2x + 80;
            int c2y = (coolerMarker2 != null) ? coolerMarker2.getPosY() : r2y;
            Cooler cooler2 = new Cooler(reactor2);
            scene.addActor(cooler2, c2x, c2y);

            int c3x = (coolerMarker3 != null) ? coolerMarker3.getPosX() : r2x + 80;
            int c3y = (coolerMarker3 != null) ? coolerMarker3.getPosY() : r2y + 80;
            Cooler cooler3 = new Cooler(reactor2);
            scene.addActor(cooler3, c3x, c3y);
        }

        if (computerMarker != null) {
            Computer computer = new Computer();
            scene.addActor(computer, computerMarker.getPosX(), computerMarker.getPosY());
            reactor.addDevice(computer);
        }
    }
}
