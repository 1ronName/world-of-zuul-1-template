/**
 * 该类是“World-of-Zuul”应用程序的主类。
 * 《World of Zuul》是一款简单的文本冒险游戏。用户可以在一些房间组成的迷宫中探险。
 * 你们可以通过扩展该游戏的功能使它更有趣!.
 *
 * 如果想开始执行这个游戏，用户需要创建Game类的一个实例并调用“play”方法。
 *
 * Game类的实例将创建并初始化所有其他类:它创建所有房间，并将它们连接成迷宫；它创建解析器
 * 接收用户输入，并将用户输入转换成命令后开始运行游戏。
 *
 * <p>自 2.0 起，命令的执行逻辑已从本类中拆出：{@link Parser} 解析出的
 * {@link Command} 对象自行完成行为，本类只负责构建地图、驱动主循环，
 * 并暴露当前房间的读写接口供各命令调用。</p>
 *
 * <p>自 2.2 起，“玩家当前所在的房间”已迁入 {@link Player}：本类的
 * {@link #getCurrentRoom()}/{@link #setCurrentRoom(Room)} 改为委托给玩家对象，
 * 各命令的调用方式保持不变。</p>
 *
 * <p>自 2.3 起，本类维护一条房间访问历史栈：每次经 {@link #setCurrentRoom(Room)}
 * 进入新房间时，把原来的房间压栈；{@link #goBack()} 逐层出栈，
 * 使玩家可以沿走过的路径逐间退回起点（见 {@link BackCommand}）。</p>
 *
 * @author  Michael Kölling and David J. Barnes
 * @version 2.3
 */
package cn.edu.whut.sept.zuul;

import java.util.ArrayDeque;
import java.util.Deque;

public class Game
{
    /** 玩家初始可携带物件的总重量上限。 */
    private static final int DEFAULT_MAX_WEIGHT = 5;

    /** 命令解析器，负责把用户输入转换为命令对象。 */
    private Parser parser;

    /** 玩家角色，保存玩家姓名、当前所在房间与随身物品。 */
    private Player player;

    /** 房间访问历史栈：栈顶是玩家上一个所在的房间。 */
    private final Deque<Room> roomHistory = new ArrayDeque<>();

    /**
     * 创建游戏并初始化内部数据和解析器.
     */
    public Game()
    {
        createRooms();
        parser = new Parser();
    }

    /**
     * 创建所有房间对象并连接其出口用以构建迷宫.
     */
    private void createRooms()
    {
        Room outside, theater, pub, lab, office;

        // create the rooms
        outside = new Room("outside the main entrance of the university");
        theater = new Room("in a lecture theater");
        pub = new Room("in the campus pub");
        lab = new Room("in a computing lab");
        office = new Room("in the computing admin office");

        // initialise room exits
        outside.setExit("east", theater);
        outside.setExit("south", lab);
        outside.setExit("west", pub);

        theater.setExit("west", outside);

        pub.setExit("east", outside);

        lab.setExit("north", outside);
        lab.setExit("east", office);

        office.setExit("west", lab);

        // place some items in the rooms
        outside.addItem(new Item("leaflet", "a folded campus leaflet", 1));
        pub.addItem(new Item("mug", "a chipped beer mug", 2));
        lab.addItem(new Item("laptop", "a lab laptop", 3));
        office.addItem(new Item("stapler", "a red stapler", 1));

        player = new Player("Player", outside, DEFAULT_MAX_WEIGHT);  // start game outside
    }

    /**
     *  游戏主控循环，直到用户输入退出命令后结束整个程序.
     *
     *  <p>循环体只做两件事：向解析器索要一条命令，然后执行它。
     *  具体执行哪种行为完全由命令对象自己决定，本方法不再需要判断命令类型。</p>
     */
    public void play()
    {
        printWelcome();

        // Enter the main command loop.  Here we repeatedly read commands and
        // execute them until the game is over.

        boolean finished = false;
        while (! finished) {
            Command command = parser.getCommand();
            finished = command.execute(this);
        }
        System.out.println("Thank you for playing.  Good bye.");
    }

    /**
     * 向用户输出欢迎信息.
     */
    private void printWelcome()
    {
        System.out.println();
        System.out.println("Welcome to the World of Zuul!");
        System.out.println("World of Zuul is a new, incredibly boring adventure game.");
        System.out.println("Type 'help' if you need help.");
        System.out.println();
        System.out.println(player.getCurrentRoom().getLongDescription());
    }

    /**
     * 获取玩家角色。
     *
     * @return 当前玩家，永不为 {@code null}
     */
    public Player getPlayer()
    {
        return player;
    }

    /**
     * 获取玩家当前所在的房间。
     *
     * <p>本方法委托给 {@link Player#getCurrentRoom()}，保留该接口是为了让
     * {@link GoCommand}、{@link LookCommand} 等命令无需随重构而改动。</p>
     *
     * @return 当前房间，永不为 {@code null}
     */
    public Room getCurrentRoom()
    {
        return player.getCurrentRoom();
    }

    /**
     * 将玩家移动到指定房间，并把移动前所在的房间压入历史栈。
     *
     * <p>本方法委托给 {@link Player#setCurrentRoom(Room)}。正常的移动都经由本方法
     * 进入新房间，因此历史栈能完整记录玩家的行动路径，供 {@link BackCommand}
     * 逐层回退。</p>
     *
     * @param room 目标房间；调用方应保证其不为 {@code null}
     */
    public void setCurrentRoom(Room room)
    {
        roomHistory.push(player.getCurrentRoom());
        player.setCurrentRoom(room);
    }

    /**
     * 回退到上一个房间。
     *
     * <p>成功时把玩家移回历史栈顶的房间并将其出栈；若历史栈为空（玩家已回到起点），
     * 则不做任何移动。</p>
     *
     * @return 成功回退返回 {@code true}；已在起点、无处可退时返回 {@code false}
     */
    public boolean goBack()
    {
        if (roomHistory.isEmpty()) {
            return false;
        }
        player.setCurrentRoom(roomHistory.pop());
        return true;
    }
}
