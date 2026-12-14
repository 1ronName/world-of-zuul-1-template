package cn.edu.whut.sept.zuul;

/**
 * “look” 命令：查看当前房间的完整信息。
 *
 * <p>输出内容包括：房间描述、全部可用出口，以及地面上所有物件的名称与重量。
 * 进入房间时会自动打印房间描述，但玩家在房间里待久了之后往往记不住出口和
 * 地上有什么，{@code look} 让玩家可以随时重新查看。</p>
 *
 * @version 2.1
 */
public class LookCommand extends Command
{
    /**
     * 构造 “look” 命令。
     *
     * @param secondWord 用户可能附加的第二个单词，本命令忽略
     */
    public LookCommand(String secondWord)
    {
        super(secondWord);
    }

    /**
     * 输出当前房间的描述、出口与物件清单。
     *
     * @param game 当前游戏实例
     * @return 恒为 {@code false}，查看不会结束游戏
     */
    @Override
    public boolean execute(Game game)
    {
        Room currentRoom = game.getCurrentRoom();
        System.out.println(currentRoom.getLongDescription());
        System.out.println(currentRoom.getItemsString());
        return false;
    }
}
