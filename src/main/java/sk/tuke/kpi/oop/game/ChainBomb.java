package sk.tuke.kpi.oop.game;

import java.awt.geom.Ellipse2D;
import java.awt.geom.Rectangle2D;

public class ChainBomb extends TimeBomb {

    private static final float RADIUS = 50f;

    public ChainBomb(float delay) {
        super(delay);
    }

    @Override
    protected void explode() {
        if (getScene() != null) {
            float centerX = getPosX() + getAnimation().getWidth() / 2f;
            float centerY = getPosY() + getAnimation().getHeight() / 2f;

            Ellipse2D.Float blastArea = new Ellipse2D.Float(
                centerX - RADIUS,
                centerY - RADIUS,
                RADIUS * 2,
                RADIUS * 2
            );

            for (var actor : getScene().getActors()) {
                if (actor instanceof ChainBomb) {
                    ChainBomb other = (ChainBomb) actor;

                    if (other == this) continue;
                    if (other.isActivated()) continue;

                    Rectangle2D.Float otherBounds = new Rectangle2D.Float(
                        other.getPosX(),
                        other.getPosY(),
                        other.getAnimation().getWidth(),
                        other.getAnimation().getHeight()
                    );

                    if (blastArea.intersects(otherBounds)) {
                        other.activate();
                    }
                }
            }
        }

        super.explode();
    }
}
