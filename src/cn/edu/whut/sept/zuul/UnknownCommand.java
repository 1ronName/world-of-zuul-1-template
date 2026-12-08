package cn.edu.whut.sept.zuul;

/**
 * 无法识别的命令。
 *
 * <p>当用户输入的第一个单词不在 {@link CommandFactory} 的登记表中时，
 * 工厂返回本对象，由它向玩家输出提示。这样“未知命令”也被当成一条正常命令
 * 处理，{@link Game} 的主循环无需再保留专门的判断分支。</p>
 *
 * @version 2.0
 */
public class UnknownCommand extends Command
{
    /**
     * 构造一条无法识别的命令。
     *
     * @param secondWord 用户输入中可能存在的第二个单词，保留以便将来提示
     */
    public UnknownCommand(String secondWord)
    {
        super(secondWord);
    }

    /**
     * 输出无法识别的提示，游戏继续。
     *
     * @param game 当前游戏实例，本命令不使用
     * @return 恒为 {@code false}，不结束游戏
     */
    @Override
    public boolean execute(Game game)
    {
        System.out.println("I don't know what you mean...");
        return false;
    }
}
