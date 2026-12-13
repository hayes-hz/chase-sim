package model;

import java.util.Optional;

/**
 * 移动策略：本系统的两个多态扩展点之一。
 * <p>
 * 智能体本身只负责「位置、移动合法性、状态」这些领域不变的部分，
 * 而「这一步该往哪走」被抽到本接口中。新增一种行为（例如随机游走、贪心逃逸、
 * 系统化探索、围堵追捕）只需实现本接口并在装配时注入，
 * <b>无需修改仿真引擎，也无需修改智能体类</b>——这正是开闭原则的落地方式。
 * <p>
 * 标注为函数式接口，因此简单策略可以直接用 Lambda 表达式给出。
 */
@FunctionalInterface
public interface MoveStrategy {

    /**
     * 决定本步的移动方向。
     *
     * @param self 调用方智能体，可读取其当前位置、上一个位置与角色
     * @param maze 所在迷宫，用于查询可通行性
     * @return 本步的方向；无路可走或选择原地不动时返回 {@link Optional#empty()}
     */
    Optional<Direction> decide(Agent self, Maze maze);
}
