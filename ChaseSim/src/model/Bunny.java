package model;

/**
 * 兔子（逃逸者）。
 * <p>
 * 出生点固定为迷宫入口，目标是到达出口。移动决策完全交给注入的
 * {@link MoveStrategy}，本类目前只承担「角色标识」这一职责；
 * 第 3 周会在此加入更复杂的逃逸规则（例如按机器人威胁度选择落点）。
 */
public class Bunny extends Agent {

    public Bunny(int id, Maze maze, Position start, MoveStrategy strategy) {
        super(id, "兔子", maze, start, strategy);
    }

    @Override
    public void step() {
        stepByStrategy();
    }
}
