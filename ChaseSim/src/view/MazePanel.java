package view;

import model.Agent;
import model.Bunny;
import model.Cell;
import model.CellType;
import model.Maze;
import model.Position;

import javax.swing.JPanel;
import java.awt.BasicStroke;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import java.util.Collections;
import java.util.List;

/**
 * 迷宫绘制面板。
 * <p>
 * 只负责「把模型画出来」，不持有任何仿真状态；每次刷新都从 {@link Maze} 与
 * 智能体列表读取当前状态重绘，因此天然支持暂停、单步与回放。
 * <p>
 * 布局策略：格子边长按面板尺寸与迷宫规模自适应取整，并把整张迷宫居中，
 * 这样窗口拉伸时迷宫不会变形，也不会出现半像素导致的模糊。
 */
public class MazePanel extends JPanel {

    /** 迷宫四周留白 */
    private static final int MARGIN = 16;

    private Maze maze;
    private List<Agent> agents = Collections.emptyList();

    private int cellSize = 1;
    private int originX;
    private int originY;

    public MazePanel() {
        setBackground(UITheme.BACKGROUND);
        setPreferredSize(new Dimension(920, 560));
    }

    public void setMaze(Maze maze) {
        this.maze = maze;
        repaint();
    }

    public void setAgents(List<Agent> agents) {
        this.agents = agents;
        repaint();
    }

    @Override
    protected void paintComponent(Graphics g) {
        super.paintComponent(g);
        if (maze == null) {
            return;
        }
        Graphics2D g2 = (Graphics2D) g.create();
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        g2.setRenderingHint(RenderingHints.KEY_STROKE_CONTROL, RenderingHints.VALUE_STROKE_PURE);

        computeLayout();
        drawCells(g2);
        drawEntrance(g2);
        drawExit(g2);
        drawAgents(g2);

        g2.dispose();
    }

    /** 计算格子边长与居中偏移 */
    private void computeLayout() {
        int availableWidth = Math.max(1, getWidth() - MARGIN * 2);
        int availableHeight = Math.max(1, getHeight() - MARGIN * 2);
        cellSize = Math.max(2, Math.min(availableWidth / maze.width(), availableHeight / maze.height()));
        originX = (getWidth() - cellSize * maze.width()) / 2;
        originY = (getHeight() - cellSize * maze.height()) / 2;
    }

    private void drawCells(Graphics2D g2) {
        int size = cellSize;
        for (Cell cell : maze.allCells()) {
            int px = originX + cell.x() * size;
            int py = originY + cell.y() * size;
            g2.setColor(cell.type() == CellType.WALL ? UITheme.WALL : UITheme.PATH);
            g2.fillRect(px, py, size, size);
        }
    }

    private void drawEntrance(Graphics2D g2) {
        Position entrance = maze.entrance();
        if (entrance == null) {
            return;
        }
        int px = originX + entrance.x() * cellSize;
        int py = originY + entrance.y() * cellSize;
        g2.setColor(UITheme.ENTRANCE);
        g2.setStroke(new BasicStroke(1f));
        g2.drawRect(px + 1, py + 1, cellSize - 2, cellSize - 2);
    }

    private void drawExit(Graphics2D g2) {
        Position exit = maze.exit();
        if (exit == null) {
            return;
        }
        int px = originX + exit.x() * cellSize;
        int py = originY + exit.y() * cellSize;
        g2.setColor(UITheme.EXIT);
        g2.fillRect(px, py, cellSize, cellSize);
        g2.setColor(UITheme.EXIT_DARK);
        g2.setStroke(new BasicStroke(1f));
        g2.drawRect(px, py, cellSize - 1, cellSize - 1);
    }

    private void drawAgents(Graphics2D g2) {
        // 兔子放在最后画，保证它不被机器人遮挡
        for (Agent agent : agents) {
            if (agent instanceof Bunny) {
                continue;
            }
            drawAgent(g2, agent, UITheme.robotColor(agent.id()), 0.32);
        }
        for (Agent agent : agents) {
            if (agent instanceof Bunny) {
                drawAgent(g2, agent, UITheme.BUNNY, 0.40);
            }
        }
    }

    private void drawAgent(Graphics2D g2, Agent agent, Color fill, double ratio) {
        Position position = agent.position();
        int centerX = originX + position.x() * cellSize + cellSize / 2;
        int centerY = originY + position.y() * cellSize + cellSize / 2;
        int radius = Math.max(3, (int) Math.round(cellSize * ratio));

        g2.setColor(fill);
        g2.fillOval(centerX - radius, centerY - radius, radius * 2, radius * 2);
        g2.setColor(Color.WHITE);
        g2.setStroke(new BasicStroke(Math.max(1f, cellSize * 0.08f)));
        g2.drawOval(centerX - radius, centerY - radius, radius * 2, radius * 2);
    }
}
