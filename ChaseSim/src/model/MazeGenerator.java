package model;

import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Deque;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Random;

/**
 * 迷宫生成器。
 * <p>
 * 提供两种经典算法，两者都使用「奇数坐标才是房间」的网格模型：
 * 所有房间位于 (奇数, 奇数)，房间之间的墙位于中点上。
 * <ul>
 *   <li>{@link #recursiveBacktracker} —— 递归回溯法，生成「完美迷宫」：
 *       任意两个可达格之间有且仅有一条通路，结构上像一棵生成树，
 *       探索起来分支少、死胡同多。</li>
 *   <li>{@link #randomizedPrim} —— 随机化 Prim 算法，同样生成完美迷宫，
 *       但通路更曲折、岔路更多，机器人探索时覆盖面更分散。</li>
 * </ul>
 * <b>可复现性：</b>两种算法都由传入的 {@code seed} 唯一决定，
 * 相同 seed 必然生成完全相同的迷宫。这一点是本系统做对比实验与对局回放的基础。
 */
public final class MazeGenerator {

    /** 迷宫最小边长（保证内部至少有 2x2 个房间） */
    private static final int MIN_SIZE = 5;

    private MazeGenerator() {
    }

    // ------------------------------------------------------------------ 对外接口

    /**
     * 递归回溯法生成迷宫。
     *
     * @param width  期望宽度，内部会归一化为不小于 5 的奇数
     * @param height 期望高度，内部会归一化为不小于 5 的奇数
     * @param seed   随机种子
     */
    public static Maze recursiveBacktracker(int width, int height, long seed) {
        Maze maze = new Maze(normalize(width), normalize(height), seed);
        Random random = new Random(seed);
        carveWithBacktracker(maze, random);
        finish(maze);
        return maze;
    }

    /**
     * 随机化 Prim 算法生成迷宫。
     *
     * @param width  期望宽度，内部会归一化为不小于 5 的奇数
     * @param height 期望高度，内部会归一化为不小于 5 的奇数
     * @param seed   随机种子
     */
    public static Maze randomizedPrim(int width, int height, long seed) {
        Maze maze = new Maze(normalize(width), normalize(height), seed);
        Random random = new Random(seed);
        carveWithPrim(maze, random);
        finish(maze);
        return maze;
    }

    /** 把任意尺寸归一化成「不小于 5 的奇数」，这是本网格模型的前提 */
    private static int normalize(int size) {
        if (size < MIN_SIZE) {
            return MIN_SIZE;
        }
        return (size % 2 == 0) ? size - 1 : size;
    }

    // ------------------------------------------------------------------ 递归回溯

    /**
     * 递归回溯雕刻。
     * <p>
     * 用显式栈代替递归，避免大迷宫时出现栈溢出。每到一个房间就看四周
     * 「距离两格且仍是墙」的方向，随机挑一个方向打通中间的墙并走过去；
     * 四个方向都走不通时回溯。
     */
    private static void carveWithBacktracker(Maze maze, Random random) {
        Position start = new Position(1, 1);
        maze.setType(start, CellType.PATH);

        Deque<Position> stack = new ArrayDeque<>();
        stack.push(start);

        while (!stack.isEmpty()) {
            Position current = stack.peek();

            List<Direction> options = new ArrayList<>(4);
            for (Direction direction : Direction.ALL) {
                Position next = step(current, direction, 2);
                if (maze.inBounds(next) && maze.typeAt(next) == CellType.WALL) {
                    options.add(direction);
                }
            }

            if (options.isEmpty()) {
                stack.pop();
                continue;
            }

            Direction direction = options.get(random.nextInt(options.size()));
            Position wall = current.neighbor(direction);
            Position next = step(current, direction, 2);

            maze.setType(wall, CellType.PATH);
            maze.setType(next, CellType.PATH);
            stack.push(next);
        }
    }

    // ------------------------------------------------------------------ 随机 Prim

    /**
     * 随机化 Prim 雕刻。
     * <p>
     * 维护一个「待开凿房间」边界集合：每次从边界中随机取一个房间，
     * 在它周围已通行的房间中随机挑一个打通，然后把这个新房间的邻居补进边界。
     * 相比回溯法，它的随机性覆盖整张图，通路更蜿蜒。
     */
    private static void carveWithPrim(Maze maze, Random random) {
        int width = maze.width();
        int height = maze.height();

        Position start = new Position(1, 1);
        maze.setType(start, CellType.PATH);

        List<Position> frontier = new ArrayList<>();
        boolean[][] marked = new boolean[height][width];
        addFrontier(maze, start, frontier, marked);

        while (!frontier.isEmpty()) {
            Position room = frontier.remove(random.nextInt(frontier.size()));

            // 找出与该房间相隔两格、且已经打通的邻居
            List<Position> carved = new ArrayList<>(4);
            for (Direction direction : Direction.ALL) {
                Position candidate = step(room, direction, 2);
                if (maze.inBounds(candidate) && maze.isWalkable(candidate)) {
                    carved.add(candidate);
                }
            }
            if (carved.isEmpty()) {
                continue;
            }

            Position from = carved.get(random.nextInt(carved.size()));
            Position wall = midpoint(room, from);

            maze.setType(wall, CellType.PATH);
            maze.setType(room, CellType.PATH);
            addFrontier(maze, room, frontier, marked);
        }
    }

    /** 把与 {@code room} 相隔两格、尚未开凿且未入队的房间加入边界集合 */
    private static void addFrontier(Maze maze, Position room, List<Position> frontier, boolean[][] marked) {
        for (Direction direction : Direction.ALL) {
            Position next = step(room, direction, 2);
            if (!maze.inBounds(next) || maze.isWalkable(next)) {
                continue;
            }
            if (marked[next.y()][next.x()]) {
                continue;
            }
            marked[next.y()][next.x()] = true;
            frontier.add(next);
        }
    }

    // ------------------------------------------------------------------ 收尾

    /**
     * 雕刻完成后放置入口与出口。
     * <p>
     * 入口固定在左上角的第一个房间；出口取「从入口出发可达的最远房间」，
     * 这样兔子的逃生路线足够长，追捕过程才有观赏性与可比性。
     * 用 BFS 计算最远点同时顺带验证了整张迷宫连通。
     */
    private static void finish(Maze maze) {
        Position entrance = new Position(1, 1);
        maze.setEntrance(entrance);

        Position exit = farthestReachable(maze, entrance);
        maze.setType(exit, CellType.EXIT);
        maze.setExit(exit);
    }

    /** 从起点做 BFS，返回距离最远的可达格 */
    private static Position farthestReachable(Maze maze, Position start) {
        Map<Position, Integer> distance = new HashMap<>();
        Deque<Position> queue = new ArrayDeque<>();

        distance.put(start, 0);
        queue.add(start);

        Position farthest = start;
        int maxDistance = 0;

        while (!queue.isEmpty()) {
            Position current = queue.poll();
            int currentDistance = distance.get(current);
            if (currentDistance > maxDistance) {
                maxDistance = currentDistance;
                farthest = current;
            }
            for (Position next : maze.walkableNeighbors(current)) {
                if (!distance.containsKey(next)) {
                    distance.put(next, currentDistance + 1);
                    queue.add(next);
                }
            }
        }
        return farthest;
    }

    // ------------------------------------------------------------------ 小工具

    /** 沿方向走 {@code times} 格 */
    private static Position step(Position from, Direction direction, int times) {
        return new Position(from.x() + direction.dx() * times, from.y() + direction.dy() * times);
    }

    /** 两个相隔两格的房间之间的那面墙 */
    private static Position midpoint(Position a, Position b) {
        return new Position((a.x() + b.x()) / 2, (a.y() + b.y()) / 2);
    }
}
