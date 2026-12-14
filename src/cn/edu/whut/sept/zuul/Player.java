package cn.edu.whut.sept.zuul;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/**
 * 玩家角色。
 *
 * <p>玩家对象保存三类信息：姓名等基本信息、当前所在的房间、随身携带的物件。
 * 其中“当前所在房间”原先直接挂在 {@link Game} 上；引入玩家类之后迁到本类，
 * {@code Game} 对外的 {@code getCurrentRoom}/{@code setCurrentRoom} 改为委托，
 * 因此 {@link GoCommand}、{@link LookCommand} 等无需任何改动。</p>
 *
 * <p>玩家可以携带任意数量的物件，但随身物件的总重量不得超过
 * {@link #maxWeight}。是否可以再拾取一件物品由 {@link #canCarry(Item)} 判断，
 * 实际的拒绝提示由 {@link TakeCommand} 给出。</p>
 *
 * @version 2.2
 */
public class Player
{
    /** 玩家姓名。 */
    private final String name;

    /** 玩家当前所在的房间。 */
    private Room currentRoom;

    /** 玩家随身携带的物件，按拾取顺序排列。 */
    private final List<Item> inventory;

    /** 玩家可携带物件的总重量上限。 */
    private final int maxWeight;

    /**
     * 创建一个玩家。
     *
     * @param name        玩家姓名
     * @param currentRoom 玩家初始所在的房间
     * @param maxWeight   可携带物件的总重量上限，不能为负数
     * @throws IllegalArgumentException 当 {@code maxWeight} 为负数时抛出
     */
    public Player(String name, Room currentRoom, int maxWeight)
    {
        if (maxWeight < 0) {
            throw new IllegalArgumentException("maxWeight must not be negative: " + maxWeight);
        }
        this.name = name;
        this.currentRoom = currentRoom;
        this.maxWeight = maxWeight;
        this.inventory = new ArrayList<>();
    }

    /**
     * 获取玩家姓名。
     *
     * @return 玩家姓名
     */
    public String getName()
    {
        return name;
    }

    /**
     * 获取玩家当前所在的房间。
     *
     * @return 当前房间
     */
    public Room getCurrentRoom()
    {
        return currentRoom;
    }

    /**
     * 将玩家移动到指定房间。
     *
     * @param room 目标房间；调用方应保证其不为 {@code null}
     */
    public void setCurrentRoom(Room room)
    {
        this.currentRoom = room;
    }

    /**
     * 获取玩家可携带物件的总重量上限。
     *
     * @return 重量上限
     */
    public int getMaxWeight()
    {
        return maxWeight;
    }

    /**
     * 获取玩家随身携带的全部物件的只读列表。
     *
     * @return 按拾取顺序排列的物件列表
     */
    public List<Item> getInventory()
    {
        return Collections.unmodifiableList(inventory);
    }

    /**
     * 计算玩家随身物件的总重量。
     *
     * @return 所有随身物件重量之和；背包为空时返回 0
     */
    public int getTotalWeight()
    {
        int total = 0;
        for (Item item : inventory) {
            total += item.getWeight();
        }
        return total;
    }

    /**
     * 计算玩家还能再携带的重量。
     *
     * @return 重量上限减去当前负重
     */
    public int getRemainingCapacity()
    {
        return maxWeight - getTotalWeight();
    }

    /**
     * 判断玩家能否再携带指定物件。
     *
     * @param item 待携带的物件
     * @return 当前负重加上该物件重量不超过上限时返回 {@code true}
     */
    public boolean canCarry(Item item)
    {
        return getTotalWeight() + item.getWeight() <= maxWeight;
    }

    /**
     * 将一个物件放入背包。
     *
     * <p>本方法不检查重量上限，调用方应先通过 {@link #canCarry(Item)} 判断。</p>
     *
     * @param item 要放入背包的物件
     */
    public void addItem(Item item)
    {
        inventory.add(item);
    }

    /**
     * 按名称查找背包中的物件。
     *
     * <p>存在多个同名物件时返回最先放入的那一个。</p>
     *
     * @param name 物件名称
     * @return 找到的物件；背包中没有该名称的物件时返回 {@code null}
     */
    public Item findItem(String name)
    {
        for (Item item : inventory) {
            if (item.getName().equals(name)) {
                return item;
            }
        }
        return null;
    }

    /**
     * 从背包中移除指定物件。
     *
     * @param item 要移除的物件
     * @return 背包中确实存在该物件并成功移除时返回 {@code true}
     */
    public boolean removeItem(Item item)
    {
        return inventory.remove(item);
    }

    /**
     * 移除并返回背包中的全部物件，常用于“全部丢弃”。
     *
     * @return 原先在背包中的全部物件；背包为空时返回空列表
     */
    public List<Item> removeAllItems()
    {
        List<Item> removed = new ArrayList<>(inventory);
        inventory.clear();
        return removed;
    }
}
