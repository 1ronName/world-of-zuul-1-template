package cn.edu.whut.sept.zuul;

/**
 * 游戏中的物件。
 *
 * <p>物件可以放在房间里，也可以被玩家随身携带。每个物件有一个名称
 * （用于在命令中指定它，例如 {@code take apple}）、一段描述文本和一个重量值。
 * 重量既是计算房间物件总重量的依据，也是限制玩家携带量的依据。</p>
 *
 * <p>本类是不可变的：物件创建后，其名称、描述与重量都不再改变。
 * 这样同一个物件对象可以在房间与玩家背包之间移动时保持身份稳定。</p>
 *
 * @version 2.1
 */
public class Item
{
    /** 物件的名称，用作命令中指定物件的标识，例如 “apple”。应不含空白字符。 */
    private final String name;

    /** 物件的描述文本，用于向玩家展示。 */
    private final String description;

    /** 物件的重量，非负整数。 */
    private final int weight;

    /**
     * 创建一个物件。
     *
     * @param name        物件名称，用于在命令中引用
     * @param description 物件描述文本
     * @param weight      物件重量，不能为负数
     * @throws IllegalArgumentException 当 {@code weight} 为负数时抛出
     */
    public Item(String name, String description, int weight)
    {
        if (weight < 0) {
            throw new IllegalArgumentException("weight must not be negative: " + weight);
        }
        this.name = name;
        this.description = description;
        this.weight = weight;
    }

    /**
     * 获取物件名称。
     *
     * @return 物件名称
     */
    public String getName()
    {
        return name;
    }

    /**
     * 获取物件描述。
     *
     * @return 物件描述文本
     */
    public String getDescription()
    {
        return description;
    }

    /**
     * 获取物件重量。
     *
     * @return 物件重量
     */
    public int getWeight()
    {
        return weight;
    }

    /**
     * 返回便于在列表中展示的简短文本，形如 “apple(1)”，括号内为重量。
     *
     * @return 形如 “名称(重量)” 的字符串
     */
    @Override
    public String toString()
    {
        return name + "(" + weight + ")";
    }
}
