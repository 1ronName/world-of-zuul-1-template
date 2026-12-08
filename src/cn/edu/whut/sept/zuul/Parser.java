package cn.edu.whut.sept.zuul;

import java.util.Scanner;

/**
 * 命令解析器。
 *
 * <p>本类从标准输入读取一行文本，按空白字符切分为命令词与第二个单词，
 * 再交由 {@link CommandFactory} 创建对应的 {@link Command} 对象。
 * 解析器只负责“读懂用户输入”，不负责判断命令是否有效、也不负责执行命令——
 * 这两件事分别由工厂与命令对象承担。</p>
 *
 * <p>注意：本类直接持有 {@code System.in} 并输出 {@code ">"} 提示符，
 * 输入输出均不可从外部注入，这给单元测试带来困难，是后续改进点之一。</p>
 *
 * @version 2.0
 */
public class Parser
{
    /** 标准输入读取器，负责逐行读取用户的命令行输入。 */
    private Scanner reader;

    /**
     * 创建解析器，并初始化标准输入读取器。
     */
    public Parser()
    {
        reader = new Scanner(System.in);
    }

    /**
     * 从标准输入读取一行，并解析为一条命令。
     *
     * <p>输入按空白字符切分：第一个单词作为命令词，若还有剩余内容则取第二个单词，
     * 其余单词一律忽略。若输入为空行或首个单词无法识别，工厂会返回
     * {@link UnknownCommand}。</p>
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

        // 交给工厂创建命令；无法识别时由工厂返回 UnknownCommand
        return CommandFactory.create(word1, word2);
    }
}
