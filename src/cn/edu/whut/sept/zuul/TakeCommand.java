package cn.edu.whut.sept.zuul;

/**
 * “take” 命令：从当前房间拾取一个物件放入背包。
 *
 * <p>用法为 {@code take <物件名>}。依次检查：是否给出了物件名、房间里是否
 * 有该物件、背包负重加上该物件后是否超过上限。任一条件不满足都给出提示，
 * 且不改变房间与背包的状态。</p>
 *
 * @version 2.2
 */
public class TakeCommand extends Command
{
    /**
     * 构造 “take” 命令。
     *
     * @param secondWord 要拾取的物件名；未指定时为 {@code null}
     */
    public TakeCommand(String secondWord)
    {
        super(secondWord);
    }

    /**
     * 执行拾取。
     *
     * @param game 当前游戏实例
     * @return 恒为 {@code false}，拾取不会结束游戏
     */
    @Override
    public boolean execute(Game game)
    {
        if (!hasSecondWord()) {
            System.out.println("Take what?");
            return false;
        }

        String itemName = getSecondWord();
        Room room = game.getCurrentRoom();
        Player player = game.getPlayer();

        Item item = room.findItem(itemName);
        if (item == null) {
            System.out.println("There is no " + itemName + " here.");
            return false;
        }

        if (!player.canCarry(item)) {
            System.out.println("You cannot carry " + itemName + ": it weighs " + item.getWeight()
                    + ", but you can only carry " + player.getRemainingCapacity() + " more"
                    + " (max " + player.getMaxWeight() + ").");
            return false;
        }

        room.removeItem(item);
        player.addItem(item);
        System.out.println("Taken: " + item);
        return false;
    }
}
