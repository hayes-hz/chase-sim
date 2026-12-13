package pathfind;

import model.Maze;
import model.Position;

import java.util.List;

/**
 * 寻路算法接口：本系统的第二个多态扩展点。
 * <p>
 * 与 {@code MoveStrategy} 的分工是：<b>策略决定"要往哪个目标走"，寻路决定"怎么走到那个目标"。</b>
 * 二者正交，因此可以自由组合：同一个「追捕策略」既能用 BFS 实现，也能换成 A* 实现。
 * <p>
 * 第 3 周会在本接口下补充 A* 实现，用于和 BFS 做扩展节点数的对比实验。
 */
public interface PathFinder {

    /**
     * 求从起点到终点的最短路径。
     *
     * @return 路径列表，<b>包含起点与终点</b>；起终点相同则返回单元素列表；
     * 不可达时返回空列表
     */
    List<Position> findPath(Maze maze, Position start, Position goal);
}
