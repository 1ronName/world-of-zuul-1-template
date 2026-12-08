package cn.edu.whut.sept.zuul;

/**
 * 用户命令的抽象基类（命令模式中的 Command 角色）。
 *
 * <p>每一条游戏内命令都对应本类的一个子类，子类在 {@link #execute(Game)} 中
 * 实现自己的行为。这样 {@link Game} 的主循环只需调用 {@code execute}，
 * 无需再用一长串 {@code if-else} 判断命令词：新增命令时只需新增一个子类，
 * 并在 {@link CommandFactory} 中登记一行，现有代码无需任何修改
 * （符合开闭原则）。</p>
 *
 * <p>本类只保留所有命令共有的“第二个单词”数据，例如 “go east” 中的 “east”、
 * “take sword” 中的 “sword”。</p>
 *
 * @version 2.0
 * @see CommandFactory
 */
public abstract class Command
{
    /** 命令的第二个单词；没有第二个单词时为 {@code null}。 */
    private final String secondWord;

    /**
     * 构造一条命令。
     *
     * @param secondWord 命令的第二个单词；只有单个单词的命令可为 {@code null}
     */
    protected Command(String secondWord)
    {
        this.secondWord = secondWord;
    }

    /**
     * 获取命令的第二个单词。
     *
     * @return 第二个单词；用户未输入时返回 {@code null}
     */
    public String getSecondWord()
    {
        return secondWord;
    }

    /**
     * 判断命令是否带有第二个单词。
     *
     * @return 第二个单词不为 {@code null} 时返回 {@code true}
     */
    public boolean hasSecondWord()
    {
        return secondWord != null;
    }

    /**
     * 执行命令。
     *
     * @param game 命令作用的游戏实例，命令通过它读写当前玩家所在地点等信息
     * @return 若本条命令要求结束游戏则返回 {@code true}，否则返回 {@code false}
     */
    public abstract boolean execute(Game game);
}
