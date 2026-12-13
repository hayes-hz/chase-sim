package view;

import javax.swing.UIManager;
import javax.swing.plaf.FontUIResource;
import java.awt.Color;
import java.awt.Font;

/**
 * 界面主题工具类：集中定义配色、字体与外观设置，保证全局视觉风格统一。
 * <p>
 * 所有颜色只在这里定义一次，绘制代码只引用常量，避免「同一个颜色在三个文件里
 * 写成三个略微不同的值」这类常见问题。
 */
public final class UITheme {

    /** 背景与面板 */
    public static final Color BACKGROUND = new Color(245, 245, 250);
    public static final Color PANEL_BG = Color.WHITE;
    public static final Color TEXT = new Color(52, 73, 94);
    public static final Color TEXT_LIGHT = new Color(127, 140, 141);
    public static final Color BORDER = new Color(222, 226, 233);

    /** 迷宫配色 */
    public static final Color WALL = new Color(44, 62, 80);
    public static final Color PATH = new Color(250, 250, 252);
    public static final Color EXIT = new Color(46, 204, 113);
    public static final Color EXIT_DARK = new Color(39, 174, 96);
    public static final Color ENTRANCE = new Color(189, 195, 199);

    /** 兔子用暖色，机器人用冷色系调色板，两者在深色墙体上对比明显 */
    public static final Color BUNNY = new Color(230, 126, 34);

    private static final Color[] ROBOT_PALETTE = {
            new Color(52, 152, 219),
            new Color(155, 89, 182),
            new Color(26, 188, 156),
            new Color(241, 196, 15),
            new Color(214, 108, 140),
            new Color(41, 128, 185),
            new Color(142, 68, 173),
            new Color(22, 160, 133)
    };

    public static final String FONT_NAME = "微软雅黑";

    private UITheme() {
    }

    /** 应用系统外观与全局中文字体 */
    public static void install() {
        try {
            UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName());
        } catch (Exception e) {
            e.printStackTrace();
        }
        UIManager.put("Label.font", new FontUIResource(FONT_NAME, Font.PLAIN, 13));
        UIManager.put("Button.font", new FontUIResource(FONT_NAME, Font.PLAIN, 13));
        UIManager.put("ComboBox.font", new FontUIResource(FONT_NAME, Font.PLAIN, 13));
        UIManager.put("Spinner.font", new FontUIResource(FONT_NAME, Font.PLAIN, 13));
        UIManager.put("OptionPane.messageFont", new FontUIResource(FONT_NAME, Font.PLAIN, 13));
    }

    /** 按编号取机器人颜色，编号超出调色板长度时循环使用 */
    public static Color robotColor(int id) {
        return ROBOT_PALETTE[Math.floorMod(id, ROBOT_PALETTE.length)];
    }
}
