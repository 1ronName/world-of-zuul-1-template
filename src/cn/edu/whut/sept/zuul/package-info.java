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
 *   <li>{@link cn.edu.whut.sept.zuul.Game}：游戏主类，负责构建地图、驱动主循环并执行命令；</li>
 *   <li>{@link cn.edu.whut.sept.zuul.Parser}：把用户输入的一行文本解析为命令对象；</li>
 *   <li>{@link cn.edu.whut.sept.zuul.CommandWords}：维护游戏中全部有效命令词；</li>
 *   <li>{@link cn.edu.whut.sept.zuul.Command}：表示一条已被解析的用户命令（值对象）；</li>
 *   <li>{@link cn.edu.whut.sept.zuul.Room}：表示迷宫中的一个房间及其出口。</li>
 * </ul>
 *
 * @version 1.0
 */
package cn.edu.whut.sept.zuul;
