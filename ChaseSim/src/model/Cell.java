package model;

/**
 * 迷宫中的一个格子。
 * <p>
 * 本系统采用「墙体占格」的建模方式：墙本身也是网格中的一个格子，而不是格子之间的边。
 * 这样迷宫就是一个纯粹的正方形二维数组，渲染与寻路都只需要处理一种坐标。
 */
public class Cell {

    private final int x;
    private final int y;
    private CellType type;

    public Cell(int x, int y, CellType type) {
        this.x = x;
        this.y = y;
        this.type = type;
    }

    public int x() {
        return x;
    }

    public int y() {
        return y;
    }

    public CellType type() {
        return type;
    }

    public void setType(CellType type) {
        this.type = type;
    }

    /** 墙不可通行，通道与出口可通行 */
    public boolean isWalkable() {
        return type != CellType.WALL;
    }

    public Position position() {
        return new Position(x, y);
    }

    @Override
    public String toString() {
        return "Cell" + position() + "[" + type + "]";
    }
}
