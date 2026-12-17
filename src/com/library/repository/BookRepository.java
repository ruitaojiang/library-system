package com.library.repository;

import com.library.model.Book;

import java.nio.file.Path;
import java.util.ArrayList;
import java.util.Collections;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Set;

/**
 * 图书仓储：books.dat
 */
public class BookRepository extends AbstractRepository<Book> {

    public BookRepository(Path dataDir) {
        super(dataDir.resolve("books.dat"),
                "图书数据（编号|ISBN|书名|作者|出版社|分类|价格|总册数|可借册数|位置|是否上架|录入时间）");
    }

    @Override
    protected String idOf(Book book) {
        return book.getId();
    }

    @Override
    protected Book fromFields(String[] fields) {
        return Book.fromFields(fields);
    }

    @Override
    protected String[] toFields(Book book) {
        return book.toFields();
    }

    /** 按 ISBN / 条码精确查找（忽略大小写） */
    public synchronized Book findByIsbn(String isbn) {
        if (isbn == null || isbn.trim().isEmpty()) {
            return null;
        }
        String key = isbn.trim();
        for (Book book : findAll()) {
            if (key.equalsIgnoreCase(book.getIsbn())) {
                return book;
            }
        }
        return null;
    }

    /** 生成下一个图书编号 */
    public String nextId() {
        return nextId("B");
    }

    /** 现有图书的全部分类（去重、排序），用于下拉筛选 */
    public synchronized List<String> categories() {
        Set<String> set = new LinkedHashSet<>();
        for (Book book : findAll()) {
            String category = book.getCategory() == null ? "" : book.getCategory().trim();
            if (!category.isEmpty()) {
                set.add(category);
            }
        }
        List<String> result = new ArrayList<>(set);
        Collections.sort(result);
        return result;
    }
}
