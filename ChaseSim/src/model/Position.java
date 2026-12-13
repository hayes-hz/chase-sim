package model;

/**
 * 迷宫中的二维坐标值对象（不可变）。
 * <p>
 * 采用 Java 16+ 的 {@code record} 实现，自动获得 {@code equals} / {@code hashCode} /
 * {@code toString}。这一点对本系统很关键：共享记忆等并发容器需要把坐标当作键使用，
 * 只有值语义正确（两个内容相同的坐标必须相等且哈希一致）才能保证并发查表的正确性。
 * <p>
 * 坐标约定：{@code x} 向右增大，{@code y} 向下增大（与屏幕像素坐标系一致）。
 */
public record Position(int x, int y) implements Comparable<Position> {

    /** 返回沿指定方向平移一格之后的坐标 */
    public Position neighbor(Direction direction) {
        return new Position(x + direction.dx(), y + direction.dy());
    }

    /** 曼哈顿距离，供 A* 启发函数与距离比较使用 */
    public int manhattan(Position other) {
        return Math.abs(x - other.x()) + Math.abs(y - other.y());
    }

    /** 提供稳定的全序，便于调试输出与结果复现 */
    @Override
    public int compareTo(Position other) {
        int cmp = Integer.compare(x, other.x());
        return cmp != 0 ? cmp : Integer.compare(y, other.y());
    }
}
