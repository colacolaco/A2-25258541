# A2 主题公园 —— 中文设计说明

> 学号：25258541　｜　课程：PROG2004 Object Oriented Programming　｜　作业：Assessment 2
> 项目：`A2-25258541`　｜　主类：`AssignmentTwo`

这份文档用中文讲清楚“代码为什么这样写”：每一部分对应作业要求的哪一条、用了哪个课上讲过的概念、以及几个关键取舍背后的理由。代码本身的英文注释和 Javadoc 已经写在每个文件里，这里不重复粘贴代码，只讲思路。

---

## 一、题目要求与限制

作业要求实现一个主题公园系统，分为 8 个部分：

| 部分 | 要求 | 占比 |
| --- | --- | --- |
| P1 | 人物：员工和游客，数字 ID、姓名、年龄，各自的额外信息，游客按年龄排序，对象创建后不可修改，有 `toString` | 5% |
| P2 | 景点：抽象基类 + 游乐设施/表演，另有一个不继承基类的设施；`Inspectable` 接口，员工用它执行检查（检查期间关闭，记录结果） | 15% |
| P3 | 等待队列：先进先出，无上限 | 7.5% |
| P4 | 历史记录：`List`，按年龄和按“姓名+第二属性”两种顺序展示 | 7.5% |
| P5 | 运行一轮（template method）：设施需有操作员、有人排队、未关闭；表演有操作员即可（空场也算一轮）；记录每轮座位数和已运行轮数 | 12.5% |
| P6 | 公园：用 `HashMap` 按 ID 直接查找，报告每个景点的座位数，统计全园去重游客数 | 7.5% |
| P7 | 文本文件备份/恢复：逗号分隔，一个景点一行记录；try-with-resources；文件缺失或损坏要优雅处理并打印结果 | 15% |
| P8 | 并发：多个景点同时运行，共享全园总数（`synchronized`），用 `ExecutorService` 等待全部结束 | 10% |

硬性限制（划分设计边界时最重要的一条）：

- **只能用 Modules 3–6 教过的概念**：继承、抽象类、接口、多态、集合（`Queue`/`List`/`Map`/`Set`）、`Comparable`/`Comparator`、异常与文件 IO、并发。
- 代码要有 Javadoc 和行内注释；`main` 里用注释分成 8 段，每段对应一个部分。
- **所有会改变对象状态的方法都要打印日志**，让运行结果本身就是证据。
- 主类必须叫 `AssignmentTwo`，项目名 `A2-25258541`。

因此，代码里**没有**用：`package` 包声明（与课上示例一致，全部放在默认包）、`Stream`/lambda、`record`、数据库、JSON 库、任何第三方依赖。这是有意的取舍，不是遗漏。

---

## 二、整体结构：四层职责

14 个源文件按职责分成四组，互相之间只通过公开方法打交道：

```
人物层     Person（抽象） ─┬─ Staff（有 role，能检查）
                          └─ Visitor（有票种/身高，可比大小）
                          VisitorNameComparator（第二种排序规则）
                          Inspectable（接口：可以被检查的东西）
景点层     Attraction（抽象基类：队列、历史、操作员、轮数、runCycle 模板）
             ├─ Ride（继承基类，实现 Inspectable：要开、要有人）
             └─ Show（继承基类：空场也演）
           Toilet（独立类，只实现 Inspectable）
公园层     Park（Map 按 ID 存景点，HashSet 统计去重游客）
           ParkStorage（文本文件备份/恢复，全静态工具类）
           VisitorTally（并发安全的计数器）
           AttractionLoop（Runnable：让一个景点连续跑若干轮）
演示层     AssignmentTwo（main：8 段注释，按顺序调用 8 个 demo 方法）
```

为什么这样分？因为作业的 8 个部分并不是 8 个独立功能，而是同一套对象在不同角度上的能力：P1/P2 定义“有哪些东西”，P3/P4/P5 是景点的三种能力（排队、记录、运行），P6/P7 是“把景点组织起来并持久化”，P8 是“让它们同时跑”。按职责分层以后，每一层只依赖下一层，写 P8 的并发时完全不用改 P3 的队列代码。

数据流向（一次运行的路径）：

```
创建 Staff / Visitor
      ↓
创建 Ride / Show / Toilet，注册进 Park（Map：ID → 景点）
      ↓
visitor 进入 attraction 的 Queue（排队）
      ↓
runCycle()：从 Queue 取人 → 写进 List 历史 → 轮数 +1 → VisitorTally 累加
      ↓
ParkStorage.save()：遍历 Map，逐条写成文本记录
      ↓
ParkStorage.load()：逐行解析，重建对象，恢复队列/历史/操作员/关闭状态
```

---

## 三、逐部分讲解

### P1 人物：抽象类 + 不可变 + 校验

`Person` 是抽象类，因为它永远不会被单独实例化——公园里只有员工和游客。两者共享 ID、姓名、年龄，所以这三个字段、它们的校验、以及 `toString` 的公共部分只写一次，子类只补自己的部分。这正是“继承消除重复”的用法，而不是为了继承而继承。

三个字段全部 `private final`，没有 setter。对象一旦创建就不能再改，也就不会出现“年龄被改成负数”这种非法状态。所有校验都在构造器里完成，不合法就抛 `IllegalArgumentException`（异常是 Module 5 的内容），由调用方决定怎么处理：

- ID 必须全是数字（用 `for` 循环逐字符判断，没用正则，保持和课上一致）；
- 姓名不能为空；
- 年龄必须在 0–130 之间；
- **姓名里不能有逗号**——这是 P7 的文件格式倒逼出来的约束，见下文。

`Visitor` 实现 `Comparable<Visitor>`，`compareTo` 先比年龄、年龄相同再比 ID。为什么要加 ID 作第二关键字？因为只比年龄时，两个同龄游客的顺序不确定，`Collections.sort` 的结果不可复现；加上 ID 后是一个“全序”，演示输出每次都一样，也方便批改时对照。

`equals`/`hashCode` 按 ID 判断“是不是同一个人”。这一条在 P4 和 P6 里都用到了：P4 用 `List.contains` 判断某个游客是否来过，传进来的是另一个对象也没关系；P6 用 `HashSet` 去重，同一个人去三个景点只算一个人。

第二个排序规则放在独立的 `VisitorNameComparator`（实现 `Comparator<Visitor>`）里，依次比较：姓名（忽略大小写）、身高、ID。为什么不写在 `Visitor` 里？因为一个类只能有一个 `compareTo`，而“按年龄”和“按姓名”是两个并列的需求，用 `Comparator` 正好把“排序规则”从“对象本身”里分离出来，也让 `Collections.sort(list, comparator)` 直接可用。

### P2 景点：抽象基类 + 接口，两种复用方式

`Attraction` 是抽象类，持有所有景点共有的东西：ID、名字、每轮座位数、等待队列、历史列表、当前操作员、已运行轮数、共享计数器。它声明两个子类必须回答的问题：

- `getKind()`：返回 "Ride" / "Show"，用于打印和备份文件；
- `isReadyToRun()`：现在能不能运行？规则由子类决定。

`Ride` 继承它并实现 `Inspectable`：要能检查，就必须有“开/关”状态和“上次检查结果”。两个规则：关闭时不能运行；没人排队时不能运行。**而且拒绝时要打印原因**，不能静默返回——否则批改时只看到“没运行”，不知道是哪个条件不满足。

`Show` 继承 `Attraction`，但**不**实现 `Inspectable`：表演没有机械安全装置可检查，这是需求本身的差异，故意保留。它的 `isReadyToRun()` 永远返回 `true`，因为空场演出也算一轮（题目明确要求）。

`Toilet` 是最能说明“接口为什么存在”的类：它和 `Attraction` 没有任何共同祖先（没有座位、没有队列、没有轮数），所以不能继承 `Attraction`；但它需要被检查，于是只实现 `Inspectable`。`Staff.performInspection(Inspectable target, String outcome)` 的参数是接口类型，因此同一个方法既能检查过山车，也能检查厕所：

```
performInspection 的固定流程：
  打印 "starts inspecting ..."
  target.beginInspection()      → 关闭，记录开始
  打印 "is now CLOSED ..."
  target.completeInspection(outcome)  → 记录结果，重新开放
  打印 "has been reopened ..."
```

`AssignmentTwo` 里用一个 `Inspectable[]` 数组存放过山车和厕所，一个 `for` 循环逐个检查——这就是“通过接口实现多态”，和继承多态是两条不同的路。

### P3 等待队列：`Queue` + `LinkedList`

队列字段声明为 `Queue<Visitor>`，实现用 `LinkedList`。为什么不用 `ArrayList`？因为队列只操作两端：`add` 加到尾部、`poll` 从头部取。`LinkedList` 在头部删除是 O(1)，`ArrayList` 每次都要整体搬移；而且队列没有容量上限，`LinkedList` 天然不需要扩容。

对外只暴露 `Queue` 接口的方法，不暴露 `LinkedList` 的特有方法，这样以后想换成 `ArrayDeque` 只改一行。`serveNext()` 用 `poll()`：队列空时返回 `null`，不会抛异常，所以“没人排队就取不到人”是正常分支，不需要 try/catch。

`runCycle` 取人时用 `Math.min(seatsPerCycle, waitingLine.size())`：一次最多坐满座位数，人不够就有几个上几个，不会因为人少而卡住。

### P4 历史：`List` 记录的是“座位”不是“人”

历史是 `List<Visitor>`（`ArrayList`），按服务顺序追加。关键设计点：**同一个人可以出现多次**。因为这张表记录的是“这一轮谁坐了哪个位置”，不是“来过哪些人”。所以 `Mia` 坐两次就有两条记录，`getServedCount()` 返回的是服务人次而不是人数。题目要的“去重人数”是 P6 的事，用 `HashSet` 单独算，两个概念不混在一起。

`historyContains` 直接调用 `List.contains`，它内部用 `equals`，而 `Visitor.equals` 按 ID 比较，所以传一个“同 ID 但不同对象”的游客进来也能找到——这演示了为什么 P1 要重写 `equals`。

两种展示顺序都基于同一份历史，但都先复制一份再排序：

- `displayHistoryByAge()`：`List<Visitor> copy = new ArrayList<>(served); Collections.sort(copy);` 用 `Visitor.compareTo`；
- `displayHistoryByName()`：`Collections.sort(copy, new VisitorNameComparator());`

排序副本而不是原列表，是因为原列表的顺序本身就是“服务发生的顺序”，是有意义的数据；排序会破坏它，而且两种顺序会互相干扰。

### P5 运行一轮：模板方法（template method）

`Attraction.runCycle()` 声明为 `final`，固定了算法骨架：

```
1. 没有操作员？        → 打印原因，返回
2. isReadyToRun()？    → 子类规则，不满足就打印原因返回
3. 取 min(座位数, 排队人数) 个游客（FIFO）
4. 记进历史
5. cyclesRun++
6. 如果共享了 VisitorTally，就把本轮人数加进去
```

子类只实现第 2 步的规则（`isReadyToRun`），其余步骤由基类保证。为什么 `final`？因为“一轮运行”的流程对任何景点都一样，如果允许子类重写，就可能出现某个子类忘了检查操作员、或者忘了记历史——那是评分点，不能靠自觉。`final` 让流程不可更改，扩展点只有 `isReadyToRun()` 这个“钩子方法”，这正是模板方法模式的结构。

### P6 公园：`Map` 直接查找 + `HashSet` 去重

景点存在 `Map<String, Attraction>` 里，具体用 `LinkedHashMap`。它仍然是哈希表（按 ID 查找 O(1)，不是遍历），同时保留插入顺序，于是 `getAttractions()` 和 `reportSeats()` 的输出顺序是稳定的、可复现的——批改时每次运行看到的顺序一致。

`register` 拒绝 `null` 和重复 ID：同一个 ID 注册两次会让“按 ID 查找”失去意义，所以打印拒绝信息而不是覆盖。

`getDistinctVisitors()` 新建一个 `HashSet<Visitor>`，遍历每个景点的历史，把所有游客放进去。因为 `Visitor` 的 `equals`/`hashCode` 按 ID，同一个人出现多次只占一个元素。方法返回 `Set`，直接打印就是去重后的名单；`getDistinctVisitorCount()` 返回集合大小。

### P7 备份与恢复：文件格式是整个设计的关键

文件是纯文本、逗号分隔、**一行一条记录**，每行以记录类型开头：

```
PARK,Sunny Harbour Park
ATTRACTION,1001,Thunder Coaster,Ride,2,1
CLOSED,1001
OPERATOR,1001,5001,Ana Ruiz,34,Ride Operator
LINE,1001,7414,Leo Tan,17,Teen Pass,170
HISTORY,1001,7411,Mia Chen,12,Child Pass,140
```

几个设计决策：

1. **一行一条记录，而不是一整个景点写成一大段**。这样解析逻辑简单（每行独立处理），而且一行损坏只丢一行数据，别的景点照常恢复——这是 P7 评分里“优雅处理损坏文件”的核心。
2. **每行带类型前缀**。因为操作员、排队者、历史都关联到某个景点，必须先知道这行是什么才能决定怎么解析。恢复时遇到 `ATTRACTION` 就创建 Ride 或 Show 并放进 Map；后续的 `OPERATOR`/`LINE`/`HISTORY` 通过 `attractionId` 找到它。这也决定了**恢复的顺序**：景点记录必须写在关联记录之前，否则找不到宿主。保存时自然就是这个顺序（先写公园，再逐个景点写自身，然后写它的操作员、队列、历史）。
3. **`CLOSED` 单独一行**。只保存“开着”的景点会丢失状态：备份时过山车正在检查（关闭），恢复后却变成开着的，数据就不一致了。所以关闭状态单独记录，恢复时调用 `Ride` 里包级私有的 `restoreClosed()`。
4. **姓名不能有逗号**。既然用逗号分隔字段，姓名里出现逗号就会多切出一段，导致字段错位。处理方式有三种：转义、用别的分隔符、禁止。这里选了“禁止”，在 `Person`/`Attraction`/`Toilet` 的构造器里检查并抛异常——**在数据进入系统时就拒绝，而不是在保存时静默修改**，因为静默改写姓名比拒绝更糟，而且这样“保存”和“恢复”永远是对称的。
5. **两个方向都用 try-with-resources**。`PrintWriter(new FileWriter(...))` 和 `BufferedReader(new FileReader(...))` 都放在 try 的括号里，无论正常结束还是抛异常，文件都会关闭，不需要手写 `finally`。

异常处理策略：`save` 捕获 `IOException`，打印失败原因，返回 `false`；`load` **从不向外抛异常**：

- 文件不存在 → 打印 "Restore failed: ... does not exist."，返回一个空公园，程序继续；
- 某行字段不够、数字格式错、类型未知、引用了还没读到的景点 → 捕获 `RuntimeException`，打印 `WARNING: line N ... was skipped: <原因>`，继续读下一行；
- 其他 IO 错误 → 打印异常类名（不用系统自带的中文消息，避免控制台编码乱码）。

为什么用 `RuntimeException` 兜底？因为解析辅助方法（`number`、`needFields`、`attractionOf`）把各种格式问题统一转成 `IllegalArgumentException` 抛出，`load` 里一个 `catch` 就能覆盖所有“这一行坏了”的情况，不必为每种错误写一个 catch。这是“把异常转换成统一语义”的常见做法。

`AssignmentTwo.demoBackup` 把三种情况都演示了一遍：正常保存再读回（并逐字段比对，打印是否一致）、读一个不存在的文件、读一个故意写坏的文件（最后仍能恢复出其中的好记录）。

### P8 并发：`Runnable` + 线程池 + `synchronized`

`AttractionLoop implements Runnable`，构造时给一个景点和要跑的轮数，`run()` 里循环调用 `runCycle()`，每轮之间 `Thread.sleep(30)`。为什么要 sleep？因为不 sleep 的话每个任务瞬间跑完，线程池来不及切换，输出看起来像串行，演示不出“同时运行”。sleep 让两个线程的输出交错出现，这是并发的直观证据。

`AssignmentTwo` 用 `Executors.newFixedThreadPool(2)` 建一个 2 线程的池，提交 3 个任务（过山车 3 轮、摩天轮 2 轮、海豚表演 3 轮），然后：

```
pool.shutdown();                        // 不再接受新任务
pool.awaitTermination(30, TimeUnit.SECONDS);  // 等所有任务结束
```

为什么必须先 `shutdown` 再 `awaitTermination`？`awaitTermination` 只等待“池关闭后”的任务；不调用 `shutdown`，池一直开着，等待会超时。这是并发编程里很容易漏的一步。

共享总数放在 `VisitorTally` 里，两个方法都加 `synchronized`：

```
public synchronized void addServed(int visitors)
public synchronized int getTotalServed()
```

因为 `totalServed += visitors` 不是原子操作（读—改—写三步），两个线程同时执行可能丢失一次加法。加锁后，任意时刻只有一个线程在改这个计数器。演示最后做了一次**校验**：三个景点历史里的人数之和，必须等于共享计数器给出的总数（17 = 17），这才证明并发下没有丢数据。

`AttractionLoop` 里捕获 `InterruptedException` 后调用 `Thread.currentThread().interrupt()` 再 `return`：恢复中断标志，让上层知道“这个线程被要求停止了”，而不是把异常吞掉。

---

## 四、关键取舍一览

| 决策 | 理由 |
| --- | --- |
| `Person`、`Attraction` 用抽象类 | 二者都不可能单独存在；共享字段和流程只写一次 |
| `Inspectable` 用接口 | 过山车和厕所没有共同祖先，接口是唯一能统一“可检查”的方式 |
| `runCycle` 设为 `final` | 流程是评分点，不能让子类漏掉操作员检查或历史记录 |
| `Ride`/`Show` 只重写 `isReadyToRun` | 两者唯一真正的差别就是“什么时候可以运行” |
| 队列用 `LinkedList` | 只操作两端，头删 O(1)，无上限 |
| 历史用 `ArrayList` | 只追加和遍历，按下标访问快；同一个人可重复出现 |
| 公园用 `LinkedHashMap` | 哈希查找 O(1)，同时保留注册顺序使输出可复现 |
| 去重用 `HashSet` | `equals`/`hashCode` 按 ID，天然去重 |
| 备份一行一条记录 | 一行损坏只丢一行，恢复逻辑简单 |
| 姓名禁止逗号 | 逗号是字段分隔符；在入口拒绝优于保存时静默改写 |
| `load` 不抛异常 | 文件问题属于可预期输入，程序应继续运行并报告 |
| 计数器方法 `synchronized` | `+=` 非原子，防止并发丢更新 |
| 全部放在默认包 | 与课上示例一致，不使用未教的包机制 |

---

## 五、如何运行与查看结果

```bat
cd /d C:\Users\HP\Desktop\OOP\A2-25258541
javac -d bin src\*.java
java -cp bin AssignmentTwo
```

或者直接双击 `run-A2.bat`（它会先编译再运行，编译失败会停下并提示）。

运行后重点看这几处，正好对应评分点：

- PART 1：游客按年龄排序后的顺序；两条例外信息（字母 ID、200 岁）被拒绝；
- PART 2：同一个 `performInspection` 依次处理过山车和厕所；
- PART 3：每次 `serveNext` 取走的都是队首的人；
- PART 4：Zoe 出现两次；按年龄和按姓名两种顺序不同；`historyContains` 对“同 ID 不同对象”返回 `true`；
- PART 5：无操作员 → 拒绝；有操作员但空队 → 拒绝；关闭 → 拒绝；表演空场 → 仍算一轮；
- PART 6：`find("1002")` 一次命中；重复 ID 被拒绝；去重人数小于总服务人次；
- PART 7：`The restored park matches the saved park: true`；恢复后过山车仍是 CLOSED；缺失文件打印提示；损坏文件打印多条 WARNING 但仍恢复出好的景点；
- PART 8：两个线程的名字交替出现；最后 “Seats counted from the attractions: 17” 与 “Shared park total from VisitorTally: 17” 相等。

`console-output.txt` 是完整运行记录，可以直接作为作业证据。

---

## 六、常见疑问

**问：为什么 `Visitor` 可以比较，而 `Person` 不行？**
答：员工之间没有“按年龄排序”的需求，给 `Person` 加 `Comparable` 会强迫所有子类遵守同一个排序规则；排序需求只发生在游客身上，所以放在 `Visitor`。而“按姓名排序”是另一个维度的需求，用 `Comparator` 单独实现，不污染类的定义。

**问：为什么不用 `package`？**
答：课程示例都在默认包，引入包会影响运行命令（`java -cp bin xxx.AssignmentTwo`），而且作业没有要求。保持默认包能让“打开文件夹、编译、运行”三步最简单。

**问：为什么 `Toilet` 不继承 `Attraction`？**
答：它没有座位、队列、历史、轮数，继承会得到一堆用不上的字段和方法，还得被迫实现 `isReadyToRun`，属于“为了复用而错误建模”。接口只要求它实现“能被检查”这一件事，更准确。

**问：备份文件为什么要记录已运行轮数和历史？**
答：题目要求“保存整个公园的状态”。只保存景点本身的话，恢复出来的公园是空的；操作员、排队的人、服务过的记录都是状态的一部分，所以都要写。恢复后 `sameContent` 逐项比对，就是为了证明没有丢东西。

**问：并发部分为什么只有 3 个任务、每轮 sleep 30 毫秒？**
答：这是演示程序，不是压力测试。sleep 只为了让线程切换可见，任务数和轮数少，输出才读得懂。真正要证明的是“共享计数器在并发下不丢数据”，用最后的相等校验来证明即可。

**问：如果文件里某一行的景点 ID 在文件中根本没出现过，会怎样？**
答：`attractionOf` 会抛出“attraction X is not in the park”，`load` 捕获后打印该行的 WARNING 并跳过这一行，其余行照常恢复。所以坏行的影响被限制在它自己身上。
