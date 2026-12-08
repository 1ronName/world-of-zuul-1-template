package cn.edu.whut.sept.zuul;

/**
 * “go” 命令：沿指定方向的出口移动到一个房间。
 *
 * <p>用法为 {@code go <方向>}，例如 {@code go east}。若未给出方向、
 * 或当前房间在该方向没有出口，则输出提示并停留在原地。</p>
 *
 * @version 2.0
 */
public class GoCommand extends Command
{
    /**
     * 构造 “go” 命令。
     *
     * @param secondWord 目标方向，例如 “east”；未指定时为 {@code null}
     */
    public GoCommand(String secondWord)
    {
        super(secondWord);
    }

    /**
     * 执行移动：校验方向、查找出口、更新玩家位置并输出新房间的描述。
     *
     * @param game 当前游戏实例
     * @return 恒为 {@code false}，移动不会结束游戏
     */
    @Override
    public boolean execute(Game game)
    {
        if (!hasSecondWord()) {
            // 用户只输入了 go，不知道要往哪走
            System.out.println("Go where?");
            return false;
        }

        String direction = getSecondWord();

        // 尝试离开当前房间
        Room nextRoom = game.getCurrentRoom().getExit(direction);

        if (nextRoom == null) {
            System.out.println("There is no door!");
        }
        else {
            game.setCurrentRoom(nextRoom);
            System.out.println(game.getCurrentRoom().getLongDescription());
        }
        return false;
    }
}
