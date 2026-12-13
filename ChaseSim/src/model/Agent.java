package model;

/**
 * 智能体抽象基类。
 * <p>
 * <b>本阶段的驱动方式：</b>第 1 周由界面的 Swing 定时器在单线程中统一调用
 * {@link #step()}，先把「迷宫模型 + 渲染」这条链路跑通。
 * 第 2 周会改造为每个智能体持有独立线程，由 SimulationEngine 通过
 * {@code CyclicBarrier} 保证所有智能体同步推进，届时 {@code step()} 将成为线程体中的一步。
 * <p>
 * 类的职责边界：只管「我在哪、我能往哪走、我怎么走一步」，
 * 不含任何策略决策（交给 {@link MoveStrategy}）与胜负判定（交给 controller 包）。
 */
public abstract class Agent {

    private final int id;
    private final String name;
    private final Maze maze;
    private final MoveStrategy strategy;

    private Position position;
    private Position previous;
    private Direction lastMove;

    /**
     * @param id       全局唯一编号，机器人配色按此编号取自调色板
     * @param name     显示名称
     * @param maze     所在迷宫
     * @param start    出生点，必须可通行
     * @param strategy 移动策略
     */
    protected Agent(int id, String name, Maze maze, Position start, MoveStrategy strategy) {
        if (!maze.isWalkable(start)) {
            throw new IllegalArgumentException(name + " 的出生点不可通行：" + start);
        }
        this.id = id;
        this.name = name;
        this.maze = maze;
        this.position = start;
        this.previous = start;
        this.strategy = strategy;
    }

    /** 推进一步。各角色自行决定使用哪种策略或额外规则 */
    public abstract void step();

    /** 通用实现：向策略要一个方向，能走就走 */
    protected void stepByStrategy() {
        strategy.decide(this, maze).ifPresent(this::tryMove);
    }

    // ------------------------------------------------------------------ 状态读取

    public int id() {
        return id;
    }

    public String name() {
        return name;
    }

    public Position position() {
        return position;
    }

    /** 上一步所在位置，供策略避免原地来回抖动 */
    public Position previous() {
        return previous;
    }

    public Direction lastMove() {
        return lastMove;
    }

    public Maze maze() {
        return maze;
    }

    /** 是否已到达出口（兔子到达即逃脱成功） */
    public boolean isAtExit() {
        return maze.isExit(position);
    }

    /** 到目标格的曼哈顿距离，可用于威胁度估计 */
    public int distanceTo(Position target) {
        return position.manhattan(target);
    }

    // ------------------------------------------------------------------ 移动

    /**
     * 移动到目标格。
     * <p>
     * 三重校验：必须是曼哈顿距离为 1 的相邻格、必须在界内且可通行。
     * 校验放在这里而不是策略里，是为了保证<b>即使策略实现有缺陷，智能体也绝不会穿墙或瞬移</b>。
     *
     * @return 是否成功移动
     */
    protected boolean moveTo(Position next) {
        if (next.manhattan(position) != 1) {
            return false;
        }
        if (!maze.isWalkable(next)) {
            return false;
        }
        this.previous = this.position;
        this.position = next;
        this.lastMove = directionBetween(previous, next);
        return true;
    }

    /** 沿方向走一步 */
    protected boolean tryMove(Direction direction) {
        return moveTo(position.neighbor(direction));
    }

    /** 求从 {@code from} 到相邻格 {@code to} 的方向 */
    private static Direction directionBetween(Position from, Position to) {
        for (Direction direction : Direction.ALL) {
            if (to.equals(from.neighbor(direction))) {
                return direction;
            }
        }
        return null;
    }

    @Override
    public String toString() {
        return name + position;
    }
}
