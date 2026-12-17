/**
 * World-of-Zuul 文本冒险游戏的核心包。
 *
 * <p>本包实现了《World of Zuul》这一基于文本交互的探险游戏：玩家通过在
 * 终端输入命令，在由若干房间（{@link cn.edu.whut.sept.zuul.Room}）组成的
 * 迷宫中移动、查看环境并与物件交互。</p>
 *
 * <p>包内各类的职责划分如下：</p>
 * <ul>
 *   <li>{@link cn.edu.whut.sept.zuul.Main}：程序入口，只负责启动游戏；</li>
 *   <li>{@link cn.edu.whut.sept.zuul.Game}：游戏主类，负责构建地图并驱动主循环；</li>
 *   <li>{@link cn.edu.whut.sept.zuul.Parser}：把用户输入的一行文本解析为命令对象；</li>
 *   <li>{@link cn.edu.whut.sept.zuul.CommandFactory}：把命令词映射到具体的命令对象；</li>
 *   <li>{@link cn.edu.whut.sept.zuul.Command}：命令抽象基类，其子类
 *       （{@link cn.edu.whut.sept.zuul.GoCommand}、{@link cn.edu.whut.sept.zuul.LookCommand}、
 *       {@link cn.edu.whut.sept.zuul.TakeCommand}、{@link cn.edu.whut.sept.zuul.DropCommand}、
 *       {@link cn.edu.whut.sept.zuul.ItemsCommand}、{@link cn.edu.whut.sept.zuul.BackCommand}、
 *       {@link cn.edu.whut.sept.zuul.HelpCommand}、
 *       {@link cn.edu.whut.sept.zuul.QuitCommand}、{@link cn.edu.whut.sept.zuul.UnknownCommand}）
 *       各自实现一条命令的行为；</li>
 *   <li>{@link cn.edu.whut.sept.zuul.Room}：表示迷宫中的一个房间，包含出口与地面上的物件；</li>
 *   <li>{@link cn.edu.whut.sept.zuul.Item}：表示一个可放置在房间中或由玩家携带的物件；</li>
 *   <li>{@link cn.edu.whut.sept.zuul.Player}：表示玩家，保存姓名、当前房间、背包与负重上限。</li>
 * </ul>
 *
 * @version 2.2
 */
package cn.edu.whut.sept.zuul;
