package cn.edu.whut.sept.zuul;

/**
 * “help” 命令：输出游戏帮助信息与全部可用命令词。
 *
 * <p>命令词列表直接来自 {@link CommandFactory#allCommandWords()}，
 * 因此新增命令后无需再单独维护一份帮助文本，展示内容与生效命令天然一致。</p>
 *
 * @version 2.0
 */
public class HelpCommand extends Command
{
    /**
     * 构造 “help” 命令。
     *
     * @param secondWord 用户可能附加的第二个单词，本命令忽略
     */
    public HelpCommand(String secondWord)
    {
        super(secondWord);
    }

    /**
     * 输出帮助文本与命令词列表。
     *
     * @param game 当前游戏实例，本命令不使用
     * @return 恒为 {@code false}，不结束游戏
     */
    @Override
    public boolean execute(Game game)
    {
        System.out.println("You are lost. You are alone. You wander");
        System.out.println("around at the university.");
        System.out.println();
        System.out.println("Your command words are:");
        System.out.println(String.join("  ", CommandFactory.allCommandWords()));
        return false;
    }
}
