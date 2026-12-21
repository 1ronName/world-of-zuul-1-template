package cn.edu.whut.sept.zuul;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

/**
 * {@link Item} 的单元测试：构造、取值、非法重量校验与展示文本。
 */
class ItemTest
{
    @Test
    void shouldStoreNameDescriptionAndWeight()
    {
        Item item = new Item("apple", "a red apple", 2);

        assertEquals("apple", item.getName());
        assertEquals("a red apple", item.getDescription());
        assertEquals(2, item.getWeight());
    }

    @Test
    void shouldAllowZeroWeight()
    {
        Item item = new Item("feather", "a light feather", 0);

        assertEquals(0, item.getWeight());
    }

    @Test
    void shouldRejectNegativeWeight()
    {
        assertThrows(IllegalArgumentException.class,
                () -> new Item("rock", "a heavy rock", -1));
    }

    @Test
    void toStringShouldShowNameAndWeight()
    {
        assertEquals("apple(2)", new Item("apple", "a red apple", 2).toString());
    }
}
