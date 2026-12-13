package model;

/**
 * 迷宫格子的类型。
 */
public enum CellType {

    /** 墙：不可通行 */
    WALL,

    /** 通道：可通行 */
    PATH,

    /** 出口：可通行，兔子到达即逃脱成功 */
    EXIT
}
