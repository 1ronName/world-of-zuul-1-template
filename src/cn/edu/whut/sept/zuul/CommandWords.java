package cn.edu.whut.sept.zuul;

/**
 * 维护游戏中全部有效命令词。
 *
 * <p>{@link Parser} 借助本类判断用户输入的第一个单词是否是一条合法命令，
 * {@code help} 命令则通过 {@link #showAll()} 把命令列表展示给玩家。
 * 新增命令时，必须同时修改本类的词表与 {@link Game} 中的分派逻辑——
 * 这种“一处新增、两处修改”的散弹式修改，是本类被 {@code CommandFactory}
 * 取代的原因，相关改进见 REPORT.md。</p>
 *
 * @version 1.0
 */
public class CommandWords
{
    /** 全部有效命令词。新增命令时需要在此数组中补充对应的单词。 */
    private static final String[] validCommands = {
            "go", "quit", "help"
    };

    /**
     * 构造命令词表。当前实现不需要初始化任何实例状态。
     */
    public CommandWords()
    {
        // nothing to do at the moment...
    }

    /**
     * 判断给定单词是否为有效命令词。
     *
     * @param aString 待检查的单词，可以为 {@code null}
     * @return 是有效命令词时返回 {@code true}；为 {@code null} 或未登记时返回 {@code false}
     */
    public boolean isCommand(String aString)
    {
        // 逐个比对词表；aString 为 null 时 equals 返回 false，不会抛空指针
        for(int i = 0; i < validCommands.length; i++) {
            if(validCommands[i].equals(aString))
                return true;
        }
        return false;
    }

    /**
     * 将所有有效命令词输出到标准输出，词与词之间以两个空格分隔，末尾换行。
     */
    public void showAll()
    {
        for(String command: validCommands) {
            System.out.print(command + "  ");
        }
        System.out.println();
    }
}
