package cn.edu.whut.sept.zuul;

import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * {@link Player} 的单元测试：初始状态、负重判断、背包增删与全部丢弃。
 */
class PlayerTest
{
    private final Room start = new Room("start");

    @Test
    void shouldCreatePlayerWithGivenState()
    {
        Player player = new Player("Alice", start, 10);

        assertEquals("Alice", player.getName());
        assertSame(start, player.getCurrentRoom());
        assertEquals(10, player.getMaxWeight());
        assertEquals(0, player.getTotalWeight());
        assertEquals(10, player.getRemainingCapacity());
        assertTrue(player.getInventory().isEmpty());
    }

    @Test
    void shouldRejectNegativeMaxWeight()
    {
        assertThrows(IllegalArgumentException.class,
                () -> new Player("Bob", start, -1));
    }

    @Test
    void shouldMoveToAnotherRoom()
    {
        Player player = new Player("Alice", start, 10);
        Room other = new Room("other");

        player.setCurrentRoom(other);

        assertSame(other, player.getCurrentRoom());
    }

    @Test
    void canCarryShouldRespectWeightLimit()
    {
        Player player = new Player("Alice", start, 5);

        assertTrue(player.canCarry(new Item("laptop", "a lab laptop", 3)));
        assertTrue(player.canCarry(new Item("brick", "a brick", 5)));   // 恰好等于上限
        assertFalse(player.canCarry(new Item("desk", "a desk", 6)));
    }

    @Test
    void canCarryShouldAccountForItemsAlreadyCarried()
    {
        Player player = new Player("Alice", start, 5);
        player.addItem(new Item("laptop", "a lab laptop", 3));

        assertTrue(player.canCarry(new Item("apple", "a red apple", 2)));
        assertFalse(player.canCarry(new Item("mug", "a mug", 3)));
        assertEquals(2, player.getRemainingCapacity());
    }

    @Test
    void shouldAddFindAndRemoveItems()
    {
        Player player = new Player("Alice", start, 5);
        Item apple = new Item("apple", "a red apple", 1);
        player.addItem(apple);

        assertSame(apple, player.findItem("apple"));
        assertNull(player.findItem("pear"));

        assertTrue(player.removeItem(apple));
        assertNull(player.findItem("apple"));
        assertEquals(0, player.getTotalWeight());
    }

    @Test
    void removeAllItemsShouldReturnAndClearInventory()
    {
        Player player = new Player("Alice", start, 5);
        player.addItem(new Item("apple", "a red apple", 1));
        player.addItem(new Item("laptop", "a lab laptop", 3));

        List<Item> removed = player.removeAllItems();

        assertEquals(2, removed.size());
        assertTrue(player.getInventory().isEmpty());
        assertEquals(0, player.getTotalWeight());
    }

    @Test
    void getInventoryShouldBeUnmodifiable()
    {
        Player player = new Player("Alice", start, 5);

        assertThrows(UnsupportedOperationException.class,
                () -> player.getInventory().add(new Item("x", "x", 1)));
    }
}
