package model;

/**
 * 四个基本移动方向。
 * <p>
 * 坐标约定：{@code y} 向下增大，因此 {@code UP} 的 {@code dy} 为 -1。
 * 单步移动只允许上、下、左、右四个方向，不允许斜向穿越墙角。
 */
public enum Direction {

    UP(0, -1),
    DOWN(0, 1),
    LEFT(-1, 0),
    RIGHT(1, 0);

    /**
     * 缓存的全部方向数组。
     * <p>
     * {@code values()} 每次调用都会克隆一个新数组，而寻路与渲染循环里会高频遍历方向，
     * 因此这里缓存一份常量数组，避免在热路径上反复分配内存。
     */
    public static final Direction[] ALL = values();

    private final int dx;
    private final int dy;

    Direction(int dx, int dy) {
        this.dx = dx;
        this.dy = dy;
    }

    public int dx() {
        return dx;
    }

    public int dy() {
        return dy;
    }

    /** 反方向，用于避免智能体原地来回抖动 */
    public Direction opposite() {
        return switch (this) {
            case UP -> DOWN;
            case DOWN -> UP;
            case LEFT -> RIGHT;
            case RIGHT -> LEFT;
        };
    }
}
