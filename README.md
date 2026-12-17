# 图书管理系统（纯 Java 实现）

> 作者：**Ruitao Jiang** · 仓库：<https://github.com/ruitaojiang/library-system> · 版本：v1.0.0

一套完整、可直接运行的图书管理示例系统：**零第三方依赖**，只用 JDK 标准库，JDK 17+ 环境下 `javac` 一条命令即可编译运行，Windows / Linux / macOS 通用。

同时提供两套界面，共享同一套业务规则与同一份数据：

- **CLI 命令行界面**：菜单式操作，适合服务器、终端、SSH 环境；
- **Web GUI 图形界面**：内置 HTTP 服务 + 单页前端，浏览器里完成全部操作。

![概览页](docs/web-dashboard.png)

## 一、环境要求

| 项目 | 要求 |
| --- | --- |
| JDK | 17 或更高（项目使用了文本块与 switch 表达式） |
| 第三方库 | 无（HTTP 服务用 JDK 自带 `com.sun.net.httpserver`，持久化用纯文本文件） |
| 操作系统 | Windows / Linux / macOS 均可 |

## 二、快速开始

```bash
# Linux / macOS
./run.sh                  # 命令行界面
./run.sh web              # Web 界面，浏览器打开 http://localhost:8080
./run.sh web --port 9000  # 指定端口

# Windows
run.bat
run.bat web
```

也可以手动编译运行（脚本内部做的就是这件事）：

```bash
mkdir -p out && find src -name "*.java" > sources.txt
javac -encoding UTF-8 -d out @sources.txt
java -cp out com.library.Main web
```

首次启动会自动在数据目录写入一批演示数据（6 本书、3 位读者、1 条借阅记录），
不需要演示数据时加 `--empty` 参数。

### 命令行参数

| 参数 | 说明 |
| --- | --- |
| `cli` | 启动命令行界面（默认） |
| `web` | 启动 Web 界面 |
| `-p`, `--port <端口>` | Web 监听端口，默认 8080 |
| `-d`, `--data <目录>` | 数据目录，默认 `./data` |
| `--empty` | 首次运行不写入演示数据 |
| `-v`, `--version` | 显示版本与作者信息 |
| `-h`, `--help` | 显示帮助 |

## 三、功能

### 图书管理
- 新增 / 修改 / 删除 / 上下架，按关键字（书名、作者、ISBN、出版社）与分类组合查询
- 多册库存管理：总册数与可借册数分离，借出自动扣减、归还自动回补
- ISBN 唯一性校验；修改总册数时不允许少于当前在借册数
- 有未归还记录的图书不允许删除

### 读者管理
- 读者档案增删改查、启停用（挂失场景）
- 三种读者类型，额度与借期不同：

| 类型 | 可借册数 | 借期 |
| --- | --- | --- |
| 学生 | 5 册 | 30 天 |
| 教师 | 10 册 | 60 天 |
| 社会读者 | 3 册 | 20 天 |

- 支持用「读者编号」或「手机号」借书
- 有未归还图书的读者不允许删除

### 借阅管理
- 借书：校验读者状态、借阅额度、图书上架状态、可借库存、重复借阅、逾期黑名单
- 还书：写归还日期、自动结算逾期罚金（0.2 元/天）、回补库存
- 续借：未逾期且未达上限（1 次）时可延长 15 天
- 记录查询：按状态（借阅中 / 已逾期 / 已归还）+ 关键字筛选
- 逾期清单

### 统计报表
- 图书种类、馆藏册数、可借册数、读者人数、借阅中、逾期、累计借阅
- 分类馆藏分布、热门图书 TOP5、读者类型分布（CLI 用字符柱状图，Web 用进度条）

![借阅管理](docs/web-records.png)

## 四、目录结构

```
library-system/
├── run.sh / run.bat                 # 一键编译启动脚本
├── src/com/library/
│   ├── Main.java                    # 入口：解析参数，选择 CLI 或 Web
│   ├── AppInfo.java                 # 版本 / 作者 / 仓库地址（单一数据源）
│   ├── common/                      # 通用基础能力（与业务无关）
│   │   ├── BusinessException.java   # 业务异常
│   │   ├── TextCodec.java           # 行式数据转义/反转义 + 表单参数解析
│   │   ├── FileStore.java           # 文件读写（临时文件 + 原子替换）
│   │   ├── Json.java                # 极简 JSON 序列化（只出不出入）
│   │   ├── Dates.java               # 日期工具
│   │   ├── Values.java              # 字段安全转换
│   │   └── Checks.java              # 参数校验
│   ├── model/                       # 领域模型
│   │   ├── Book.java                # 图书
│   │   ├── Reader.java              # 读者
│   │   ├── BorrowRecord.java        # 借阅记录
│   │   ├── ReaderType.java          # 读者类型（额度/借期规则）
│   │   └── RecordStatus.java        # 借阅状态
│   ├── repository/                  # 数据访问层
│   │   ├── AbstractRepository.java  # 通用"内存集合 + 单文件持久化"
│   │   ├── BookRepository.java
│   │   ├── ReaderRepository.java
│   │   └── BorrowRecordRepository.java
│   ├── service/                     # 业务服务层（规则集中在这里）
│   │   ├── AppContext.java          # 装配中心：仓储 -> 服务
│   │   ├── BookService.java
│   │   ├── ReaderService.java
│   │   ├── BorrowService.java       # 借/还/续借核心规则
│   │   ├── StatsService.java        # 统计聚合
│   │   ├── Stats.java               # 统计结果载体
│   │   └── RecordView.java          # 记录展示视图（记录 + 书名 + 读者名）
│   ├── cli/                         # 命令行界面
│   │   ├── LibraryCLI.java          # 菜单与交互
│   │   └── Table.java               # 中文对齐的表格渲染
│   └── web/                         # Web 界面
│       ├── WebServer.java           # 内嵌 HTTP 服务
│       ├── ApiHandler.java          # JSON 接口路由
│       └── Page.java                # 内嵌单页界面（HTML/CSS/JS）
├── data/                            # 运行时数据目录（首次运行自动创建）
│   ├── books.dat
│   ├── readers.dat
│   └── records.dat
└── docs/                            # 界面截图
```

分层关系：`界面层（cli / web）→ 服务层（service）→ 数据访问层（repository）→ 模型（model）`。
界面层不含业务判断，服务层不关心怎么展示，替换界面不会影响规则。

## 五、数据存储

数据落在 `data/` 下的三个纯文本文件，**一行一条记录、字段用 `|` 分隔**，可以直接用记事本或 Excel 打开查看，也便于备份和迁移：

```
# 图书数据（编号|ISBN|书名|作者|出版社|分类|价格|总册数|可借册数|位置|是否上架|录入时间）
B0001|9787111636663|Java 核心技术 卷I|Cay S. Horstmann|机械工业出版社|计算机|149.0|5|4|A区-01排|true|2026-12-17 14:05:27
```

几个实现细节：

- 字段里的 `\`、`|`、换行会被转义，因此书名含特殊符号也不会破坏文件结构；
- 写文件采用「先写 `.tmp` → 原子替换」，避免写入过程中断电导致数据残缺；
- 单行数据损坏只会被跳过并告警，不会让整个系统起不来；
- 借阅状态（借阅中/已逾期/已归还）**不落盘**，由「归还日期 + 应还日期」实时推导，从根上避免状态不一致。

## 六、Web 接口

所有接口统一 `POST` + `application/x-www-form-urlencoded`，响应统一为 `{"code":0,"msg":"ok","data":...}`（`code` 非 0 即业务失败，`msg` 为可直接展示的原因）。

| 接口 | 参数 | 说明 |
| --- | --- | --- |
| `/api/meta` | - | 数据目录、今日日期、分类列表、读者类型、数量概览 |
| `/api/stats` | - | 统计报表数据 |
| `/api/books` | `keyword`, `category` | 图书列表 |
| `/api/books/save` | `id`(空为新增), `isbn`, `title`, `author`, `publisher`, `category`, `price`, `total`, `location` | 新增 / 修改图书 |
| `/api/books/delete` | `id` | 删除图书 |
| `/api/books/toggle` | `id` | 上架 / 下架 |
| `/api/readers` | `keyword` | 读者列表 |
| `/api/readers/save` | `id`, `name`, `type`, `phone`, `email` | 新增 / 修改读者 |
| `/api/readers/delete` | `id` | 删除读者 |
| `/api/readers/toggle` | `id` | 启用 / 停用 |
| `/api/records` | `status`, `keyword` | 借阅记录（`status` 取 `BORROWED`/`OVERDUE`/`RETURNED`） |
| `/api/borrow` | `readerKey`, `bookKey` | 借书（读者编号/手机号 + 图书编号/ISBN） |
| `/api/return` | `recordId` | 还书 |
| `/api/renew` | `recordId` | 续借 |

示例：

```bash
curl -X POST http://localhost:8080/api/borrow \
     -d "readerKey=R0001&bookKey=9787536692930"
# {"code":0,"msg":"ok","data":{"id":"L0002",...,"dueDate":"2027-01-16"}}
```

## 七、设计要点

- **零依赖**：HTTP 服务使用 JDK 自带的 `com.sun.net.httpserver`；持久化用自实现的转义 + 行式文本；JSON 只做输出（请求参数走表单编码），因此不需要任何 JSON 解析库。
- **单一事实来源**：借阅规则只写在 `BorrowService`，CLI 与 Web 都调用它，不会出现两套逻辑各说各话。
- **并发安全**：仓储的读写方法都加了 `synchronized`，Web 多线程请求与 CLI 同时操作也不会写坏数据。
- **CLI 中文对齐**：`Table` 按「显示宽度」计算（中文占 2 列）并自动截断超长内容，各种终端下表格都不错位。
- **可扩展点**：新增字段只需改对应 model 的 `toFields/fromFields`（数据文件向后兼容，缺列按默认值处理）；新增读者类型只需在 `ReaderType` 里加一个枚举。

## 八、常见问题

**Windows 控制台中文乱码？**
`run.bat` 已执行 `chcp 65001` 并设置 `-Dfile.encoding=UTF-8`。如果用 `cmd` 手动运行，请先执行 `chcp 65001`；或改用 Windows Terminal / PowerShell。

**端口被占用？**
换端口启动：`./run.sh web --port 9000`。

**数据想放到别处？**
`./run.sh --data /path/to/data`，或启动时设置系统属性 `-Dlibrary.data=/path/to/data`。

**多人同时用？**
Web 模式适合局域网内多人使用（服务默认监听所有网卡，通过 `http://本机IP:8080` 访问）。
当前存储是基于文件的单机实现，若需要真正的多机部署，可把 `repository` 层替换成数据库实现，`service` 层与界面层无需改动。

## 九、作者

| 项目 | 信息 |
| --- | --- |
| 作者 | Ruitao Jiang |
| 仓库 | <https://github.com/ruitaojiang/library-system> |
| 版本 | v1.0.0 |

版本、作者与仓库地址集中定义在 `src/com/library/AppInfo.java`，CLI 启动横幅、`--version`、`--help`、Web 服务启动日志与页面页脚都引用同一份常量，改一处即可全局生效。

```
$ ./run.sh --version
图书管理系统 v1.0.0
作者：Ruitao Jiang
仓库：https://github.com/ruitaojiang/library-system
```

欢迎在仓库中提 Issue 与 Pull Request。
