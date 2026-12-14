package cn.edu.whut.sept.zuul;

import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Set;

/**
 * 游戏中的一个房间。
 *
 * <p>每个房间包含一段描述文本、若干以方向名为键的出口，以及地面上放置的物件。
 * 出口保存在 {@link HashMap} 中，因此方向名并不限于“东、南、西、北”，可以方便地
 * 扩展新的移动方向（例如上楼、下楼）。</p>
 *
 * <p>房间之间通过 {@link #setExit(String, Room)} 建立单向连接；若要允许
 * 双向通行，需要由 {@link Game} 在两个房间上分别设置出口。</p>
 *
 * <p>物件以列表形式保存并保留放入顺序，同一房间中可以存在多个同名物件，
 * 按名称查找时返回最先放入的那一个。</p>
 *
 * @version 2.1
 */
public class Room
{
    /** 房间的描述文本，例如 “in a lecture theater”。 */
    private String description;

    /** 方向名到相邻房间的映射；方向名区分大小写。 */
    private HashMap<String, Room> exits;

    /** 放置在房间地面上的物件列表，按放入顺序排列。 */
    private List<Item> items;

    /**
     * 创建一个房间。
     *
     * @param description 房间的描述文本，用于向玩家展示所处位置
     */
    public Room(String description)
    {
        this.description = description;
        exits = new HashMap<>();
        items = new ArrayList<>();
    }

    /**
     * 为房间添加一个出口。
     *
     * <p>若该方向已存在出口，则新设置的房间会覆盖原有出口。</p>
     *
     * @param direction 出口方向名，例如 “east”
     * @param neighbor  该方向通向的相邻房间
     */
    public void setExit(String direction, Room neighbor)
    {
        exits.put(direction, neighbor);
    }

    /**
     * 获取房间的简短描述。
     *
     * @return 创建房间时传入的描述文本
     */
    public String getShortDescription()
    {
        return description;
    }

    /**
     * 获取房间的完整描述，包含房间本身与全部可用出口。
     *
     * @return 形如 “You are in a lecture theater.&#92;nExits: west” 的文本
     */
    public String getLongDescription()
    {
        return "You are " + description + ".\n" + getExitString();
    }

    /**
     * 拼接所有出口方向名。
     *
     * <p>当前实现直接对字符串做 {@code +=} 累加，并在遍历 {@link HashMap}
     * 的键集时输出，导致出口顺序不稳定、长列表下拼接效率偏低，
     * 属于后续可改进的设计点。</p>
     *
     * @return 以 “Exits:” 开头、各方向名以单个空格分隔的文本
     */
    private String getExitString()
    {
        String returnString = "Exits:";
        Set<String> keys = exits.keySet();
        for(String exit : keys) {
            returnString += " " + exit;
        }
        return returnString;
    }

    /**
     * 查询指定方向的相邻房间。
     *
     * @param direction 出口方向名
     * @return 该方向通向的房间；该方向没有出口时返回 {@code null}
     */
    public Room getExit(String direction)
    {
        return exits.get(direction);
    }

    /**
     * 向房间地面放置一个物件。
     *
     * @param item 要放置的物件
     */
    public void addItem(Item item)
    {
        items.add(item);
    }

    /**
     * 按名称查找房间中的物件。
     *
     * <p>房间中存在多个同名物件时，返回最先放入的那一个。</p>
     *
     * @param name 物件名称
     * @return 找到的物件；房间中没有该名称的物件时返回 {@code null}
     */
    public Item findItem(String name)
    {
        for (Item item : items) {
            if (item.getName().equals(name)) {
                return item;
            }
        }
        return null;
    }

    /**
     * 从房间地面移除指定物件。
     *
     * @param item 要移除的物件
     * @return 房间中确实存在该物件并成功移除时返回 {@code true}
     */
    public boolean removeItem(Item item)
    {
        return items.remove(item);
    }

    /**
     * 获取房间中全部物件的只读列表。
     *
     * @return 按放入顺序排列的物件列表，外部无法通过它修改房间内容
     */
    public List<Item> getItems()
    {
        return Collections.unmodifiableList(items);
    }

    /**
     * 计算房间中全部物件的总重量。
     *
     * @return 所有物件重量之和；房间为空时返回 0
     */
    public int getTotalItemWeight()
    {
        int total = 0;
        for (Item item : items) {
            total += item.getWeight();
        }
        return total;
    }

    /**
     * 生成房间内物件的展示文本。
     *
     * @return 有物件时形如 “Items: apple(1) sword(5)”；没有物件时为 “There are no items here.”
     */
    public String getItemsString()
    {
        if (items.isEmpty()) {
            return "There are no items here.";
        }
        StringBuilder builder = new StringBuilder("Items:");
        for (Item item : items) {
            builder.append(' ').append(item);
        }
        return builder.toString();
    }
}
