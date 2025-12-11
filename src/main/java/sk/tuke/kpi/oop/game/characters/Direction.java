package sk.tuke.kpi.oop.game.characters;

public enum Direction {
    NORTH(0, 1, 0f),
    EAST(1, 0, 270f),
    SOUTH(0, -1, 180f),
    WEST(-1, 0, 90f);

    private final int dx;
    private final int dy;
    private final float angle;

    Direction(int dx, int dy, float angle) {
        this.dx = dx;
        this.dy = dy;
        this.angle = angle;
    }

    public int getDx() {
        return dx;
    }

    public int getDy() {
        return dy;
    }

    public float getAngle() {
        return angle;
    }
}
