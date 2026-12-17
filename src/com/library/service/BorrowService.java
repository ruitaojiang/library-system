package com.library.service;

import com.library.common.BusinessException;
import com.library.common.Dates;
import com.library.model.Book;
import com.library.model.BorrowRecord;
import com.library.model.Reader;
import com.library.model.RecordStatus;
import com.library.repository.BookRepository;
import com.library.repository.BorrowRecordRepository;
import com.library.repository.ReaderRepository;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

/**
 * 借阅业务服务：核心规则都在这里。
 * <ul>
 *   <li>借书：额度、库存、上架状态、逾期黑名单、重复借阅 多重校验；</li>
 *   <li>还书：自动计算逾期罚金并回补库存；</li>
 *   <li>续借：未逾期、未超次数时延长借期。</li>
 * </ul>
 */
public class BorrowService {

    /** 逾期罚金：每天 0.2 元 */
    public static final double FINE_PER_DAY = 0.2;

    /** 每次续借延长的天数 */
    public static final int RENEW_DAYS = 15;

    /** 最多续借次数 */
    public static final int MAX_RENEW = 1;

    private final BookRepository bookRepository;
    private final ReaderRepository readerRepository;
    private final BorrowRecordRepository recordRepository;

    public BorrowService(BookRepository bookRepository,
                         ReaderRepository readerRepository,
                         BorrowRecordRepository recordRepository) {
        this.bookRepository = bookRepository;
        this.readerRepository = readerRepository;
        this.recordRepository = recordRepository;
    }

    /**
     * 借书。
     *
     * @param readerKey 读者编号或手机号
     * @param bookKey   图书编号或 ISBN
     * @return 新建的借阅记录
     */
    public synchronized BorrowRecord borrow(String readerKey, String bookKey) {
        Reader reader = resolveReader(readerKey);
        Book book = resolveBook(bookKey);

        if (!reader.isEnabled()) {
            throw new BusinessException("读者【" + reader.getName() + "】已停用，无法借书");
        }
        if (!book.isEnabled()) {
            throw new BusinessException("《" + book.getTitle() + "》已下架，暂不可借");
        }
        if (book.getAvailable() <= 0) {
            throw new BusinessException("《" + book.getTitle() + "》可借册数为 0，请等待归还");
        }

        List<BorrowRecord> active = recordRepository.findActiveByReader(reader.getId());
        if (active.size() >= reader.maxBorrow()) {
            throw new BusinessException("已达到借阅上限（" + reader.maxBorrow() + " 册），请先归还部分图书");
        }
        for (BorrowRecord record : active) {
            if (record.status() == RecordStatus.OVERDUE) {
                throw new BusinessException("存在逾期未还记录（" + record.getId() + "），请先归还后再借阅");
            }
            if (record.getBookId().equalsIgnoreCase(book.getId())) {
                throw new BusinessException("该读者已借阅此书且尚未归还");
            }
        }

        LocalDate today = LocalDate.now();
        BorrowRecord record = new BorrowRecord();
        record.setId(recordRepository.nextId());
        record.setBookId(book.getId());
        record.setReaderId(reader.getId());
        record.setBorrowDate(today.format(Dates.DATE));
        record.setDueDate(today.plusDays(reader.loanDays()).format(Dates.DATE));
        record.setReturnDate("");
        record.setRenewCount(0);
        record.setFine(0);

        // 先扣库存再落记录：两步都走仓储的同步方法，避免出现"记录存在但库存没扣"的中间态
        book.setAvailable(book.getAvailable() - 1);
        bookRepository.save(book);
        recordRepository.save(record);
        return record;
    }

    /**
     * 还书：写入归还日期、结算罚金、回补可借库存。
     */
    public synchronized BorrowRecord returnBook(String recordId) {
        BorrowRecord record = recordRepository.findById(recordId);
        if (record == null) {
            throw new BusinessException("借阅记录不存在：" + recordId);
        }
        if (record.isReturned()) {
            throw new BusinessException("记录 " + record.getId() + " 已归还，无需重复操作");
        }
        record.setReturnDate(Dates.today());
        record.setFine(calcFine(record.overdueDays()));
        recordRepository.save(record);

        Book book = bookRepository.findById(record.getBookId());
        if (book != null) {
            book.setAvailable(Math.min(book.getTotal(), book.getAvailable() + 1));
            bookRepository.save(book);
        }
        return record;
    }

    /**
     * 续借：仅在未归还、未超次数、未逾期时可用。
     */
    public synchronized BorrowRecord renew(String recordId) {
        BorrowRecord record = recordRepository.findById(recordId);
        if (record == null) {
            throw new BusinessException("借阅记录不存在：" + recordId);
        }
        if (record.isReturned()) {
            throw new BusinessException("该记录已归还，无法续借");
        }
        if (record.getRenewCount() >= MAX_RENEW) {
            throw new BusinessException("已达到最大续借次数（" + MAX_RENEW + " 次）");
        }
        if (record.status() == RecordStatus.OVERDUE) {
            throw new BusinessException("图书已逾期，无法续借，请先归还并缴纳罚金");
        }
        LocalDate due = Dates.parse(record.getDueDate());
        if (due == null) {
            throw new BusinessException("该记录的应还日期异常，请联系管理员");
        }
        record.setDueDate(due.plusDays(RENEW_DAYS).format(Dates.DATE));
        record.setRenewCount(record.getRenewCount() + 1);
        recordRepository.save(record);
        return record;
    }

    /**
     * 记录查询。
     *
     * @param status  BORROWED / RETURNED / OVERDUE，空表示全部
     * @param keyword 图书名、ISBN、读者名、记录号模糊匹配
     */
    public List<RecordView> search(String status, String keyword) {
        String st = status == null ? "" : status.trim();
        String kw = keyword == null ? "" : keyword.trim().toLowerCase();
        List<RecordView> result = new ArrayList<>();
        for (BorrowRecord record : recordRepository.findAll()) {
            RecordView view = new RecordView(record,
                    bookRepository.findById(record.getBookId()),
                    readerRepository.findById(record.getReaderId()));
            if (!st.isEmpty() && !st.equalsIgnoreCase(view.getStatus().name())) {
                continue;
            }
            if (!kw.isEmpty()) {
                String haystack = (view.getBookTitle() + " " + view.getBookIsbn() + " "
                        + view.getReaderName() + " " + view.getId() + " " + record.getReaderId()).toLowerCase();
                if (!haystack.contains(kw)) {
                    continue;
                }
            }
            result.add(view);
        }
        // 记录号越大越新，倒序展示
        result.sort(Comparator.comparing(RecordView::getId).reversed());
        return result;
    }

    /** 逾期清单（未归还且已过应还日期） */
    public List<RecordView> overdue() {
        return search(RecordStatus.OVERDUE.name(), "");
    }

    /** 罚金计算：逾期天数 × 每日罚金，保留两位小数 */
    private static double calcFine(long overdueDays) {
        if (overdueDays <= 0) {
            return 0;
        }
        return Math.round(overdueDays * FINE_PER_DAY * 100.0) / 100.0;
    }

    private Reader resolveReader(String key) {
        if (key == null || key.trim().isEmpty()) {
            throw new BusinessException("请提供读者编号或手机号");
        }
        Reader reader = readerRepository.findById(key);
        if (reader == null) {
            reader = readerRepository.findByPhone(key);
        }
        if (reader == null) {
            throw new BusinessException("读者不存在：" + key);
        }
        return reader;
    }

    private Book resolveBook(String key) {
        if (key == null || key.trim().isEmpty()) {
            throw new BusinessException("请提供图书编号或 ISBN");
        }
        Book book = bookRepository.findById(key);
        if (book == null) {
            book = bookRepository.findByIsbn(key);
        }
        if (book == null) {
            throw new BusinessException("图书不存在：" + key);
        }
        return book;
    }
}
