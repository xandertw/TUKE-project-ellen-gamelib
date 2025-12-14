package sk.tuke.kpi.oop.game.characters;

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
        float normalized = angle % 360;
        if (normalized < 0) normalized += 360;

        if (normalized >= 315 || normalized < 45) {
            return NORTH;
        } else if (normalized >= 45 && normalized < 135) {
            return WEST;
        } else if (normalized >= 135 && normalized < 225) {
            return SOUTH;
        } else {
            return EAST;
        }
    }
}
