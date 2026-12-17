package cn.edu.whut.sept.zuul;

/**
 * “back” 命令：回到上一个所在的房间。
 *
 * <p>每次使用回退一步；连续使用可以沿着来时的路径逐层回退，一直退回到
 * 游戏的起点。已经位于起点时再次使用，会提示无处可退。</p>
 *
 * @version 2.3
 */
public class BackCommand extends Command
{
    /**
     * 构造 “back” 命令。
     *
     * @param secondWord 用户可能附加的第二个单词，本命令忽略
     */
    public BackCommand(String secondWord)
    {
        super(secondWord);
    }

    /**
     * 执行回退：从历史栈中弹出上一个房间并移动过去。
     *
     * @param game 当前游戏实例
     * @return 恒为 {@code false}，回退不会结束游戏
     */
    @Override
    public boolean execute(Game game)
    {
        if (!game.goBack()) {
            System.out.println("You are already at the starting point. There is nowhere to go back.");
            return false;
        }
        System.out.println(game.getCurrentRoom().getLongDescription());
        return false;
    }
}
