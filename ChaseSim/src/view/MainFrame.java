package view;

import model.Agent;
import model.Bunny;
import model.Cell;
import model.Maze;
import model.MazeGenerator;
import model.Position;
import model.Robot;
import pathfind.BfsPathFinder;
import pathfind.PathFinder;
import strategy.GreedyExitStrategy;
import strategy.RandomMoveStrategy;

import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JSeparator;
import javax.swing.JSpinner;
import javax.swing.SpinnerNumberModel;
import javax.swing.Timer;
import java.awt.BorderLayout;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Random;

/**
 * 主窗口：负责装配模型、策略与视图，并驱动整场仿真。
 * <p>
 * <b>本阶段的驱动方式：</b>用一个 Swing {@link Timer} 每 60 毫秒调用一次
 * {@link #tick()}，在其中依次让每个智能体走一步。这是单线程版本，
 * 目的是先把「生成迷宫 → 渲染 → 移动」这条主链路跑通。
 * 第 2 周会把 {@code tick()} 内部替换为「唤醒全部智能体线程 → CyclicBarrier 齐步 → 渲染一帧」，
 * 界面层代码基本不需要改动，这也是把驱动逻辑集中在一处的好处。
 * <p>
 * 状态归属说明：本类只持有「运行控制」相关的状态（是否结束、已跑多少步），
 * 迷宫与智能体的所有状态都在 model 包中，视图只做渲染，不参与计算。
 */
public class MainFrame extends JFrame {

    private static final int MAZE_WIDTH = 41;
    private static final int MAZE_HEIGHT = 25;
    private static final int TICK_DELAY_MS = 60;
    private static final int MIN_ROBOT_DISTANCE = 5;

    private static final String GENERATOR_BACKTRACKER = "递归回溯（完美迷宫）";
    private static final String GENERATOR_PRIM = "随机 Prim";

    private final MazePanel mazePanel = new MazePanel();
    private final JLabel messageLabel = new JLabel();
    private final JLabel statsLabel = new JLabel();
    private final JButton runButton = new JButton("开始");
    private final JButton stepButton = new JButton("单步");
    private final JButton rebuildButton = new JButton("重新生成");
    private final JComboBox<String> generatorBox =
            new JComboBox<>(new String[]{GENERATOR_BACKTRACKER, GENERATOR_PRIM});
    private final JSpinner robotSpinner = new JSpinner(new SpinnerNumberModel(3, 1, 8, 1));

    private final PathFinder pathFinder = new BfsPathFinder();
    private final Random random = new Random();
    private final Timer timer;

    private Maze maze;
    private List<Agent> agents = Collections.emptyList();
    private final List<Robot> robots = new ArrayList<>();
    private Bunny bunny;

    private long seed;
    private long tickCount;
    private boolean settled;

    public MainFrame() {
        super("多线程智能体追捕仿真系统");
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setLayout(new BorderLayout());
        getContentPane().setBackground(UITheme.BACKGROUND);
        setSize(1040, 700);
        setMinimumSize(new Dimension(760, 500));
        setLocationRelativeTo(null);

        timer = new Timer(TICK_DELAY_MS, e -> tick());
        timer.setCoalesce(true);

        add(buildToolBar(), BorderLayout.NORTH);
        add(mazePanel, BorderLayout.CENTER);
        add(buildStatusBar(), BorderLayout.SOUTH);

        rebuild();
    }

    // ------------------------------------------------------------------ 界面装配

    private JPanel buildToolBar() {
        JPanel bar = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 8));
        bar.setBackground(UITheme.PANEL_BG);
        bar.setBorder(BorderFactory.createMatteBorder(0, 0, 1, 0, UITheme.BORDER));

        runButton.setPreferredSize(new Dimension(84, 28));
        runButton.addActionListener(e -> toggleRun());
        stepButton.setPreferredSize(new Dimension(84, 28));
        stepButton.addActionListener(e -> stepOnce());
        rebuildButton.setPreferredSize(new Dimension(100, 28));
        rebuildButton.addActionListener(e -> rebuild());

        generatorBox.setPreferredSize(new Dimension(180, 28));
        generatorBox.addActionListener(e -> rebuild());

        robotSpinner.setPreferredSize(new Dimension(60, 28));
        robotSpinner.addChangeListener(e -> rebuild());

        JLabel legend = new JLabel("橙点 = 兔子      彩点 = 机器人      绿格 = 出口");
        legend.setForeground(UITheme.TEXT_LIGHT);

        bar.add(runButton);
        bar.add(stepButton);
        bar.add(rebuildButton);
        bar.add(verticalSeparator());
        bar.add(new JLabel("生成算法"));
        bar.add(generatorBox);
        bar.add(new JLabel("机器人数量"));
        bar.add(robotSpinner);
        bar.add(verticalSeparator());
        bar.add(legend);
        return bar;
    }

    private JPanel buildStatusBar() {
        JPanel bar = new JPanel(new BorderLayout());
        bar.setBackground(UITheme.PANEL_BG);
        bar.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createMatteBorder(1, 0, 0, 0, UITheme.BORDER),
                BorderFactory.createEmptyBorder(6, 12, 6, 12)));
        messageLabel.setForeground(UITheme.TEXT);
        statsLabel.setForeground(UITheme.TEXT_LIGHT);
        bar.add(messageLabel, BorderLayout.WEST);
        bar.add(statsLabel, BorderLayout.EAST);
        return bar;
    }

    private JSeparator verticalSeparator() {
        JSeparator separator = new JSeparator(JSeparator.VERTICAL);
        separator.setPreferredSize(new Dimension(1, 22));
        return separator;
    }

    // ------------------------------------------------------------------ 对局装配

    /**
     * 重新生成迷宫与全部智能体。
     * <p>
     * 每次都用一个新的随机种子，因此「重新生成」得到的是全新对局；
     * 而迷宫生成、机器人出生点、机器人随机策略<b>共用由该种子派生的随机源</b>，
     * 保证同一 seed 下整场对局可完整复现——这是后续做对比实验的前提。
     */
    private void rebuild() {
        timer.stop();
        runButton.setText("开始");
        settled = false;
        tickCount = 0;

        seed = random.nextLong();
        maze = generateMaze();
        Random simRandom = new Random(seed * 31 + 7);

        robots.clear();
        List<Position> starts = pickRobotStarts(robotCount(), simRandom);
        for (int i = 0; i < starts.size(); i++) {
            robots.add(new Robot(i + 1, maze, starts.get(i), new RandomMoveStrategy(simRandom)));
        }
        bunny = new Bunny(0, maze, maze.entrance(), new GreedyExitStrategy(pathFinder));

        List<Agent> all = new ArrayList<>(robots);
        all.add(bunny);
        agents = all;

        mazePanel.setMaze(maze);
        mazePanel.setAgents(agents);
        messageLabel.setText("已生成 " + maze.width() + "×" + maze.height() + " 迷宫，点「开始」运行");
        updateStats();
    }

    private Maze generateMaze() {
        String kind = (String) generatorBox.getSelectedItem();
        if (GENERATOR_PRIM.equals(kind)) {
            return MazeGenerator.randomizedPrim(MAZE_WIDTH, MAZE_HEIGHT, seed);
        }
        return MazeGenerator.recursiveBacktracker(MAZE_WIDTH, MAZE_HEIGHT, seed);
    }

    private int robotCount() {
        return (Integer) robotSpinner.getValue();
    }

    /**
     * 挑选机器人出生点。
     * <p>
     * 优先选「距离兔子出生点至少 {@value #MIN_ROBOT_DISTANCE} 格」的可通行格，
     * 避免一开局就有机器人贴着兔子，让追捕过程更有观赏性；
     * 候选不足时再从剩余可通行格中补齐。
     */
    private List<Position> pickRobotStarts(int count, Random simRandom) {
        List<Position> distant = new ArrayList<>();
        List<Position> fallback = new ArrayList<>();

        for (Cell cell : maze.allCells()) {
            if (!cell.isWalkable()) {
                continue;
            }
            Position position = cell.position();
            if (position.equals(maze.entrance()) || position.equals(maze.exit())) {
                continue;
            }
            fallback.add(position);
            if (position.manhattan(maze.entrance()) >= MIN_ROBOT_DISTANCE) {
                distant.add(position);
            }
        }

        Collections.shuffle(distant, simRandom);
        Collections.shuffle(fallback, simRandom);

        List<Position> chosen = new ArrayList<>(distant);
        for (Position position : fallback) {
            if (chosen.size() >= count) {
                break;
            }
            if (!chosen.contains(position)) {
                chosen.add(position);
            }
        }
        while (chosen.size() > count) {
            chosen.remove(chosen.size() - 1);
        }
        return chosen;
    }

    // ------------------------------------------------------------------ 运行控制

    private void toggleRun() {
        if (settled) {
            rebuild();
            timer.start();
            runButton.setText("暂停");
            return;
        }
        if (timer.isRunning()) {
            timer.stop();
            runButton.setText("开始");
        } else {
            timer.start();
            runButton.setText("暂停");
        }
    }

    private void stepOnce() {
        if (settled) {
            return;
        }
        if (timer.isRunning()) {
            timer.stop();
            runButton.setText("开始");
        }
        tick();
    }

    /** 推进一个仿真步：所有智能体各走一步，然后判定胜负并重绘 */
    private void tick() {
        if (settled) {
            return;
        }
        tickCount++;
        for (Agent agent : agents) {
            agent.step();
        }
        settleIfFinished();
        mazePanel.repaint();
        updateStats();
    }

    private void settleIfFinished() {
        if (bunny.isAtExit()) {
            finish("兔子到达出口，成功逃脱！");
            return;
        }
        for (Robot robot : robots) {
            if (robot.position().equals(bunny.position())) {
                finish(robot.name() + " 在第 " + tickCount + " 步抓住了兔子！");
                return;
            }
        }
    }

    private void finish(String message) {
        settled = true;
        timer.stop();
        runButton.setText("开始");
        messageLabel.setText(message);
    }

    private void updateStats() {
        statsLabel.setText("步数 " + tickCount
                + "     迷宫 " + maze.width() + "×" + maze.height()
                + "     机器人 " + robots.size()
                + "     种子 " + seed);
    }
}
