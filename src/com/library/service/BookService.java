package com.library.service;

import com.library.common.BusinessException;
import com.library.common.Checks;
import com.library.common.Dates;
import com.library.model.Book;
import com.library.repository.BookRepository;
import com.library.repository.BorrowRecordRepository;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

/**
 * 图书业务服务：负责图书的增删改查与上下架，并把校验规则集中在这里。
 */
public class BookService {

    private final BookRepository bookRepository;
    private final BorrowRecordRepository recordRepository;

    public BookService(BookRepository bookRepository, BorrowRecordRepository recordRepository) {
        this.bookRepository = bookRepository;
        this.recordRepository = recordRepository;
    }

    /**
     * 组合查询：关键字（书名/作者/ISBN/出版社，忽略大小写）+ 分类。
     * 任一参数为空表示该条件不参与过滤。
     */
    public List<Book> search(String keyword, String category) {
        String kw = keyword == null ? "" : keyword.trim().toLowerCase();
        String cat = category == null ? "" : category.trim();
        List<Book> result = new ArrayList<>();
        for (Book book : bookRepository.findAll()) {
            boolean keywordMatched = kw.isEmpty()
                    || contains(book.getTitle(), kw)
                    || contains(book.getAuthor(), kw)
                    || contains(book.getIsbn(), kw)
                    || contains(book.getPublisher(), kw);
            boolean categoryMatched = cat.isEmpty() || cat.equals(book.getCategory());
            if (keywordMatched && categoryMatched) {
                result.add(book);
            }
        }
        result.sort(Comparator.comparing(Book::getId));
        return result;
    }

    /** 按编号取图书，不存在则抛业务异常 */
    public Book get(String id) {
        Book book = bookRepository.findById(id);
        if (book == null) {
            throw new BusinessException("图书不存在：" + id);
        }
        return book;
    }

    /** 新增图书：编号自动生成，可借册数初始等于总册数 */
    public Book create(Book input) {
        validate(input, null);
        Book book = new Book();
        book.setId(bookRepository.nextId());
        book.setIsbn(input.getIsbn().trim());
        book.setTitle(input.getTitle().trim());
        book.setAuthor(trim(input.getAuthor()));
        book.setPublisher(trim(input.getPublisher()));
        book.setCategory(input.getCategory() == null || input.getCategory().trim().isEmpty()
                ? "未分类" : input.getCategory().trim());
        book.setPrice(input.getPrice());
        book.setTotal(input.getTotal());
        book.setAvailable(input.getTotal());
        book.setLocation(trim(input.getLocation()));
        book.setEnabled(true);
        book.setCreatedAt(Dates.now());
        bookRepository.save(book);
        return book;
    }

    /**
     * 修改图书。
     * 注意库存联动：已借出的册数不能凭空减少，因此新总册数必须 >= 当前在借册数。
     */
    public Book update(String id, Book input) {
        Book book = get(id);
        validate(input, book.getId());

        int borrowed = book.borrowedCount();
        if (input.getTotal() < borrowed) {
            throw new BusinessException("总册数不能小于当前在借册数（已借出 " + borrowed + " 册）");
        }

        book.setIsbn(input.getIsbn().trim());
        book.setTitle(input.getTitle().trim());
        book.setAuthor(trim(input.getAuthor()));
        book.setPublisher(trim(input.getPublisher()));
        book.setCategory(input.getCategory() == null || input.getCategory().trim().isEmpty()
                ? "未分类" : input.getCategory().trim());
        book.setPrice(input.getPrice());
        book.setTotal(input.getTotal());
        book.setAvailable(input.getTotal() - borrowed);   // 保持在借册数不变，重算可借册数
        book.setLocation(trim(input.getLocation()));
        bookRepository.save(book);
        return book;
    }

    /** 删除图书：仍有未归还记录时拒绝删除，避免借阅数据悬空 */
    public void delete(String id) {
        Book book = get(id);
        if (recordRepository.hasActiveByBook(book.getId())) {
            throw new BusinessException("《" + book.getTitle() + "》还有未归还的借阅记录，请先处理归还");
        }
        bookRepository.remove(book.getId());
    }

    /** 上架 / 下架切换，返回切换后的状态文案 */
    public String toggleEnabled(String id) {
        Book book = get(id);
        book.setEnabled(!book.isEnabled());
        bookRepository.save(book);
        return book.isEnabled() ? "已上架" : "已下架";
    }

    /** 现有分类列表 */
    public List<String> categories() {
        return bookRepository.categories();
    }

    /** 校验图书入参 */
    private void validate(Book input, String selfId) {
        if (input == null) {
            throw new BusinessException("图书信息不能为空");
        }
        Checks.requireText(input.getTitle(), "书名不能为空");
        Checks.requireText(input.getIsbn(), "ISBN / 条码不能为空");
        if (input.getTotal() < 1) {
            throw new BusinessException("馆藏总册数至少为 1");
        }
        if (input.getPrice() < 0) {
            throw new BusinessException("定价不能为负数");
        }
        Book sameIsbn = bookRepository.findByIsbn(input.getIsbn().trim());
        if (sameIsbn != null && (selfId == null || !sameIsbn.getId().equalsIgnoreCase(selfId))) {
            throw new BusinessException("ISBN 已被占用：" + input.getIsbn() + "（" + sameIsbn.getTitle() + "）");
        }
    }

    private static boolean contains(String source, String lowercaseKeyword) {
        return source != null && source.toLowerCase().contains(lowercaseKeyword);
    }

    private static String trim(String text) {
        return text == null ? "" : text.trim();
    }
}
