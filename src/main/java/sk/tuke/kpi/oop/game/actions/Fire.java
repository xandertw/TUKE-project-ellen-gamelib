package sk.tuke.kpi.oop.game.actions;

import sk.tuke.kpi.gamelib.Actor;
import sk.tuke.kpi.gamelib.Scene;
import sk.tuke.kpi.gamelib.framework.actions.AbstractAction;
import sk.tuke.kpi.oop.game.characters.Armed;
import sk.tuke.kpi.oop.game.Direction;
import sk.tuke.kpi.oop.game.weapons.Bullet;
import sk.tuke.kpi.oop.game.weapons.Fireable;

public class Fire<A extends Armed> extends AbstractAction<A> {

    @SuppressWarnings({"unchecked", "rawtypes"})
    @Override
    public void execute(float deltaTime) {
        if (isDone()) return;

        A actor = getActor();
        if (actor == null || actor.getFirearm() == null) {
            setDone(true);
            return;
        }

        Fireable bullet = actor.getFirearm().fire();
        if (bullet == null) {
            setDone(true);
            return;
        }

        if (bullet instanceof Bullet) {
            ((Bullet) bullet).setShooter((Actor) actor);
        }

        Scene scene = ((Actor) actor).getScene();
        if (scene == null) {
            setDone(true);
            return;
        }

        Actor bulletActor = (Actor) bullet;
        Actor actorCast = (Actor) actor;

        int bulletX = actorCast.getPosX() + actorCast.getWidth() / 2 - bulletActor.getWidth() / 2;
        int bulletY = actorCast.getPosY() + actorCast.getHeight() / 2 - bulletActor.getHeight() / 2;

        scene.addActor(bulletActor, bulletX, bulletY);

        Direction direction = Direction.fromAngle(actorCast.getAnimation().getRotation());
        new Move(direction, Float.MAX_VALUE).scheduleFor((sk.tuke.kpi.oop.game.Movable) bullet);

        setDone(true);
    }
}
