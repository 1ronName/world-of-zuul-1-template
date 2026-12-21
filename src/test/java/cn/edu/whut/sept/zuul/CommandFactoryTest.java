package cn.edu.whut.sept.zuul;

import org.junit.jupiter.api.Test;

import java.util.Set;

import static org.junit.jupiter.api.Assertions.assertArrayEquals;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertInstanceOf;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * {@link CommandFactory} 的单元测试：命令词到命令对象的映射与词表内容。
 */
class CommandFactoryTest
{
    @Test
    void shouldCreateMatchingCommandForEachRegisteredWord()
    {
        assertInstanceOf(GoCommand.class, CommandFactory.create("go", "east"));
        assertInstanceOf(LookCommand.class, CommandFactory.create("look", null));
        assertInstanceOf(TakeCommand.class, CommandFactory.create("take", "apple"));
        assertInstanceOf(DropCommand.class, CommandFactory.create("drop", "apple"));
        assertInstanceOf(ItemsCommand.class, CommandFactory.create("items", null));
        assertInstanceOf(BackCommand.class, CommandFactory.create("back", null));
        assertInstanceOf(HelpCommand.class, CommandFactory.create("help", null));
        assertInstanceOf(QuitCommand.class, CommandFactory.create("quit", null));
    }

    @Test
    void shouldCreateUnknownCommandForUnknownWord()
    {
        assertInstanceOf(UnknownCommand.class, CommandFactory.create("dance", null));
    }

    @Test
    void shouldCreateUnknownCommandForNullWord()
    {
        assertInstanceOf(UnknownCommand.class, CommandFactory.create(null, "east"));
    }

    @Test
    void shouldPassSecondWordToCommand()
    {
        Command command = CommandFactory.create("go", "east");

        assertEquals("east", command.getSecondWord());
        assertTrue(command.hasSecondWord());
    }

    @Test
    void isCommandShouldRecogniseRegisteredWordsOnly()
    {
        assertTrue(CommandFactory.isCommand("go"));
        assertFalse(CommandFactory.isCommand("dance"));
        assertFalse(CommandFactory.isCommand(null));
    }

    @Test
    void allCommandWordsShouldBeOrderedAndUnmodifiable()
    {
        Set<String> words = CommandFactory.allCommandWords();

        assertArrayEquals(
                new String[]{"go", "look", "take", "drop", "items", "back", "help", "quit"},
                words.toArray());
        assertThrows(UnsupportedOperationException.class, () -> words.add("dance"));
    }
}
