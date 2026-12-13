package strategy;

import model.Agent;
import model.Direction;
import model.Maze;
import model.MoveStrategy;
import model.Position;
import pathfind.PathFinder;

import java.util.List;
import java.util.Optional;

/**
 * 贪心逃逸策略：始终沿「当前位置到出口」的最短路径前进一步。
 * <p>
 * 这是兔子的默认策略，也是整个系统的行为基线。实现上把寻路委托给
 * {@link PathFinder}，因此换成 A* 或加入动态避障都不需要改本类。
 */
public class GreedyExitStrategy implements MoveStrategy {

    private final PathFinder pathFinder;

    public GreedyExitStrategy(PathFinder pathFinder) {
        this.pathFinder = pathFinder;
    }

    @Override
    public Optional<Direction> decide(Agent self, Maze maze) {
        List<Position> path = pathFinder.findPath(maze, self.position(), maze.exit());
        if (path.size() < 2) {
            return Optional.empty();
        }
        return directionBetween(self.position(), path.get(1));
    }

    /** 求两个相邻格之间的方向 */
    static Optional<Direction> directionBetween(Position from, Position to) {
        for (Direction direction : Direction.ALL) {
            if (to.equals(from.neighbor(direction))) {
                return Optional.of(direction);
            }
        }
        return Optional.empty();
    }
}
