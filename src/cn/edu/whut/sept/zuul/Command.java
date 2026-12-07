package cn.edu.whut.sept.zuul;

/**
 * 一条已由 {@link Parser} 解析出来的用户命令。
 *
 * <p>本类是**值对象**：只保存“用户想做什么”的数据，不包含任何执行逻辑。
 * 解析器把用户输入的一行文本切分为最多两个单词后构造本对象，
 * 再由 {@link Game} 读取命令词与第二个单词决定实际执行的动作。</p>
 *
 * <p>之所以不让本类直接执行命令，是为了把“解析输入”和“执行行为”两件事分开：
 * 解析器无需知道每种命令如何实现，游戏主类也不必关心输入是如何被切分的。</p>
 *
 * @version 1.0
 */
public class Command
{
    /** 命令词，即用户输入的第一个单词；为 {@code null} 表示该命令无法识别。 */
    private String commandWord;

    /** 命令的第二个单词，例如 “go east” 中的 “east”；没有第二个单词时为 {@code null}。 */
    private String secondWord;

    /**
     * 构造一条命令。
     *
     * @param firstWord  命令词；用户输入无法识别任何有效命令时传 {@code null}
     * @param secondWord 命令的第二个单词；用户只输入了一个单词时传 {@code null}
     */
    public Command(String firstWord, String secondWord)
    {
        commandWord = firstWord;
        this.secondWord = secondWord;
    }

    /**
     * 获取命令词。
     *
     * @return 命令词；命令无法识别时返回 {@code null}
     */
    public String getCommandWord()
    {
        return commandWord;
    }

    /**
     * 获取命令的第二个单词。
     *
     * @return 第二个单词；用户未输入第二个单词时返回 {@code null}
     */
    public String getSecondWord()
    {
        return secondWord;
    }

    /**
     * 判断本条命令是否无法被识别。
     *
     * @return 命令词为 {@code null}（即解析时未能匹配任何有效命令）时返回 {@code true}
     */
    public boolean isUnknown()
    {
        return (commandWord == null);
    }

    /**
     * 判断本条命令是否带有第二个单词。
     *
     * @return 第二个单词不为 {@code null} 时返回 {@code true}
     */
    public boolean hasSecondWord()
    {
        return (secondWord != null);
    }
}
