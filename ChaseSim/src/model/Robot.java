package model;

/**
 * 机器人（追捕者）。
 * <p>
 * 出生点由调动方指定，且必须两两不同。移动决策交给注入的 {@link MoveStrategy}：
 * 本阶段使用随机游走作为基线，第 3、4 周会替换为系统化探索与协作围堵策略。
 */
public class Robot extends Agent {

    public Robot(int id, Maze maze, Position start, MoveStrategy strategy) {
        super(id, "机器人" + id, maze, start, strategy);
    }

    @Override
    public void step() {
        stepByStrategy();
    }
}
