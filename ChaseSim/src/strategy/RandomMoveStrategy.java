package strategy;

import model.Agent;
import model.Direction;
import model.Maze;
import model.MoveStrategy;
import model.Position;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.Random;

/**
 * 随机游走策略：机器人当前使用的基线策略。
 * <p>
 * 优先排除「上一个位置」以避免在两个格子之间反复横跳；只有走进死胡同时才退而求其次。
 * 第 3 周会用系统化探索与协作围堵策略替换它，届时它就是对比实验中的对照组。
 * <p>
 * 注：随机数由外部注入，这样整场仿真只依赖一个可指定种子的 {@link Random}，
 * 保证「相同种子 + 相同策略组合」能复现出完全一样的对局。
 */
public class RandomMoveStrategy implements MoveStrategy {

    private final Random random;

    public RandomMoveStrategy(Random random) {
        this.random = random;
    }

    @Override
    public Optional<Direction> decide(Agent self, Maze maze) {
        Position current = self.position();
        Position previous = self.previous();

        List<Direction> forward = new ArrayList<>(4);
        List<Direction> fallback = new ArrayList<>(4);

        for (Direction direction : Direction.ALL) {
            Position next = current.neighbor(direction);
            if (!maze.isWalkable(next)) {
                continue;
            }
            fallback.add(direction);
            if (!next.equals(previous)) {
                forward.add(direction);
            }
        }

        List<Direction> options = forward.isEmpty() ? fallback : forward;
        if (options.isEmpty()) {
            return Optional.empty();
        }
        return Optional.of(options.get(random.nextInt(options.size())));
    }
}
