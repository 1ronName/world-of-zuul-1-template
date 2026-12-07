package cn.edu.whut.sept.zuul;

/**
 * “World-of-Zuul”应用程序的启动入口。
 *
 * <p>该类只负责创建 {@link Game} 实例并启动其主循环，不包含任何游戏逻辑。
 * 这样把“程序如何启动”与“游戏如何运行”分开，便于日后替换启动方式
 * （例如改为图形界面入口）而不影响游戏本体。</p>
 *
 * @version 1.0
 */
public class Main {

    /**
     * 程序入口方法。
     *
     * @param args 命令行参数，当前版本未使用
     */
    public static void main(String[] args) {
        Game game = new Game();
        game.play();
    }
}
