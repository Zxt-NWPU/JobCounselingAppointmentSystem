
/**
 * 系统主启动类
 * @author 你的名字
 * @version 1.0
 * @since 2024-11-22
 */
public class Main {
    /**
     * 程序入口方法
     * @param args 命令行参数
     */
    public static void main(String[] args) {
        // 设置系统外观为操作系统原生风格
        try {
            javax.swing.UIManager.setLookAndFeel(
                    javax.swing.UIManager.getSystemLookAndFeelClassName());
            System.out.println("系统外观设置成功");
        } catch (Exception e) {
            System.err.println("系统外观设置失败: " + e.getMessage());
        }

        // 在事件调度线程中启动图形界面，确保线程安全
        java.awt.EventQueue.invokeLater(() -> {
            System.out.println("正在启动图形界面...");
            new MainGUI().setVisible(true);
            System.out.println("图形界面启动完成");
        });
    }
}