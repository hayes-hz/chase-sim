package pathfind;

import model.Direction;
import model.Maze;
import model.Position;

import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Deque;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * 基于广度优先搜索的最短路径。
 * <p>
 * 迷宫的每一步代价都是 1（无权图），因此 BFS 首次到达终点时得到的路径必然最短。
 * 实现上用「父指针表」记录每个格子是从哪来的，找到终点后回溯即可还原整条路径，
 * 相比在每个节点上保存一份完整路径，内存占用更低。
 * <p>
 * <b>一个已知的性能点：</b>目前每次调用都是全量重算，而兔子每走一步都要调用一次。
 * 由于本系统迷宫规模很小（几十乘几十），这个开销可以忽略；
 * 若后续要扩大到数百格级别，可以改为「从出口反向做一次 BFS、生成整张距离场」再复用。
 */
public class BfsPathFinder implements PathFinder {

    @Override
    public List<Position> findPath(Maze maze, Position start, Position goal) {
        if (start.equals(goal)) {
            return List.of(start);
        }
        if (!maze.isWalkable(goal)) {
            return List.of();
        }

        Map<Position, Position> parent = new HashMap<>();
        Deque<Position> queue = new ArrayDeque<>();
        parent.put(start, null);
        queue.add(start);

        while (!queue.isEmpty()) {
            Position current = queue.poll();
            if (current.equals(goal)) {
                return buildPath(parent, start, goal);
            }
            for (Direction direction : Direction.ALL) {
                Position next = current.neighbor(direction);
                if (!maze.isWalkable(next) || parent.containsKey(next)) {
                    continue;
                }
                parent.put(next, current);
                queue.add(next);
            }
        }
        return List.of();
    }

    /** 从终点沿父指针回溯到起点，再反转 */
    private List<Position> buildPath(Map<Position, Position> parent, Position start, Position goal) {
        List<Position> path = new ArrayList<>();
        Position current = goal;
        while (current != null) {
            path.add(current);
            if (current.equals(start)) {
                break;
            }
            current = parent.get(current);
        }
        Collections.reverse(path);
        return path;
    }
}
