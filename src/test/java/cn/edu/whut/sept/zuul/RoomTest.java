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
 * {@link Room} 的单元测试：出口、物件容器与描述文本。
 */
class RoomTest
{
    @Test
    void shouldReturnExitInGivenDirection()
    {
        Room a = new Room("room a");
        Room b = new Room("room b");
        a.setExit("east", b);

        assertSame(b, a.getExit("east"));
        assertNull(a.getExit("west"));
    }

    @Test
    void shouldOverwriteExistingExit()
    {
        Room a = new Room("room a");
        Room b = new Room("room b");
        Room c = new Room("room c");
        a.setExit("east", b);
        a.setExit("east", c);

        assertSame(c, a.getExit("east"));
    }

    @Test
    void shouldAddAndFindItem()
    {
        Room room = new Room("room");
        Item apple = new Item("apple", "a red apple", 1);
        room.addItem(apple);

        assertSame(apple, room.findItem("apple"));
        assertNull(room.findItem("pear"));
    }

    @Test
    void findItemShouldReturnTheFirstOfDuplicates()
    {
        Room room = new Room("room");
        Item first = new Item("key", "first key", 1);
        Item second = new Item("key", "second key", 1);
        room.addItem(first);
        room.addItem(second);

        assertSame(first, room.findItem("key"));
    }

    @Test
    void shouldRemoveItem()
    {
        Room room = new Room("room");
        Item apple = new Item("apple", "a red apple", 1);
        room.addItem(apple);

        assertTrue(room.removeItem(apple));
        assertNull(room.findItem("apple"));
        assertFalse(room.removeItem(apple));
    }

    @Test
    void shouldComputeTotalItemWeight()
    {
        Room room = new Room("room");
        assertEquals(0, room.getTotalItemWeight());

        room.addItem(new Item("apple", "a red apple", 1));
        room.addItem(new Item("laptop", "a lab laptop", 3));

        assertEquals(4, room.getTotalItemWeight());
    }

    @Test
    void getItemsStringShouldDescribeContents()
    {
        Room room = new Room("room");
        assertEquals("There are no items here.", room.getItemsString());

        room.addItem(new Item("apple", "a red apple", 1));
        room.addItem(new Item("laptop", "a lab laptop", 3));

        assertEquals("Items: apple(1) laptop(3)", room.getItemsString());
    }

    @Test
    void getItemsShouldReturnUnmodifiableList()
    {
        Room room = new Room("room");
        room.addItem(new Item("apple", "a red apple", 1));
        List<Item> items = room.getItems();

        assertThrows(UnsupportedOperationException.class,
                () -> items.add(new Item("pear", "a pear", 1)));
    }

    @Test
    void longDescriptionShouldContainDescriptionAndExits()
    {
        Room room = new Room("in a lab");
        room.setExit("north", new Room("outside"));

        String description = room.getLongDescription();

        assertTrue(description.contains("in a lab"));
        assertTrue(description.contains("Exits:"));
        assertTrue(description.contains("north"));
    }
}
