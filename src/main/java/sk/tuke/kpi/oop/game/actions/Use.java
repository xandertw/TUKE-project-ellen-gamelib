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

        usable.useWith(actor);
        setDone(true);
    }

    public Disposable scheduleForIntersectingWith(Actor mediatingActor) {
        if (!isSchedulable(mediatingActor)) return null;

        Scene scene = mediatingActor.getScene();
        Class<A> usingActorClass = usable.getUsingActorClass();

        A target = findTargetActor(scene, mediatingActor, usingActorClass);
        if (target == null) return null;

        return scheduleFor(target);
    }

    private boolean isSchedulable(Actor mediatingActor) {
        if (usable == null) return false;
        if (mediatingActor == null) return false;
        if (mediatingActor.getScene() == null) return false;
        return usable.getUsingActorClass() != null;
    }

    private A findTargetActor(Scene scene, Actor mediatingActor, Class<A> usingActorClass) {
        if (usingActorClass.isInstance(mediatingActor)) {
            return usingActorClass.cast(mediatingActor);
        }
        return findIntersectingActor(scene, mediatingActor, usingActorClass);
    }

    private A findIntersectingActor(Scene scene, Actor mediatingActor, Class<A> usingActorClass) {
        for (Actor actor : scene.getActors()) {
            if (actor != null && mediatingActor.intersects(actor) && usingActorClass.isInstance(actor)) {
                return usingActorClass.cast(actor);
            }
        }
        return null;
    }
}
