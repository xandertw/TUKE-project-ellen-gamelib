package sk.tuke.kpi.oop.game.characters;

import sk.tuke.kpi.gamelib.graphics.Animation;

public class MotherAlien extends Alien {

    public MotherAlien() {
        super();

        Health health = new Health(200);

        Animation motherAnimation = new Animation(
            "sprites/mother.png",
            112, 162,
            0.1f,
            Animation.PlayMode.LOOP_PINGPONG
        );

        setAnimation(motherAnimation);
        motherAnimation.pause();
    }
}
