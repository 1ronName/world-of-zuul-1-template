package cn.edu.whut.sept.zuul;

import java.util.Scanner;

/**
 * 命令解析器。
 *
 * <p>本类从标准输入读取一行文本，按空白字符切分为命令词与第二个单词，
 * 再结合 {@link CommandWords} 中的词表生成 {@link Command} 对象。
 * 解析器只负责“读懂用户输入”，不负责执行命令：一条命令是否合法由词表判定，
 * 命令的具体行为由 {@link Game} 决定。</p>
 *
 * <p>注意：本类直接持有 {@code System.in} 并输出 {@code ">"} 提示符，
 * 输入输出均不可从外部注入，这给单元测试带来困难，是后续改进点之一。</p>
 *
 * @version 1.0
 */
public class Parser
{
    /** 有效命令词表，用于校验用户输入的第一个单词。 */
    private CommandWords commands;

    /** 标准输入读取器，负责逐行读取用户的命令行输入。 */
    private Scanner reader;

    /**
     * 创建解析器，并初始化命令词表与标准输入读取器。
     */
    public Parser()
    {
        commands = new CommandWords();
        reader = new Scanner(System.in);
    }

    /**
     * 从标准输入读取一行，并解析为一条命令。
     *
     * <p>输入按空白字符切分：第一个单词作为命令词，若还有剩余内容则取第二个单词，
     * 其余单词一律忽略。若第一个单词不在有效命令词表中，则返回一条
     * {@link Command#isUnknown() 无法识别} 的命令；若输入为空行，同样返回无法识别的命令。</p>
     *
     * @return 解析得到的命令对象，永不为 {@code null}
     */
    public Command getCommand()
    {
        String inputLine;
        String word1 = null;
        String word2 = null;

        // 输出提示符，等待用户输入一整行
        System.out.print("> ");

        inputLine = reader.nextLine();

        // 用一个临时扫描器把整行切分为单词
        Scanner tokenizer = new Scanner(inputLine);
        if(tokenizer.hasNext()) {
            word1 = tokenizer.next();
            if(tokenizer.hasNext()) {
                word2 = tokenizer.next();
            }
        }

        // 依据词表判断第一个单词是否合法，据此构造可识别或不可识别的命令
        if(commands.isCommand(word1)) {
            return new Command(word1, word2);
        }
        else {
            return new Command(null, word2);
        }
    }

    /**
     * 输出全部有效命令词，供 {@code help} 命令使用。
     */
    public void showCommands()
    {
        commands.showAll();
    }
}
