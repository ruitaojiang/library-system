package com.library.cli;

import com.library.AppInfo;
import com.library.common.BusinessException;
import com.library.model.Book;
import com.library.model.BorrowRecord;
import com.library.model.Reader;
import com.library.model.ReaderType;
import com.library.model.RecordStatus;
import com.library.service.AppContext;
import com.library.service.BookService;
import com.library.service.BorrowService;
import com.library.service.RecordView;
import com.library.service.ReaderService;
import com.library.service.Stats;
import com.library.service.StatsService;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.util.ArrayList;
import java.util.List;

/**
 * 命令行界面（CLI）。
 * <p>
 * 只负责"读输入、调服务、打印结果"，所有业务规则都在 Service 层，
 * 这样 CLI 与 Web 才能共用同一套逻辑、同一份数据。
 */
public class LibraryCLI {

    private final AppContext context;
    private final BookService bookService;
    private final ReaderService readerService;
    private final BorrowService borrowService;
    private final StatsService statsService;
    private final BufferedReader input;

    /** 主循环开关，读取到流末尾时置为 false */
    private boolean running = true;

    public LibraryCLI(AppContext context) {
        this.context = context;
        this.bookService = context.getBookService();
        this.readerService = context.getReaderService();
        this.borrowService = context.getBorrowService();
        this.statsService = context.getStatsService();
        this.input = new BufferedReader(new InputStreamReader(System.in));
    }

    // ==================================================================
    // 主流程
    // ==================================================================

    /** 启动 CLI 主循环 */
    public void run() {
        printBanner();
        while (running) {
            System.out.println();
            System.out.println("================ 主菜单 ================");
            System.out.println("  1. 图书管理");
            System.out.println("  2. 读者管理");
            System.out.println("  3. 借阅管理");
            System.out.println("  4. 统计报表");
            System.out.println("  0. 退出系统");
            System.out.println("=======================================");
            String choice = readLine("请选择");
            if (!running) {
                break;
            }
            switch (choice) {
                case "1":
                    bookMenu();
                    break;
                case "2":
                    readerMenu();
                    break;
                case "3":
                    borrowMenu();
                    break;
                case "4":
                    statsMenu();
                    break;
                case "0":
                    running = false;
                    break;
                default:
                    warn("无效的菜单编号：" + choice);
            }
        }
        System.out.println();
        System.out.println("感谢使用，再见！");
        System.out.println(AppInfo.APP_NAME + " v" + AppInfo.VERSION
                + " · " + AppInfo.AUTHOR + " · " + AppInfo.REPO_URL);
    }

    private void printBanner() {
        System.out.println();
        System.out.println("  +--------------------------------------------------+");
        System.out.println("  |            图  书  管  理  系  统                |");
        System.out.println("  |        Library Management System (CLI)           |");
        System.out.println("  +--------------------------------------------------+");
        System.out.println("  v" + AppInfo.VERSION + "  by " + AppInfo.AUTHOR);
        System.out.println("  " + AppInfo.REPO_URL);
        System.out.println("  数据目录：" + context.getDataDir());
        System.out.println("  今日日期：" + context.today());
        System.out.println("  提示：各菜单输入 0 返回上一层，Ctrl+C 可随时退出");
    }

    // ==================================================================
    // 图书管理
    // ==================================================================

    private void bookMenu() {
        while (running) {
            System.out.println();
            System.out.println("--------------- 图书管理 ---------------");
            System.out.println("  1. 浏览全部图书");
            System.out.println("  2. 按关键字 / 分类查询");
            System.out.println("  3. 新增图书");
            System.out.println("  4. 修改图书");
            System.out.println("  5. 删除图书");
            System.out.println("  6. 上架 / 下架");
            System.out.println("  0. 返回主菜单");
            System.out.println("---------------------------------------");
            String choice = readLine("请选择");
            if (!running) {
                return;
            }
            try {
                switch (choice) {
                    case "1":
                        printBooks(bookService.search("", ""));
                        break;
                    case "2":
                        queryBooks();
                        break;
                    case "3":
                        addBook();
                        break;
                    case "4":
                        editBook();
                        break;
                    case "5":
                        deleteBook();
                        break;
                    case "6":
                        toggleBook();
                        break;
                    case "0":
                        return;
                    default:
                        warn("无效的菜单编号：" + choice);
                }
            } catch (BusinessException e) {
                warn(e.getMessage());
            }
        }
    }

    private void queryBooks() {
        String keyword = ask("关键字（书名/作者/ISBN/出版社）", "");
        String category = ask("分类（留空表示全部）", "");
        printBooks(bookService.search(keyword, category));
    }

    private void printBooks(List<Book> books) {
        if (books.isEmpty()) {
            info("没有符合条件的图书");
            return;
        }
        String[] headers = {"编号", "ISBN", "书名", "作者", "分类", "定价", "可借/总数", "位置", "状态"};
        List<String[]> rows = new ArrayList<>();
        for (Book book : books) {
            rows.add(new String[]{
                    book.getId(),
                    book.getIsbn(),
                    book.getTitle(),
                    book.getAuthor(),
                    book.getCategory(),
                    String.format("%.2f", book.getPrice()),
                    book.getAvailable() + "/" + book.getTotal(),
                    book.getLocation(),
                    book.statusText()
            });
        }
        System.out.println(Table.render(headers, rows));
        System.out.println("共 " + books.size() + " 条记录");
    }

    private void addBook() {
        System.out.println();
        System.out.println("--- 新增图书（ISBN 留空则放弃） ---");
        Book input = new Book();
        input.setIsbn(ask("ISBN / 条码", ""));
        if (input.getIsbn().isEmpty()) {
            info("已取消");
            return;
        }
        input.setTitle(ask("书名", ""));
        input.setAuthor(ask("作者", ""));
        input.setPublisher(ask("出版社", ""));
        input.setCategory(ask("分类", "未分类"));
        input.setPrice(askDouble("定价（元）", 0));
        input.setTotal(askInt("馆藏总册数", 1));
        input.setLocation(ask("馆藏位置", ""));

        Book created = bookService.create(input);
        success("新增成功，图书编号：" + created.getId() + "，可借 " + created.getAvailable() + " 册");
    }

    private void editBook() {
        String id = ask("请输入要修改的图书编号", "");
        if (id.isEmpty()) {
            return;
        }
        Book book = bookService.get(id);
        System.out.println("当前信息：" + book.getTitle() + " / " + book.getAuthor()
                + " / 总册数 " + book.getTotal() + " / 可借 " + book.getAvailable());
        System.out.println("（直接回车表示保持原值）");

        Book input = new Book();
        input.setIsbn(ask("ISBN / 条码", book.getIsbn()));
        input.setTitle(ask("书名", book.getTitle()));
        input.setAuthor(ask("作者", book.getAuthor()));
        input.setPublisher(ask("出版社", book.getPublisher()));
        input.setCategory(ask("分类", book.getCategory()));
        input.setPrice(askDouble("定价（元）", book.getPrice()));
        input.setTotal(askInt("馆藏总册数", book.getTotal()));
        input.setLocation(ask("馆藏位置", book.getLocation()));

        bookService.update(book.getId(), input);
        success("修改成功");
    }

    private void deleteBook() {
        String id = ask("请输入要删除的图书编号", "");
        if (id.isEmpty()) {
            return;
        }
        Book book = bookService.get(id);
        if (!confirm("确认删除《" + book.getTitle() + "》")) {
            info("已取消");
            return;
        }
        bookService.delete(book.getId());
        success("删除成功");
    }

    private void toggleBook() {
        String id = ask("请输入图书编号", "");
        if (id.isEmpty()) {
            return;
        }
        success("操作成功：" + bookService.toggleEnabled(id));
    }

    // ==================================================================
    // 读者管理
    // ==================================================================

    private void readerMenu() {
        while (running) {
            System.out.println();
            System.out.println("--------------- 读者管理 ---------------");
            System.out.println("  1. 浏览全部读者");
            System.out.println("  2. 查询读者");
            System.out.println("  3. 新增读者");
            System.out.println("  4. 修改读者");
            System.out.println("  5. 删除读者");
            System.out.println("  6. 启用 / 停用");
            System.out.println("  0. 返回主菜单");
            System.out.println("---------------------------------------");
            String choice = readLine("请选择");
            if (!running) {
                return;
            }
            try {
                switch (choice) {
                    case "1":
                        printReaders(readerService.search(""));
                        break;
                    case "2":
                        printReaders(readerService.search(ask("关键字（姓名/编号/手机号）", "")));
                        break;
                    case "3":
                        addReader();
                        break;
                    case "4":
                        editReader();
                        break;
                    case "5":
                        deleteReader();
                        break;
                    case "6":
                        toggleReader();
                        break;
                    case "0":
                        return;
                    default:
                        warn("无效的菜单编号：" + choice);
                }
            } catch (BusinessException e) {
                warn(e.getMessage());
            }
        }
    }

    private void printReaders(List<Reader> readers) {
        if (readers.isEmpty()) {
            info("没有符合条件的读者");
            return;
        }
        String[] headers = {"编号", "姓名", "类型", "手机号", "邮箱", "已借/上限", "状态"};
        List<String[]> rows = new ArrayList<>();
        for (Reader reader : readers) {
            rows.add(new String[]{
                    reader.getId(),
                    reader.getName(),
                    reader.getType().getLabel(),
                    reader.getPhone(),
                    reader.getEmail(),
                    readerService.borrowingCount(reader.getId()) + "/" + reader.maxBorrow(),
                    reader.statusText()
            });
        }
        System.out.println(Table.render(headers, rows));
        System.out.println("共 " + readers.size() + " 条记录");
    }

    private void addReader() {
        System.out.println();
        System.out.println("--- 新增读者（姓名留空则放弃） ---");
        Reader input = new Reader();
        input.setName(ask("姓名", ""));
        if (input.getName().isEmpty()) {
            info("已取消");
            return;
        }
        input.setType(askReaderType(1));
        input.setPhone(ask("手机号", ""));
        input.setEmail(ask("邮箱", ""));

        Reader created = readerService.create(input);
        success("新增成功，读者编号：" + created.getId()
                + "（可借 " + created.maxBorrow() + " 册，借期 " + created.loanDays() + " 天）");
    }

    private void editReader() {
        String id = ask("请输入要修改的读者编号", "");
        if (id.isEmpty()) {
            return;
        }
        Reader reader = readerService.get(id);
        System.out.println("当前信息：" + reader.getName() + " / " + reader.getType().getLabel()
                + " / " + reader.getPhone());
        System.out.println("（直接回车表示保持原值）");

        Reader input = new Reader();
        input.setName(ask("姓名", reader.getName()));
        input.setType(askReaderType(reader.getType().ordinal() + 1));
        input.setPhone(ask("手机号", reader.getPhone()));
        input.setEmail(ask("邮箱", reader.getEmail()));

        readerService.update(reader.getId(), input);
        success("修改成功");
    }

    private void deleteReader() {
        String id = ask("请输入要删除的读者编号", "");
        if (id.isEmpty()) {
            return;
        }
        Reader reader = readerService.get(id);
        if (!confirm("确认删除读者【" + reader.getName() + "】")) {
            info("已取消");
            return;
        }
        readerService.delete(reader.getId());
        success("删除成功");
    }

    private void toggleReader() {
        String id = ask("请输入读者编号", "");
        if (id.isEmpty()) {
            return;
        }
        success("操作成功：" + readerService.toggleEnabled(id));
    }

    /** 让用户选择读者类型：1 学生 / 2 教师 / 3 社会读者 */
    private ReaderType askReaderType(int defaultChoice) {
        System.out.println("读者类型：1-学生（5 册/30 天）  2-教师（10 册/60 天）  3-社会读者（3 册/20 天）");
        int choice = askInt("请选择读者类型", defaultChoice);
        switch (choice) {
            case 2:
                return ReaderType.TEACHER;
            case 3:
                return ReaderType.PUBLIC;
            default:
                return ReaderType.STUDENT;
        }
    }

    // ==================================================================
    // 借阅管理
    // ==================================================================

    private void borrowMenu() {
        while (running) {
            System.out.println();
            System.out.println("--------------- 借阅管理 ---------------");
            System.out.println("  1. 借书");
            System.out.println("  2. 还书");
            System.out.println("  3. 续借");
            System.out.println("  4. 借阅记录查询");
            System.out.println("  5. 逾期清单");
            System.out.println("  0. 返回主菜单");
            System.out.println("---------------------------------------");
            String choice = readLine("请选择");
            if (!running) {
                return;
            }
            try {
                switch (choice) {
                    case "1":
                        doBorrow();
                        break;
                    case "2":
                        doReturn();
                        break;
                    case "3":
                        doRenew();
                        break;
                    case "4":
                        queryRecords();
                        break;
                    case "5":
                        printRecords(borrowService.overdue(), "逾期清单");
                        break;
                    case "0":
                        return;
                    default:
                        warn("无效的菜单编号：" + choice);
                }
            } catch (BusinessException e) {
                warn(e.getMessage());
            }
        }
    }

    private void doBorrow() {
        String readerKey = ask("读者编号或手机号", "");
        if (readerKey.isEmpty()) {
            return;
        }
        String bookKey = ask("图书编号或 ISBN", "");
        if (bookKey.isEmpty()) {
            return;
        }
        BorrowRecord record = borrowService.borrow(readerKey, bookKey);
        success("借阅成功！记录号 " + record.getId()
                + "，借出日期 " + record.getBorrowDate()
                + "，应还日期 " + record.getDueDate());
    }

    private void doReturn() {
        List<RecordView> active = borrowService.search("BORROWED", "");
        active.addAll(borrowService.overdue());
        if (active.isEmpty()) {
            info("当前没有未归还的借阅记录");
            return;
        }
        printRecords(active, "当前在借清单");
        String recordId = ask("请输入要归还的记录号", "");
        if (recordId.isEmpty()) {
            return;
        }
        BorrowRecord record = borrowService.returnBook(recordId);
        success("归还成功！归还日期 " + record.getReturnDate());
        if (record.getFine() > 0) {
            info("该书已逾期 " + record.overdueDays() + " 天，应收罚金 "
                    + String.format("%.2f", record.getFine()) + " 元");
        }
    }

    private void doRenew() {
        String recordId = ask("请输入要续借的记录号", "");
        if (recordId.isEmpty()) {
            return;
        }
        BorrowRecord record = borrowService.renew(recordId);
        success("续借成功！新的应还日期 " + record.getDueDate()
                + "（已续借 " + record.getRenewCount() + " 次）");
    }

    private void queryRecords() {
        System.out.println("状态筛选：1-全部  2-借阅中  3-已归还  4-已逾期");
        int choice = askInt("请选择", 1);
        String status;
        switch (choice) {
            case 2:
                status = RecordStatus.BORROWED.name();
                break;
            case 3:
                status = RecordStatus.RETURNED.name();
                break;
            case 4:
                status = RecordStatus.OVERDUE.name();
                break;
            default:
                status = "";
        }
        String keyword = ask("关键字（书名/读者/记录号，可留空）", "");
        printRecords(borrowService.search(status, keyword), "借阅记录");
    }

    private void printRecords(List<RecordView> views, String title) {
        if (views.isEmpty()) {
            info(title + "：暂无数据");
            return;
        }
        String[] headers = {"记录号", "图书", "读者", "借出日期", "应还日期", "归还日期", "状态", "续借", "罚金"};
        List<String[]> rows = new ArrayList<>();
        for (RecordView view : views) {
            rows.add(new String[]{
                    view.getId(),
                    view.getBookTitle(),
                    view.getReaderName() + "(" + view.getReaderId() + ")",
                    view.getBorrowDate(),
                    view.getDueDate(),
                    view.getReturnDate(),
                    view.getStatusText(),
                    String.valueOf(view.getRenewCount()),
                    String.format("%.2f", view.getFine())
            });
        }
        System.out.println();
        System.out.println("【" + title + "】");
        System.out.println(Table.render(headers, rows));
        System.out.println("共 " + views.size() + " 条记录");
    }

    // ==================================================================
    // 统计报表
    // ==================================================================

    private void statsMenu() {
        Stats stats = statsService.overview();
        System.out.println();
        System.out.println("================ 统计报表 ================");
        System.out.println("  图书种类：" + stats.bookKinds + " 种");
        System.out.println("  馆藏册数：" + stats.bookCopies + " 册（可借 " + stats.availableCopies + " 册）");
        System.out.println("  读者人数：" + stats.readerCount + " 人");
        System.out.println("  借阅中　：" + stats.borrowingCount + " 笔（其中逾期 " + stats.overdueCount + " 笔）");
        System.out.println("  累计借阅：" + stats.borrowTotal + " 笔");

        System.out.println();
        System.out.println("  -- 分类馆藏分布 --");
        printItems(stats.categories, "册");

        System.out.println();
        System.out.println("  -- 热门图书 TOP5（按借阅次数） --");
        printItems(stats.topBooks, "次");

        System.out.println();
        System.out.println("  -- 读者类型分布 --");
        printItems(stats.readerTypes, "人");
        System.out.println("=========================================");
    }

    private void printItems(List<Stats.Item> items, String unit) {
        if (items.isEmpty()) {
            System.out.println("    （暂无数据）");
            return;
        }
        int max = 1;
        for (Stats.Item item : items) {
            max = Math.max(max, item.count);
        }
        for (Stats.Item item : items) {
            // 用字符方块画一个简易柱状图，纯控制台即可直观看出分布
            int blocks = Math.max(1, Math.round(item.count * 20f / max));
            StringBuilder bar = new StringBuilder();
            for (int i = 0; i < blocks; i++) {
                bar.append('#');
            }
            System.out.printf("    %-12s %-20s %d %s%n", item.name, bar, item.count, unit);
        }
    }

    // ==================================================================
    // 输入输出辅助
    // ==================================================================

    /** 读取一行输入；遇到流末尾（Ctrl+D 或管道输入结束）时关闭主循环。 */
    private String readLine(String prompt) {
        System.out.print(prompt + " > ");
        System.out.flush();
        try {
            String line = input.readLine();
            if (line == null) {
                running = false;
                return "";
            }
            return line.trim();
        } catch (IOException e) {
            running = false;
            return "";
        }
    }

    /** 带默认值的文本输入：直接回车表示采用默认值 */
    private String ask(String label, String defaultValue) {
        String hint = (defaultValue == null || defaultValue.isEmpty()) ? "" : " [" + defaultValue + "]";
        String value = readLine(label + hint);
        if (value.isEmpty()) {
            return defaultValue == null ? "" : defaultValue;
        }
        return value;
    }

    private int askInt(String label, int defaultValue) {
        while (true) {
            String value = ask(label, String.valueOf(defaultValue));
            try {
                return Integer.parseInt(value);
            } catch (NumberFormatException e) {
                if (!running) {
                    return defaultValue;
                }
                warn("请输入整数");
            }
        }
    }

    private double askDouble(String label, double defaultValue) {
        while (true) {
            String value = ask(label, defaultValue == 0 ? "0" : String.format("%.2f", defaultValue));
            try {
                return Double.parseDouble(value);
            } catch (NumberFormatException e) {
                if (!running) {
                    return defaultValue;
                }
                warn("请输入数字");
            }
        }
    }

    private boolean confirm(String message) {
        String value = readLine(message + "？（y/N）");
        return "y".equalsIgnoreCase(value) || "yes".equalsIgnoreCase(value);
    }

    private void info(String message) {
        System.out.println("[提示] " + message);
    }

    private void success(String message) {
        System.out.println("[成功] " + message);
    }

    private void warn(String message) {
        System.out.println("[错误] " + message);
    }
}
