package cn.edu.whut.sept.zuul;

import java.util.List;

/**
 * “items” 命令：查看当前房间中的物件以及玩家随身携带的物件。
 *
 * <p>输出分为两段：第一段列出房间地面上的全部物件及总重量；
 * 第二段列出玩家背包中的全部物件、总重量与负重上限。</p>
 *
 * @version 2.2
 */
public class ItemsCommand extends Command
{
    /**
     * 构造 “items” 命令。
     *
     * @param secondWord 用户可能附加的第二个单词，本命令忽略
     */
    public ItemsCommand(String secondWord)
    {
        super(secondWord);
    }

    /**
     * 输出房间物件与背包物件的清单及重量。
     *
     * @param game 当前游戏实例
     * @return 恒为 {@code false}，查看不会结束游戏
     */
    @Override
    public boolean execute(Game game)
    {
        Room room = game.getCurrentRoom();
        Player player = game.getPlayer();

        System.out.println("Items in this room:");
        printItems(room.getItems());
        System.out.println("Total weight: " + room.getTotalItemWeight());

        System.out.println("You are carrying:");
        printItems(player.getInventory());
        System.out.println("Total weight: " + player.getTotalWeight()
                + " (max " + player.getMaxWeight() + ")");
        return false;
    }

    /**
     * 逐行输出物件清单。
     *
     * @param items 待输出的物件列表
     */
    private void printItems(List<Item> items)
    {
        if (items.isEmpty()) {
            System.out.println("  (none)");
            return;
        }
        for (Item item : items) {
            System.out.println("  " + item + " - " + item.getDescription());
        }
    }
}
