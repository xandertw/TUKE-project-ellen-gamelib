package sk.tuke.kpi.oop.game.scenarios;

import sk.tuke.kpi.gamelib.Actor;
import sk.tuke.kpi.gamelib.GameApplication;
import sk.tuke.kpi.gamelib.Scene;
import sk.tuke.kpi.gamelib.SceneListener;
import sk.tuke.kpi.oop.game.characters.Ripley;
import sk.tuke.kpi.oop.game.controllers.MovableController;
import sk.tuke.kpi.oop.game.controllers.KeeperController;
import sk.tuke.kpi.oop.game.items.Ammo;
import sk.tuke.kpi.oop.game.items.Backpack;
import sk.tuke.kpi.oop.game.items.Energy;
import sk.tuke.kpi.oop.game.items.FireExtinguisher;
import sk.tuke.kpi.oop.game.items.Usable;
import sk.tuke.kpi.oop.game.actions.Use;

public class FirstSteps implements SceneListener {

    private Ripley ripley;

    @Override
    public void sceneInitialized(Scene scene) {
        ripley = new Ripley();
        scene.addActor(ripley, 0, 0);

        scene.getInput().registerListener(new MovableController(ripley));
        scene.getInput().registerListener(new KeeperController(ripley));

        Backpack backpack = ripley.getBackpack();
        scene.getGame().pushActorContainer(backpack);

        backpack.add(new Energy());
        backpack.add(new Ammo());
        backpack.add(new FireExtinguisher());

        Energy energyOnGround = new Energy();
        scene.addActor(energyOnGround, 100, 0);

        Ammo ammoOnGround = new Ammo();
        scene.addActor(ammoOnGround, 150, 0);
    }

    @Override
    public void sceneUpdating(Scene scene) {
        if (ripley == null) return;

        ripley.showRipleyState(scene);

        for (Actor actor : scene.getActors()) {
            if (!(actor instanceof Usable)) continue;
            if (!ripley.intersects(actor)) continue;

            @SuppressWarnings("unchecked")
            Usable<Ripley> usable = (Usable<Ripley>) actor;
            new Use<>(usable).scheduleFor(ripley);
            break;
        }
    }
}
