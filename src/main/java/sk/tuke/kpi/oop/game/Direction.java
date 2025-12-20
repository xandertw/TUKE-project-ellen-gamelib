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
            case NORTHWEST: return 45f;
            case WEST: return 90f;
            case SOUTHWEST: return 135f;
            case SOUTH: return 180f;
            case SOUTHEAST: return 225f;
            case EAST: return 270f;
            case NORTHEAST: return 315f;
            default: return 0f;
        }
    }

    public Direction combine(Direction other) {
        if (other == null) return this;
        if (this == NONE) return other;
        if (other == NONE) return this;

        int ndx = clamp(this.dx + other.dx);
        int ndy = clamp(this.dy + other.dy);

        for (Direction d : values()) {
            if (d.dx == ndx && d.dy == ndy) {
                return d;
            }
        }
        return NONE;
    }

    public static Direction fromAngle(float angle) {
        float a = angle % 360f;
        if (a < 0f) a += 360f;

        if (a >= 337.5f || a < 22.5f) return NORTH;
        if (a < 67.5f)  return NORTHWEST;
        if (a < 112.5f) return WEST;
        if (a < 157.5f) return SOUTHWEST;
        if (a < 202.5f) return SOUTH;
        if (a < 247.5f) return SOUTHEAST;
        if (a < 292.5f) return EAST;
        return NORTHEAST;
    }

    private static int clamp(int v) {
        if (v > 1) return 1;
        if (v < -1) return -1;
        return v;
    }
}
