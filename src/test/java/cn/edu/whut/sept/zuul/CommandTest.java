package cn.edu.whut.sept.zuul;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.io.ByteArrayOutputStream;
import java.io.PrintStream;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * 各 {@link Command} 子类的行为测试。
 *
 * <p>命令通过 {@code System.out} 输出提示，因此每个用例开始前把标准输出
 * 重定向到内存缓冲区，结束后恢复；{@link Game} 只创建地图与玩家，
 * 不调用 {@link Game#play()}，所以不会读取标准输入。</p>
 */
class CommandTest
{
    private PrintStream originalOut;
    private ByteArrayOutputStream captured;

    /**
     * 把标准输出重定向到内存缓冲区。
     */
    @BeforeEach
    void captureOutput()
    {
        originalOut = System.out;
        captured = new ByteArrayOutputStream();
        System.setOut(new PrintStream(captured));
    }

    /**
     * 恢复标准输出。
     */
    @AfterEach
    void restoreOutput()
    {
        System.setOut(originalOut);
    }

    /**
     * 读取自上次重置以来命令输出的文本。
     *
     * @return 捕获到的输出
     */
    private String output()
    {
        return captured.toString();
    }

    @Test
    void goShouldMoveToNeighbourRoom()
    {
        Game game = new Game();

        new GoCommand("east").execute(game);

        assertEquals("in a lecture theater", game.getCurrentRoom().getShortDescription());
    }

    @Test
    void goWithoutDirectionShouldStayAndExplain()
    {
        Game game = new Game();
        Room before = game.getCurrentRoom();

        new GoCommand(null).execute(game);

        assertSame(before, game.getCurrentRoom());
        assertTrue(output().contains("Go where?"));
    }

    @Test
    void goToInvalidDirectionShouldStayAndExplain()
    {
        Game game = new Game();
        Room before = game.getCurrentRoom();

        new GoCommand("north").execute(game);

        assertSame(before, game.getCurrentRoom());
        assertTrue(output().contains("There is no door!"));
    }

    @Test
    void backShouldReturnToPreviousRoom()
    {
        Game game = new Game();
        Room start = game.getCurrentRoom();
        new GoCommand("east").execute(game);

        new BackCommand(null).execute(game);

        assertSame(start, game.getCurrentRoom());
    }

    @Test
    void backAtStartShouldExplain()
    {
        Game game = new Game();
        Room start = game.getCurrentRoom();

        new BackCommand(null).execute(game);

        assertSame(start, game.getCurrentRoom());
        assertTrue(output().contains("starting point"));
    }

    @Test
    void backShouldRewindMultipleStepsToStart()
    {
        Game game = new Game();
        Room start = game.getCurrentRoom();
        new GoCommand("east").execute(game);
        new GoCommand("west").execute(game);
        new GoCommand("south").execute(game);
        new GoCommand("east").execute(game);

        new BackCommand(null).execute(game);
        new BackCommand(null).execute(game);
        new BackCommand(null).execute(game);
        new BackCommand(null).execute(game);

        assertSame(start, game.getCurrentRoom());
    }

    @Test
    void takeShouldMoveItemFromRoomToInventory()
    {
        Game game = new Game();

        new TakeCommand("leaflet").execute(game);

        assertNull(game.getCurrentRoom().findItem("leaflet"));
        assertNotNull(game.getPlayer().findItem("leaflet"));
        assertEquals(1, game.getPlayer().getTotalWeight());
    }

    @Test
    void takeMissingItemShouldExplain()
    {
        Game game = new Game();

        new TakeCommand("dragon").execute(game);

        assertTrue(output().contains("no dragon here"));
        assertEquals(0, game.getPlayer().getTotalWeight());
    }

    @Test
    void takeWithoutNameShouldExplain()
    {
        new TakeCommand(null).execute(new Game());

        assertTrue(output().contains("Take what?"));
    }

    @Test
    void takeShouldBeRefusedWhenItExceedsWeightLimit()
    {
        Game game = new Game();
        new TakeCommand("leaflet").execute(game);   // 1
        new GoCommand("south").execute(game);       // lab
        new TakeCommand("laptop").execute(game);    // 4
        new GoCommand("east").execute(game);        // office
        new TakeCommand("stapler").execute(game);   // 5，恰好装满
        new GoCommand("west").execute(game);        // lab
        new GoCommand("north").execute(game);       // outside
        new GoCommand("west").execute(game);        // pub

        captured.reset();
        new TakeCommand("mug").execute(game);       // 2，超重

        assertTrue(output().contains("cannot carry"));
        assertNotNull(game.getCurrentRoom().findItem("mug"));
        assertEquals(5, game.getPlayer().getTotalWeight());
    }

    @Test
    void dropShouldMoveItemFromInventoryToRoom()
    {
        Game game = new Game();
        new TakeCommand("leaflet").execute(game);

        new DropCommand("leaflet").execute(game);

        assertNull(game.getPlayer().findItem("leaflet"));
        assertNotNull(game.getCurrentRoom().findItem("leaflet"));
    }

    @Test
    void dropAllShouldEmptyInventoryIntoRoom()
    {
        Game game = new Game();
        new TakeCommand("leaflet").execute(game);

        new DropCommand("all").execute(game);

        assertTrue(game.getPlayer().getInventory().isEmpty());
        assertNotNull(game.getCurrentRoom().findItem("leaflet"));
    }

    @Test
    void dropMissingItemShouldExplain()
    {
        new DropCommand("ghost").execute(new Game());

        assertTrue(output().contains("not carrying ghost"));
    }

    @Test
    void dropAllWithEmptyInventoryShouldExplain()
    {
        new DropCommand("all").execute(new Game());

        assertTrue(output().contains("not carrying anything"));
    }

    @Test
    void lookShouldShowRoomAndItems()
    {
        new LookCommand(null).execute(new Game());

        String text = output();
        assertTrue(text.contains("outside the main entrance"));
        assertTrue(text.contains("Items: leaflet(1)"));
    }

    @Test
    void itemsShouldShowRoomAndInventoryWeights()
    {
        Game game = new Game();
        new TakeCommand("leaflet").execute(game);

        captured.reset();
        new ItemsCommand(null).execute(game);

        String text = output();
        assertTrue(text.contains("Total weight: 0"));
        assertTrue(text.contains("leaflet(1)"));
        assertTrue(text.contains("(max 5)"));
    }

    @Test
    void helpShouldListAllCommands()
    {
        new HelpCommand(null).execute(new Game());

        String text = output();
        for (String word : CommandFactory.allCommandWords()) {
            assertTrue(text.contains(word), word);
        }
    }

    @Test
    void quitShouldFinishGame()
    {
        assertTrue(new QuitCommand(null).execute(new Game()));
    }

    @Test
    void quitWithExtraWordShouldNotFinishGame()
    {
        assertFalse(new QuitCommand("now").execute(new Game()));
        assertTrue(output().contains("Quit what?"));
    }

    @Test
    void unknownCommandShouldExplainAndContinue()
    {
        assertFalse(new UnknownCommand(null).execute(new Game()));
        assertTrue(output().contains("I don't know what you mean"));
    }
}
