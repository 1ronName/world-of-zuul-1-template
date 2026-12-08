package cn.edu.whut.sept.zuul;

/**
 * “quit” 命令：结束游戏。
 *
 * <p>若用户在 {@code quit} 之后还输入了其他内容（例如 {@code quit now}），
 * 则视为误输入，给出提示并继续游戏。</p>
 *
 * @version 2.0
 */
public class QuitCommand extends Command
{
    /**
     * 构造 “quit” 命令。
     *
     * @param secondWord 用户可能附加的第二个单词；不为 {@code null} 时不退出
     */
    public QuitCommand(String secondWord)
    {
        super(secondWord);
    }

    /**
     * 执行退出判断。
     *
     * @param game 当前游戏实例，本命令不使用
     * @return 不带多余参数时返回 {@code true} 表示结束游戏，否则返回 {@code false}
     */
    @Override
    public boolean execute(Game game)
    {
        if (hasSecondWord()) {
            System.out.println("Quit what?");
            return false;
        }
        return true;
    }
}
