package sk.tuke.kpi.oop.game.actions;

import org.jetbrains.annotations.NotNull;
import sk.tuke.kpi.gamelib.Actor;
import sk.tuke.kpi.gamelib.Scene;
import sk.tuke.kpi.gamelib.Disposable;
import sk.tuke.kpi.gamelib.framework.actions.AbstractAction;
import sk.tuke.kpi.oop.game.items.Usable;

public class Use<A extends Actor> extends AbstractAction<A> {

    private final Usable<A> usable;

    public Use(@NotNull Usable<A> usable) {
        this.usable = usable;
    }

    @Override
    public void execute(float deltaTime) {
        if (isDone()) return;

        A actor = getActor();
        if (actor == null) {
            setDone(true);
            return;
        }

        if (usable != null) {
            usable.useWith(actor);
        }
        setDone(true);
    }

    public Disposable scheduleForIntersectingWith(Actor mediatingActor) {
        try {
            if (usable == null) return null;
            if (mediatingActor == null) return null;

            Scene scene = mediatingActor.getScene();
            if (scene == null) return null;

            Class<A> usingActorClass = usable.getUsingActorClass();
            if (usingActorClass == null) return null;

            if (usingActorClass.isInstance(mediatingActor)) {
                return this.scheduleFor(usingActorClass.cast(mediatingActor));
            }

            for (Actor actor : scene.getActors()) {
                if (actor == null) continue;
                if (mediatingActor.intersects(actor) && usingActorClass.isInstance(actor)) {
                    return this.scheduleFor(usingActorClass.cast(actor));
                }
            }
            return null;
        } catch (Exception e) {
            return null;
        }
    }
}
