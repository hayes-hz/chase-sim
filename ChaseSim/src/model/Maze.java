package model;

import java.util.ArrayList;
import java.util.List;

/**
 * 迷宫。
 * <p>
 * 内部是一个 {@code Cell[height][width]} 的二维数组（注意下标为 {@code [y][x]}）。
 * 该类只负责「数据结构 + 几何查询」，不包含任何生成算法（见 {@link MazeGenerator}）
 * 与仿真逻辑（见 controller 包）。
 */
public class Maze {

    private final int width;
    private final int height;
    private final long seed;
    private final Cell[][] grid;

    private Position entrance;
    private Position exit;

    /**
     * 创建一个全为墙的空迷宫。
     *
     * @param width  宽度（格数），不得小于 5
     * @param height 高度（格数），不得小于 5
     * @param seed   生成该迷宫所用的随机种子，仅用于记录与复现
     */
    public Maze(int width, int height, long seed) {
        if (width < 5 || height < 5) {
            throw new IllegalArgumentException("迷宫尺寸不得小于 5x5，当前为 " + width + "x" + height);
        }
        this.width = width;
        this.height = height;
        this.seed = seed;
        this.grid = new Cell[height][width];
        for (int y = 0; y < height; y++) {
            for (int x = 0; x < width; x++) {
                grid[y][x] = new Cell(x, y, CellType.WALL);
            }
        }
    }

    // ------------------------------------------------------------------ 基本属性

    public int width() {
        return width;
    }

    public int height() {
        return height;
    }

    public long seed() {
        return seed;
    }

    public Position entrance() {
        return entrance;
    }

    public Position exit() {
        return exit;
    }

    /** 入口即兔子的出生点，由生成器在雕刻完成后设置 */
    public void setEntrance(Position entrance) {
        this.entrance = entrance;
    }

    /** 出口由生成器在雕刻完成后设置 */
    public void setExit(Position exit) {
        this.exit = exit;
    }

    // ------------------------------------------------------------------ 格子访问

    public boolean inBounds(int x, int y) {
        return x >= 0 && x < width && y >= 0 && y < height;
    }

    public boolean inBounds(Position position) {
        return inBounds(position.x(), position.y());
    }

    public Cell cellAt(int x, int y) {
        return grid[y][x];
    }

    public Cell cellAt(Position position) {
        return grid[position.y()][position.x()];
    }

    public CellType typeAt(Position position) {
        return cellAt(position).type();
    }

    public void setType(Position position, CellType type) {
        cellAt(position).setType(type);
    }

    /** 越界一律视为不可通行，这样调用方不必先做边界判断 */
    public boolean isWalkable(Position position) {
        return inBounds(position) && cellAt(position).isWalkable();
    }

    /** 出口判定：兔子到达该格即视为逃脱成功 */
    public boolean isExit(Position position) {
        return exit != null && exit.equals(position);
    }

    /** 返回四个方向中所有可通行的相邻格（不含斜向） */
    public List<Position> walkableNeighbors(Position position) {
        List<Position> result = new ArrayList<>(4);
        for (Direction direction : Direction.ALL) {
            Position next = position.neighbor(direction);
            if (isWalkable(next)) {
                result.add(next);
            }
        }
        return result;
    }

    /** 按行优先顺序遍历全部格子 */
    public List<Cell> allCells() {
        List<Cell> cells = new ArrayList<>(width * height);
        for (int y = 0; y < height; y++) {
            for (int x = 0; x < width; x++) {
                cells.add(grid[y][x]);
            }
        }
        return cells;
    }

    @Override
    public String toString() {
        return "Maze[" + width + "x" + height + ", seed=" + seed + "]";
    }
}
