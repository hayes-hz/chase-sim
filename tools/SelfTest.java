import model.Bunny;
import model.Cell;
import model.CellType;
import model.Maze;
import model.MazeGenerator;
import model.Position;
import model.Robot;
import pathfind.BfsPathFinder;
import pathfind.PathFinder;
import strategy.GreedyExitStrategy;
import strategy.RandomMoveStrategy;

import java.util.ArrayDeque;
import java.util.Deque;
import java.util.HashSet;
import java.util.List;
import java.util.Random;
import java.util.Set;

/**
 * 逻辑自测程序（不依赖图形界面）。
 * <p>
 * 用 {@code javac -cp <out> -d tools/out tools/SelfTest.java} 编译，
 * 再 {@code java -cp "<out>;tools/out" SelfTest} 运行，
 * 或直接双击 run_tests.bat。
 * <p>
 * 覆盖五类不变量：
 * <ol>
 *   <li>迷宫生成：尺寸归一化、出入口合法、全部通道连通；</li>
 *   <li>可复现性：相同种子生成完全相同的迷宫；</li>
 *   <li>寻路：路径连续、全程可通行、起终点正确；</li>
 *   <li>智能体移动合法性：永不穿墙、永不瞬移；</li>
 *   <li>整体仿真：兔子必定在最短路径步数内到达出口。</li>
 * </ol>
 * 这些不变量是后续做多线程改造时的「安全网」——改造后重跑一遍，行为不能被破坏。
 */
public class SelfTest {

    private static int passed;
    private static int failed;

    private static final int[] WIDTHS = {9, 21, 41, 30};
    private static final int[] HEIGHTS = {7, 15, 25, 30};
    private static final int SEEDS = 20;

    public static void main(String[] args) {
        System.out.println("========== 多线程智能体追捕仿真 - 逻辑自测 ==========");

        testMazeInvariants();
        testDeterminism();
        testPathFinder();
        testAgentMoveLegality();
        testBunnyReachesExit();

        System.out.println("----------------------------------------------------");
        System.out.println("通过: " + passed + "    失败: " + failed);
        System.out.println(failed == 0 ? "结果: ALL PASS" : "结果: FAILED");
        System.out.println("====================================================");
        System.exit(failed == 0 ? 0 : 1);
    }

    // ------------------------------------------------------------------ 1 迷宫不变量

    private static void testMazeInvariants() {
        for (int i = 0; i < WIDTHS.length; i++) {
            for (long seed = 0; seed < SEEDS; seed++) {
                String tag = WIDTHS[i] + "x" + HEIGHTS[i] + " seed=" + seed;
                verifyMaze(MazeGenerator.recursiveBacktracker(WIDTHS[i], HEIGHTS[i], seed), "回溯 " + tag);
                verifyMaze(MazeGenerator.randomizedPrim(WIDTHS[i], HEIGHTS[i], seed), "Prim " + tag);
            }
        }
    }

    private static void verifyMaze(Maze maze, String label) {
        check(label + " 尺寸为不小于5的奇数", maze.width() >= 5 && maze.height() >= 5
                && maze.width() % 2 == 1 && maze.height() % 2 == 1);
        check(label + " 入口可通行", maze.isWalkable(maze.entrance()));
        check(label + " 出口可通行", maze.isWalkable(maze.exit()));
        check(label + " 出口标记类型正确", maze.typeAt(maze.exit()) == CellType.EXIT);
        check(label + " 出入口不重合", !maze.exit().equals(maze.entrance()));
        check(label + " 全部通道连通", countReachable(maze) == countWalkable(maze));
    }

    private static int countWalkable(Maze maze) {
        int count = 0;
        for (Cell cell : maze.allCells()) {
            if (cell.isWalkable()) {
                count++;
            }
        }
        return count;
    }

    private static int countReachable(Maze maze) {
        Set<Position> visited = new HashSet<>();
        Deque<Position> queue = new ArrayDeque<>();
        visited.add(maze.entrance());
        queue.add(maze.entrance());
        while (!queue.isEmpty()) {
            for (Position next : maze.walkableNeighbors(queue.poll())) {
                if (visited.add(next)) {
                    queue.add(next);
                }
            }
        }
        return visited.size();
    }

    // ------------------------------------------------------------------ 2 可复现性

    private static void testDeterminism() {
        Maze a = MazeGenerator.randomizedPrim(41, 25, 12345L);
        Maze b = MazeGenerator.randomizedPrim(41, 25, 12345L);
        Maze c = MazeGenerator.randomizedPrim(41, 25, 54321L);

        check("相同种子生成相同迷宫", sameLayout(a, b));
        check("不同种子生成不同迷宫", !sameLayout(a, c));

        Maze d = MazeGenerator.recursiveBacktracker(41, 25, 777L);
        Maze e = MazeGenerator.recursiveBacktracker(41, 25, 777L);
        check("回溯算法相同种子可复现", sameLayout(d, e));
    }

    private static boolean sameLayout(Maze a, Maze b) {
        if (a.width() != b.width() || a.height() != b.height()) {
            return false;
        }
        for (int y = 0; y < a.height(); y++) {
            for (int x = 0; x < a.width(); x++) {
                if (a.typeAt(new Position(x, y)) != b.typeAt(new Position(x, y))) {
                    return false;
                }
            }
        }
        return a.exit().equals(b.exit());
    }

    // ------------------------------------------------------------------ 3 寻路

    private static void testPathFinder() {
        PathFinder finder = new BfsPathFinder();
        for (long seed = 0; seed < SEEDS; seed++) {
            Maze maze = MazeGenerator.recursiveBacktracker(41, 25, seed);
            List<Position> path = finder.findPath(maze, maze.entrance(), maze.exit());

            check("seed=" + seed + " 路径非空", !path.isEmpty());
            check("seed=" + seed + " 起点正确", path.get(0).equals(maze.entrance()));
            check("seed=" + seed + " 终点正确", path.get(path.size() - 1).equals(maze.exit()));
            check("seed=" + seed + " 逐步相邻", isContiguous(path));
            check("seed=" + seed + " 全程可通行", path.stream().allMatch(maze::isWalkable));
        }

        Maze maze = MazeGenerator.randomizedPrim(21, 15, 3L);
        check("起点等于终点时返回单元素路径",
                new BfsPathFinder().findPath(maze, maze.entrance(), maze.entrance()).size() == 1);
        check("目标不可通行时返回空路径",
                new BfsPathFinder().findPath(maze, maze.entrance(), new Position(0, 0)).isEmpty());
    }

    private static boolean isContiguous(List<Position> path) {
        for (int i = 1; i < path.size(); i++) {
            if (path.get(i).manhattan(path.get(i - 1)) != 1) {
                return false;
            }
        }
        return true;
    }

    // ------------------------------------------------------------------ 4 移动合法性

    private static void testAgentMoveLegality() {
        Maze maze = MazeGenerator.randomizedPrim(41, 25, 99L);
        Random random = new Random(99);
        Robot robot = new Robot(1, maze, firstWalkable(maze), new RandomMoveStrategy(random));

        boolean legal = true;
        Position last = robot.position();
        for (int i = 0; i < 5000; i++) {
            robot.step();
            Position now = robot.position();
            if (!maze.isWalkable(now)) {
                legal = false;
                break;
            }
            if (now.manhattan(last) > 1) {
                legal = false;
                break;
            }
            last = now;
        }
        check("机器人 5000 步内不穿墙、不瞬移", legal);
    }

    private static Position firstWalkable(Maze maze) {
        for (Cell cell : maze.allCells()) {
            if (cell.isWalkable()) {
                return cell.position();
            }
        }
        throw new IllegalStateException("迷宫中没有可通行格");
    }

    // ------------------------------------------------------------------ 5 整体仿真

    private static void testBunnyReachesExit() {
        PathFinder finder = new BfsPathFinder();
        for (long seed = 0; seed < SEEDS; seed++) {
            Maze maze = MazeGenerator.recursiveBacktracker(41, 25, seed);
            Bunny bunny = new Bunny(0, maze, maze.entrance(), new GreedyExitStrategy(finder));

            int expected = finder.findPath(maze, maze.entrance(), maze.exit()).size() - 1;
            int steps = 0;
            while (!bunny.isAtExit() && steps <= expected + 5) {
                bunny.step();
                steps++;
            }

            check("seed=" + seed + " 兔子到达出口", bunny.isAtExit());
            check("seed=" + seed + " 步数等于最短路径长度", steps == expected);
        }
    }

    // ------------------------------------------------------------------ 断言

    private static void check(String name, boolean ok) {
        if (ok) {
            passed++;
        } else {
            failed++;
            System.out.println("[FAIL] " + name);
        }
    }
}
