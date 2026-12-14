package cn.edu.whut.sept.zuul;

import java.util.List;

/**
 * “drop” 命令：把随身携带的物件丢到当前房间的地面上。
 *
 * <p>用法有两种：{@code drop <物件名>} 丢弃指定的一件；
 * {@code drop all} 丢弃背包中的全部物件。</p>
 *
 * @version 2.2
 */
public class DropCommand extends Command
{
    /** 表示“丢弃全部”的关键字。 */
    private static final String ALL = "all";

    /**
     * 构造 “drop” 命令。
     *
     * @param secondWord 要丢弃的物件名，或关键字 {@code all}；未指定时为 {@code null}
     */
    public DropCommand(String secondWord)
    {
        super(secondWord);
    }

    /**
     * 执行丢弃。
     *
     * @param game 当前游戏实例
     * @return 恒为 {@code false}，丢弃不会结束游戏
     */
    @Override
    public boolean execute(Game game)
    {
        if (!hasSecondWord()) {
            System.out.println("Drop what?");
            return false;
        }

        Player player = game.getPlayer();
        Room room = game.getCurrentRoom();
        String itemName = getSecondWord();

        if (ALL.equals(itemName)) {
            List<Item> dropped = player.removeAllItems();
            if (dropped.isEmpty()) {
                System.out.println("You are not carrying anything.");
                return false;
            }
            StringBuilder message = new StringBuilder("Dropped all items:");
            for (Item item : dropped) {
                room.addItem(item);
                message.append(' ').append(item);
            }
            System.out.println(message);
            return false;
        }

        Item item = player.findItem(itemName);
        if (item == null) {
            System.out.println("You are not carrying " + itemName + ".");
            return false;
        }

        player.removeItem(item);
        room.addItem(item);
        System.out.println("Dropped: " + item);
        return false;
    }
}
