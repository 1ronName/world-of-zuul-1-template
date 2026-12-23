# 软件工程实践一 · 实训报告

## 目录

1. [实训概述](#1-实训概述)
2. [样例工程代码结构分析](#2-样例工程代码结构分析)
3. [代码标注](#3-代码标注)
4. [设计改进：用命令模式替换 if 分派链](#4-设计改进用命令模式替换-if-分派链)
5. [功能扩展](#5-功能扩展)
6. [单元测试](#6-单元测试)

---

## 1. 实训概述

本次实训以模板仓库 `world-of-zuul-1-template` 为起点，完成四件事：

| 任务要求 | 完成情况 | 对应位置 |
|---|---|---|
| 1. 阅读和描述样例工程，绘制 UML 类图 | ✅ | 第 2 节、第 4 节 |
| 2. 基于 Javadoc 规范标注全部代码 | ✅ 6 个原始类 + 新增类全部标注，含 `package-info.java` | 第 3 节 |
| 3. 分析设计缺陷并改进（消除 `processCommand` 的 if 链） | ✅ 引入命令模式，删除 `CommandWords` | 第 4 节 |
| 4. 完成 3 项功能扩充 | ✅ 物品系统 + `look`、`Player` + `take`/`drop`/`items` + 负重上限、多层 `back` | 第 5 节 |
| 5. 编写单元测试 | ✅ 5 个测试类、47 个用例 | |

**运行方式**

```bash
mvn test          # 运行全部单元测试
mvn exec:java     # 启动游戏
```

**工程结构（最终）**

```
world-of-zuul-1-template/
├── pom.xml                       Maven 构建（Java 8 语言级别，JUnit 5）
├── README.md                     模板说明
├── REPORT.md                     本报告
├── .github/workflows/
│   ├── linter.yml                模板自带
│   └── maven-test.yml            本次新增：push 时运行 mvn test
└── src/
    ├── cn/edu/whut/sept/zuul/    18 个源文件（含 package-info.java）
    └── test/java/cn/edu/whut/sept/zuul/   5 个测试类
```

---

## 2. 样例工程代码结构分析

### 2.1 原始类图

模板工程共 6 个类，结构如下：

![原始类图（模板工程）](docs/uml/class-diagram-original.png)

> 图源文件（mermaid）：[docs/uml/class-diagram-original.mmd](docs/uml/class-diagram-original.mmd)

### 2.2 各类职责

| 类 | 职责 | 说明 |
|---|---|---|
| `Main` | 程序入口 | 创建 `Game` 并调用 `play()`，不含任何逻辑 |
| `Game` | 游戏主类 | 创建房间并连成地图；驱动“读命令 → 执行 → 直到退出”主循环；执行三条命令 |
| `Parser` | 输入解析 | 用 `Scanner(System.in)` 读一行，按空白切分为最多两个单词，结合词表造出 `Command` |
| `CommandWords` | 命令词表 | 硬编码 `{"go", "quit", "help"}`，判断某单词是否合法、打印全部命令词 |
| `Command` | 命令数据 | 值对象：保存命令词与第二个单词，提供 `isUnknown()` / `hasSecondWord()` |
| `Room` | 房间 | 保存描述文本与 `HashMap<方向, 相邻房间>` 出口表 |

### 2.3 一次命令的执行流程

```
用户输入 "go east"
   │
   ├─ Parser.getCommand()          读一行 → 切词 ["go", "east"]
   │    └─ CommandWords.isCommand("go") → true
   │         └─ new Command("go", "east")
   │
   ├─ Game.play()                   finished = processCommand(command)
   │    └─ Game.processCommand()    按 commandWord 做 if-else 分派
   │         └─ commandWord.equals("go") → goRoom(command)
   │              └─ currentRoom.getExit("east") → 移动并打印描述
   │
   └─ 返回 false，继续循环
```

地图由 5 个房间组成：`outside`（起点）连接 `theater`（east）、`lab`（south）、`pub`（west）；`lab` 与 `office` 相连（east / west）。

### 2.4 原始设计的问题清单

阅读代码后，共识别出 6 处可改进点：

| # | 问题 | 位置 | 影响 |
|---|---|---|---|
| 1 | 命令分派用一长串 `if-else` | `Game.processCommand` | 新增命令必须改主类，违背开闭原则（**任务书提示所指**） |
| 2 | 命令词与命令行为分居两个类 | `CommandWords` + `Game` | 新增一条命令要改两处代码（散弹式修改） |
| 3 | `Scanner(System.in)` 与大量 `System.out.println` 直接写死在类里 | `Parser`、`Game` 及各命令 | 输入输出不可注入，整体难以单元测试 |
| 4 | `Game` 是上帝类 | `Game` | 同时承担建图、解析、分派、执行、输出五种职责 |
| 5 | `currentRoom` 挂在 `Game` 上 | `Game` | 没有“玩家”概念，将来无法支持多玩家、背包等玩家状态 |
| 6 | `getExitString()` 用 `+=` 拼串且遍历 `HashMap.keySet()` | `Room` | 出口展示顺序不稳定，长列表下拼接效率低（记为遗留问题，见第 9 节） |

---

## 3. 代码标注

按照 Javadoc 规范，对**包、类、字段、方法、参数、返回值**逐层补齐注释：

- 新增 `package-info.java`：说明整个包的用途、各类职责；
- 6 个原始类中，模板只给了 `Game` 的注释，其余 5 个（`Main`、`Parser`、`CommandWords`、`Command`、`Room`）由本次实训补全；
- 所有新增类（`Item`、`Player`、`CommandFactory`、8 个命令子类）在编写时同步写出完整 Javadoc；
- 对值得说明**为什么这样做**的语句补充行内注释（例如“`aString` 为 null 时 `equals` 返回 false，不会抛空指针”）；
- 在 Javadoc 中顺带记录已识别的设计问题（如 `CommandWords` 的“新增命令需改两处”），作为后续重构的依据；
- `mvn javadoc:javadoc` 生成 API 文档零警告。

示例（`CommandFactory` 类注释，节选）：

```java
/**
 * 命令工厂：负责把“命令词”映射到具体的 {@link Command} 对象。
 *
 * <p>本类取代了原先的 {@code CommandWords}。原先命令词表与命令执行逻辑分居
 * 两个类，新增命令必须在两处同时修改（散弹式修改）；现在命令词的登记与
 * 命令对象的创建集中在 {@link #REGISTRY} 一张表中，<b>新增命令 = 新增一个
 * Command 子类 + 在静态块中登记一行</b>，词表与行为天然同步。</p>
 */
```

---

## 4. 设计改进：用命令模式替换 if 分派链

### 4.1 问题

原始 `Game.processCommand` 是这样的结构：

```java
private boolean processCommand(Command command)
{
    boolean wantToQuit = false;
    if (command.isUnknown()) { System.out.println("I don't know what you mean..."); return false; }

    String commandWord = command.getCommandWord();
    if (commandWord.equals("help"))      { printHelp(); }
    else if (commandWord.equals("go"))   { goRoom(command); }
    else if (commandWord.equals("quit")) { wantToQuit = quit(command); }
    // 新增一条命令 → 这里再加一个 else if，同时还要去 CommandWords 里加一个词
    return wantToQuit;
}
```

同时 `CommandWords.validCommands` 里另有一份词表。**命令的行为和命令的名字被拆在两个类里**：加一条命令必须同时改 `CommandWords` 和 `Game`，漏改一处就会出现“词表里有、但执行时没反应”的隐式耦合问题。

### 4.2 方案对比

| 方案 | 做法 | 优点 | 缺点 |
|---|---|---|---|
| A. 继续用 if 链 | — | 不用改 | 主类持续膨胀，加命令必改主类 |
| B. `Map<String, Consumer<Command>>` 放在 `Game` 里 | 注册一堆 lambda | 改动小 | 每条命令没有独立类型，不能单独测试；注册表仍是 `Game` 的一部分 |
| C. **命令模式（采用）** | 抽象 `Command` + 每命令一个子类 + `CommandFactory` 统一登记 | 每条命令独立成类、可单独测试；`Game` 完全不知道命令种类；词表与行为落在同一处 | 类数量变多 |

选择 **C** 的理由：任务书要求的是“命令处理更模块化，且新命令的加入能更轻松”；命令模式让“命令”成为一等公民——新增一条命令就是新增一个类，`Game` 的一行代码都不用动，这是开闭原则的直接体现。`UnknownCommand` 把“未知命令”也纳入统一处理，主循环里连 `isUnknown` 的分支都可以去掉。

### 4.3 改进后的结构

![重构后的结构（命令模式）](docs/uml/class-diagram-refactored.png)

> 图源文件（mermaid）：[docs/uml/class-diagram-refactored.mmd](docs/uml/class-diagram-refactored.mmd)

### 4.4 关键改动

**抽象命令 `Command`**（原来是值对象，现在承担命令模式中 Command 角色）：

```java
public abstract class Command
{
    private final String secondWord;

    protected Command(String secondWord) { this.secondWord = secondWord; }

    public String getSecondWord() { return secondWord; }
    public boolean hasSecondWord() { return secondWord != null; }

    /** 执行命令；返回 true 表示结束游戏 */
    public abstract boolean execute(Game game);
}
```

**工厂 `CommandFactory`**（取代 `CommandWords`）：

```java
private static final Map<String, Function<String, Command>> REGISTRY = new LinkedHashMap<>();

static {
    REGISTRY.put("go",    GoCommand::new);
    REGISTRY.put("look",  LookCommand::new);
    REGISTRY.put("take",  TakeCommand::new);
    REGISTRY.put("drop",  DropCommand::new);
    REGISTRY.put("items", ItemsCommand::new);
    REGISTRY.put("back",  BackCommand::new);
    REGISTRY.put("help",  HelpCommand::new);
    REGISTRY.put("quit",  QuitCommand::new);
}

public static Command create(String commandWord, String secondWord)
{
    Function<String, Command> creator = (commandWord == null) ? null : REGISTRY.get(commandWord);
    return creator == null ? new UnknownCommand(secondWord) : creator.apply(secondWord);
}
```

**主循环 `Game.play()` / `processCommand` 消失**：

```java
boolean finished = false;
while (! finished) {
    Command command = parser.getCommand();
    finished = command.execute(this);
}
```

**验证重构成功的一个证据**：之后新增 `look` 命令时，只改了 `LookCommand.java`（新增）、`CommandFactory.java`（登记一行）、`package-info.java`——`Game` 和 `Parser` **一行都没动**。

**行为保持**：重构前后用同一串输入跑过完整对照，输出一致；唯一差异是 `help` 的命令排列顺序（原来由数组顺序决定，现在由工厂登记顺序决定）。

---

## 5. 功能扩展

在命令模式的基础上完成了三项扩展（README 建议中的第 1、5、2+3 项）。

### 5.1 物品系统与 `look` 命令

- 新增 `Item`：不可变物件，含 `name`、`description`、`weight`；重量为负时构造器抛 `IllegalArgumentException`。
- `Room` 增加 `List<Item> items`：`addItem` / `findItem` / `removeItem` / `getItems`（只读视图）/ `getTotalItemWeight` / `getItemsString`。
- 选择 `List` 而非 `Map<名称, 物件>`：同一房间**允许多个同名物件**（例如两把钥匙），`findItem` 返回最先放入的一个；列表同时保留放入顺序，输出稳定。
- 新增 `LookCommand`：随时查看当前房间的描述、出口和地面物件清单。
- `Game.createRooms` 在四个房间各放一件初始物件：leaflet(1)、mug(2)、laptop(3)、stapler(1)。

```
> look
You are in a computing lab.
Exits: east north
Items: laptop(3)
```

### 5.2 `Player` 类、`take` / `drop` / `items` 与负重上限

**`Player`**（本批最大的一次重构）：

- 字段：`name`、`currentRoom`、`inventory: List<Item>`、`maxWeight`（初始 5）；
- 方法：`canCarry(item)`（当前负重 + 物件重量 ≤ 上限）、`getTotalWeight()`、`getRemainingCapacity()`、`addItem` / `removeItem` / `findItem` / `removeAllItems`；
- **`currentRoom` 从 `Game` 迁入 `Player`**。`Game` 的 `getCurrentRoom()` / `setCurrentRoom()` 改为委托给 `player`，因此 `GoCommand`、`LookCommand` 一行都不用改——这是把“搬字段”做成“重构”而不是“重写”的关键。

**三个命令**（均只需在工厂登记一行）：

| 命令 | 行为 |
|---|---|
| `take <物件>` | 依次校验：给了名字吗 → 房间里有吗 → 背得动吗；任一不满足都给出提示且**不改变任何状态** |
| `drop <物件>` | 把指定物件丢到当前房间地面 |
| `drop all` | 把背包里全部物件丢到当前房间 |
| `items` | 打印房间物件清单 + 总重量，以及背包物件清单 + 总重量（含上限） |

一次性界面的实际输出：

```
> items
Items in this room:
  mug(2) - a chipped beer mug
Total weight: 2
You are carrying:
  leaflet(1) - a folded campus leaflet
  laptop(3) - a lab laptop
  stapler(1) - a red stapler
Total weight: 5 (max 5)
> take mug
You cannot carry mug: it weighs 2, but you can only carry 0 more (max 5).
```

### 5.3 多层 `back` 命令

- `Game` 维护一条 `Deque<Room> roomHistory`（`ArrayDeque`，栈语义）；
- **压栈放在 `setCurrentRoom` 里**：所有成功移动都经由这一个入口，保证“只要移动就入栈、不会漏”；移动失败（没有那个出口）不会压栈；
- `goBack()`：栈空返回 `false`（玩家已在起点），否则弹出栈顶房间并把玩家移回去；
- `BackCommand` 调 `goBack()`，连续使用即可沿来路逐层退回起点；
- 回退**不复用** `setCurrentRoom`，否则会把当前房间又压回栈里，出现“back 完再 back 还在原地”的经典 bug。

```
outside → theater → outside → lab → office
> back   → You are in a computing lab.
> back   → You are outside the main entrance of the university.
> back   → You are in a lecture theater.
> back   → You are outside the main entrance of the university.
> back   → You are already at the starting point. There is nowhere to go back.
```

### 5.4 最终类图

![最终类图](docs/uml/class-diagram-final.png)

> 图源文件（mermaid）：[docs/uml/class-diagram-final.mmd](docs/uml/class-diagram-final.mmd)

---

## 6. 单元测试

### 6.1 测试用例

`src/test/java/cn/edu/whut/sept/zuul/` 下共 5 个测试类、**47 个用例，全部通过**：

| 测试类 | 用例数 | 覆盖内容 |
|---|---|---|
| `ItemTest` | 4 | 字段存取、零重量、负重量抛 `IllegalArgumentException`、`toString` 格式 |
| `RoomTest` | 9 | 出口读写与覆盖、物件增删查、同名取第一个、总重、展示文本、只读视图、长描述 |
| `PlayerTest` | 8 | 初始状态、负上限校验、移动房间、负重边界（恰好等于上限可通过）、计入已有负重、背包增删、全部丢弃、只读视图 |
| `CommandFactoryTest` | 6 | 8 个命令词 → 命令子类映射、未知词与 `null` → `UnknownCommand`、第二个单词传递、`isCommand`、词表顺序与只读性 |
| `CommandTest` | 20 | 各命令的行为与提示语：移动成功/失败、逐层回退到起点、拾取、丢弃、`drop all`、超重拒绝、`look` / `items` 输出、`help` 列出全部命令、`quit` 与 `quit now`、未知命令 |

### 6.2 测试策略

- **用完整的 `Game` 实例测命令**，而不是只测孤立的类：负重超限、多层回退这类行为只有在“真实地图 + 真实玩家”的整合状态下才成立；
- `Game` 构造时只建地图、建玩家、建 `Parser`，**不调用 `play()`**，所以测试里不会读标准输入；
- 命令通过 `System.out` 输出，测试在 `@BeforeEach` 中把标准输出重定向到 `ByteArrayOutputStream`，在 `@AfterEach` 中恢复，再断言输出内容；
- 没有给 `Game` 加 `PrintStream` 注入的构造器——那样改动面大、收益只在测试，标准输出重定向已经够用（代价见第 9 节遗留问题）。

### 6.3 踩坑记录

第一次运行 `mvn test` 时报了一堆：

```
程序包 org.junit.jupiter.api 不存在
```

原因是 `pom.xml` 为了兼容模板的目录结构把 `sourceDirectory` 设成了 `src`，于是 Maven 把 `src/test/java` 也当成主代码编译了——JUnit 是 `test` 作用域的依赖，不在主代码的类路径上。解决办法是给 `maven-compiler-plugin` 加排除：

```xml
<configuration>
    <!-- 源码根为 src，需把其下的测试目录排除，避免测试类被当作主代码编译 -->
    <excludes>
        <exclude>test/**</exclude>
    </excludes>
</configuration>
```
