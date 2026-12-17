package com.library.service;

import com.library.common.BusinessException;
import com.library.common.Dates;
import com.library.model.Book;
import com.library.model.Reader;
import com.library.model.ReaderType;
import com.library.repository.BookRepository;
import com.library.repository.BorrowRecordRepository;
import com.library.repository.ReaderRepository;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;

/**
 * 应用上下文：负责组装"仓储 -> 服务"，是整个系统的装配中心。
 * <p>
 * CLI 与 Web 两种入口都从这里拿到相同的服务实例，因此两种界面共享同一套业务规则与同一份数据。
 */
public final class AppContext {

    private final Path dataDir;
    private final BookRepository bookRepository;
    private final ReaderRepository readerRepository;
    private final BorrowRecordRepository recordRepository;
    private final BookService bookService;
    private final ReaderService readerService;
    private final BorrowService borrowService;
    private final StatsService statsService;

    private AppContext(Path dataDir,
                       BookRepository bookRepository,
                       ReaderRepository readerRepository,
                       BorrowRecordRepository recordRepository) {
        this.dataDir = dataDir;
        this.bookRepository = bookRepository;
        this.readerRepository = readerRepository;
        this.recordRepository = recordRepository;
        this.bookService = new BookService(bookRepository, recordRepository);
        this.readerService = new ReaderService(readerRepository, recordRepository);
        this.borrowService = new BorrowService(bookRepository, readerRepository, recordRepository);
        this.statsService = new StatsService(bookRepository, readerRepository, recordRepository);
    }

    /**
     * 创建上下文。
     *
     * @param dataDir       数据目录，不存在会自动创建
     * @param withDemoData  是否在空库时写入演示数据，方便第一次运行就能看到效果
     */
    public static AppContext create(Path dataDir, boolean withDemoData) {
        try {
            Files.createDirectories(dataDir);
        } catch (IOException e) {
            throw new BusinessException("无法创建数据目录：" + dataDir + "，原因：" + e.getMessage(), e);
        }
        BookRepository bookRepository = new BookRepository(dataDir);
        ReaderRepository readerRepository = new ReaderRepository(dataDir);
        BorrowRecordRepository recordRepository = new BorrowRecordRepository(dataDir);

        AppContext context = new AppContext(dataDir, bookRepository, readerRepository, recordRepository);
        if (withDemoData) {
            context.seedDemoData();
        }
        return context;
    }

    /** 空库时写入一批演示数据（图书 + 读者 + 一条借阅记录），仅在首次运行时生效 */
    private void seedDemoData() {
        if (bookRepository.size() > 0 || readerRepository.size() > 0) {
            return;
        }
        createDemoBook("9787111636663", "Java 核心技术 卷I", "Cay S. Horstmann", "机械工业出版社",
                "计算机", 149.00, 5, "A区-01排");
        createDemoBook("9787111267768", "深入理解 Java 虚拟机", "周志明", "机械工业出版社",
                "计算机", 99.00, 3, "A区-02排");
        createDemoBook("9787111407010", "算法导论（第3版）", "Thomas H. Cormen", "机械工业出版社",
                "计算机", 128.00, 2, "A区-02排");
        createDemoBook("9787115216878", "代码整洁之道", "Robert C. Martin", "人民邮电出版社",
                "计算机", 59.00, 4, "A区-03排");
        createDemoBook("9787508647357", "人类简史", "尤瓦尔·赫拉利", "中信出版社",
                "历史", 68.00, 3, "C区-01排");
        createDemoBook("9787536692930", "三体", "刘慈欣", "重庆出版社",
                "文学", 23.00, 6, "D区-05排");

        createDemoReader("张三", ReaderType.STUDENT, "13800000001", "zhangsan@example.com");
        createDemoReader("李四", ReaderType.TEACHER, "13800000002", "lisi@example.com");
        createDemoReader("王五", ReaderType.PUBLIC, "13800000003", "wangwu@example.com");

        // 造一条真实的借阅记录，让首页统计不为 0
        try {
            borrowService.borrow("R0001", "B0006");
        } catch (RuntimeException ignored) {
            // 演示数据失败不影响系统使用
        }
    }

    private void createDemoBook(String isbn, String title, String author, String publisher,
                                String category, double price, int total, String location) {
        Book book = new Book();
        book.setIsbn(isbn);
        book.setTitle(title);
        book.setAuthor(author);
        book.setPublisher(publisher);
        book.setCategory(category);
        book.setPrice(price);
        book.setTotal(total);
        book.setLocation(location);
        bookService.create(book);
    }

    private void createDemoReader(String name, ReaderType type, String phone, String email) {
        Reader reader = new Reader();
        reader.setName(name);
        reader.setType(type);
        reader.setPhone(phone);
        reader.setEmail(email);
        readerService.create(reader);
    }

    /** 数据目录（绝对路径） */
    public Path getDataDir() {
        return dataDir.toAbsolutePath();
    }

    /** 当前日期，界面上展示用 */
    public String today() {
        return Dates.today();
    }

    public BookService getBookService() {
        return bookService;
    }

    public ReaderService getReaderService() {
        return readerService;
    }

    public BorrowService getBorrowService() {
        return borrowService;
    }

    public StatsService getStatsService() {
        return statsService;
    }
}
