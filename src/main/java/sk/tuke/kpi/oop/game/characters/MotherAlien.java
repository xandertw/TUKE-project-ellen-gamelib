package sk.tuke.kpi.oop.game.characters;

import sk.tuke.kpi.gamelib.graphics.Animation;
import sk.tuke.kpi.oop.game.behaviours.Behaviour;

public class MotherAlien extends Alien {

    public MotherAlien() {
        this(null);
    }

    public MotherAlien(Behaviour<? super MotherAlien> behaviour) {
        super(200, castBehaviour(behaviour));

        Animation motherAnimation = new Animation(
            "sprites/mother.png",
            112, 162,
            0.1f,
            Animation.PlayMode.LOOP_PINGPONG
        );

        setAnimation(motherAnimation);
        motherAnimation.pause();
    }

    @SuppressWarnings("unchecked")
    private static Behaviour<? super Alien> castBehaviour(Behaviour<? super MotherAlien> behaviour) {
        return (Behaviour<? super Alien>) behaviour;
    }
}

