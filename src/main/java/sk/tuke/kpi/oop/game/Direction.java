package sk.tuke.kpi.oop.game;

public enum Direction {
    NORTH(0, 1),
    EAST(1, 0),
    SOUTH(0, -1),
    WEST(-1, 0),
    NORTHEAST(1, 1),
    SOUTHEAST(1, -1),
    SOUTHWEST(-1, -1),
    NORTHWEST(-1, 1),
    NONE(0, 0);

    private final int dx;
    private final int dy;

    Direction(int dx, int dy) {
        this.dx = dx;
        this.dy = dy;
    }

    public int getDx() {
        return dx;
    }

    public int getDy() {
        return dy;
    }

    public float getAngle() {
        switch (this) {
            case NORTH: return 0f;
            case EAST: return 270f;
            case SOUTH: return 180f;
            case WEST: return 90f;
            case NORTHEAST: return 315f;
            case SOUTHEAST: return 225f;
            case SOUTHWEST: return 135f;
            case NORTHWEST: return 45f;
            default: return 0f;
        }
    }

    public static Direction fromAngle(float angle) {
        float a = angle % 360f;
        if (a < 0) a += 360f;

        if (a == 0f) return NORTH;
        if (a == 45f) return NORTHWEST;
        if (a == 90f) return WEST;
        if (a == 135f) return SOUTHWEST;
        if (a == 180f) return SOUTH;
        if (a == 225f) return SOUTHEAST;
        if (a == 270f) return EAST;
        if (a == 315f) return NORTHEAST;

        if (a > 315f || a < 45f) return NORTH;
        if (a > 45f && a < 90f) return NORTHWEST;
        if (a > 90f && a < 135f) return SOUTHWEST;
        if (a > 135f && a < 180f) return SOUTH;
        if (a > 180f && a < 225f) return SOUTHEAST;
        if (a > 225f && a < 270f) return EAST;
        if (a > 270f && a < 315f) return NORTHEAST;

        return NONE;
    }

    public Direction combine(Direction other) {
        if (other == null) return this;
        int ndx = clamp(this.dx + other.dx);
        int ndy = clamp(this.dy + other.dy);

        for (Direction d : values()) {
            if (d.dx == ndx && d.dy == ndy) return d;
        }
        return NONE;
    }

    private static int clamp(int v) {
        if (v > 1) return 1;
        if (v < -1) return -1;
        return v;
    }
}
