package sk.tuke.kpi.oop.game.scenarios.level;

import sk.tuke.kpi.gamelib.actions.ActionSequence;
import sk.tuke.kpi.gamelib.actions.Invoke;
import sk.tuke.kpi.gamelib.actions.Wait;
import sk.tuke.kpi.oop.game.Direction;
import sk.tuke.kpi.oop.game.actions.Move;
import sk.tuke.kpi.oop.game.behaviours.Behaviour;
import sk.tuke.kpi.oop.game.characters.Alien;
import sk.tuke.kpi.oop.game.characters.Ripley;

public class FollowPlayer implements Behaviour<Alien> {

    @Override
    public void setUp(Alien actor) {
        if (actor == null) return;
        followPlayer(actor);
    }

    @SuppressWarnings("unchecked")
    private void followPlayer(Alien actor) {
        if (actor.getScene() == null) return;

        Ripley ripley = actor.getScene().getFirstActorByType(Ripley.class);
        if (ripley == null) {
            new ActionSequence<>(
                new Wait<>(0.5f),
                new Invoke<>(() -> followPlayer(actor))
            ).scheduleFor(actor);
            return;
        }

        int dx = ripley.getPosX() - actor.getPosX();
        int dy = ripley.getPosY() - actor.getPosY();

        Direction direction;
        if (Math.abs(dx) > Math.abs(dy)) {
            direction = dx > 0 ? Direction.EAST : Direction.WEST;
        } else {
            direction = dy > 0 ? Direction.NORTH : Direction.SOUTH;
        }

        new ActionSequence<>(
            new Move<>(direction, 0.65f),
            new Invoke<>(() -> followPlayer(actor))
        ).scheduleFor(actor);
    }
}
