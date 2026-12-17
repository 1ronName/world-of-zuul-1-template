package cn.edu.whut.sept.zuul;

import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Set;
import java.util.function.Function;

/**
 * 命令工厂：负责把“命令词”映射到具体的 {@link Command} 对象。
 *
 * <p>本类取代了原先的 {@code CommandWords}。原先命令词表与命令执行逻辑分居
 * 两个类，新增命令必须在两处同时修改（散弹式修改）；现在命令词的登记与
 * 命令对象的创建集中在 {@link #REGISTRY} 一张表中，<b>新增命令 = 新增一个
 * Command 子类 + 在静态块中登记一行</b>，词表与行为天然同步。</p>
 *
 * <p>登记顺序即 {@code help} 命令的展示顺序。</p>
 *
 * @version 2.0
 */
public final class CommandFactory
{
    /**
     * 命令词到命令构造器的映射。
     *
     * <p>使用 {@link LinkedHashMap} 以保证 {@code help} 输出顺序稳定。
     * 构造器用 {@code Function<String, Command>} 表示：输入第二个单词，输出命令对象。</p>
     */
    private static final Map<String, Function<String, Command>> REGISTRY = new LinkedHashMap<>();

    static {
        REGISTRY.put("go", GoCommand::new);
        REGISTRY.put("look", LookCommand::new);
        REGISTRY.put("take", TakeCommand::new);
        REGISTRY.put("drop", DropCommand::new);
        REGISTRY.put("items", ItemsCommand::new);
        REGISTRY.put("back", BackCommand::new);
        REGISTRY.put("help", HelpCommand::new);
        REGISTRY.put("quit", QuitCommand::new);
    }

    /**
     * 工具类，禁止实例化。
     */
    private CommandFactory()
    {
        // 仅提供静态方法
    }

    /**
     * 根据命令词创建对应的命令对象。
     *
     * @param commandWord 命令词，例如 “go”；为 {@code null} 或未登记时视为无法识别
     * @param secondWord  命令的第二个单词，可以为 {@code null}
     * @return 对应的命令对象；命令词无法识别时返回 {@link UnknownCommand}
     */
    public static Command create(String commandWord, String secondWord)
    {
        Function<String, Command> creator = (commandWord == null) ? null : REGISTRY.get(commandWord);
        if (creator == null) {
            return new UnknownCommand(secondWord);
        }
        return creator.apply(secondWord);
    }

    /**
     * 判断给定单词是否为已登记的命令词。
     *
     * @param word 待检查的单词，可以为 {@code null}
     * @return 已登记时返回 {@code true}
     */
    public static boolean isCommand(String word)
    {
        return word != null && REGISTRY.containsKey(word);
    }

    /**
     * 获取全部已登记的命令词，按登记顺序排列。
     *
     * @return 只读的命令词集合
     */
    public static Set<String> allCommandWords()
    {
        return Collections.unmodifiableSet(REGISTRY.keySet());
    }
}
