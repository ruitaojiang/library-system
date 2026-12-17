package com.library.model;

import com.library.common.Values;

/**
 * 图书实体。
 * <p>
 * 字段顺序即数据文件 books.dat 的列顺序，{@link #toFields()} / {@link #fromFields(String[])} 严格对应：
 * 编号|ISBN|书名|作者|出版社|分类|价格|总册数|可借册数|位置|是否上架|录入时间
 */
public class Book {

    /** 系统内部编号，如 B0001 */
    private String id;

    /** ISBN 或自编条码，业务上唯一 */
    private String isbn;

    private String title;
    private String author;
    private String publisher;
    private String category;

    /** 定价（元） */
    private double price;

    /** 馆藏总册数 */
    private int total;

    /** 当前可借册数，等于 total - 在借册数 */
    private int available;

    /** 馆藏位置，如 A区-03排 */
    private String location;

    /** 是否上架（下架后不可借） */
    private boolean enabled = true;

    /** 录入时间 */
    private String createdAt = "";

    public Book() {
    }

    /** 当前在借册数 */
    public int borrowedCount() {
        return Math.max(total - available, 0);
    }

    /** 状态文案，用于列表展示 */
    public String statusText() {
        if (!enabled) {
            return "已下架";
        }
        return available > 0 ? "可借" : "已借完";
    }

    /** 转成数据文件的一行字段 */
    public String[] toFields() {
        return new String[]{
                id, isbn, title, author, publisher, category,
                String.valueOf(price), String.valueOf(total), String.valueOf(available),
                location, String.valueOf(enabled), createdAt
        };
    }

    /** 从数据文件的一行字段还原对象 */
    public static Book fromFields(String[] fields) {
        Book book = new Book();
        book.id = Values.str(fields, 0);
        book.isbn = Values.str(fields, 1);
        book.title = Values.str(fields, 2);
        book.author = Values.str(fields, 3);
        book.publisher = Values.str(fields, 4);
        book.category = Values.str(fields, 5);
        book.price = Values.toDouble(Values.str(fields, 6), 0);
        book.total = Values.toInt(Values.str(fields, 7), 0);
        book.available = Values.toInt(Values.str(fields, 8), book.total);
        book.location = Values.str(fields, 9);
        book.enabled = Values.toBool(Values.str(fields, 10));
        book.createdAt = Values.str(fields, 11);
        return book;
    }

    public String getId() {
        return id;
    }

    public void setId(String id) {
        this.id = id;
    }

    public String getIsbn() {
        return isbn;
    }

    public void setIsbn(String isbn) {
        this.isbn = isbn;
    }

    public String getTitle() {
        return title;
    }

    public void setTitle(String title) {
        this.title = title;
    }

    public String getAuthor() {
        return author;
    }

    public void setAuthor(String author) {
        this.author = author;
    }

    public String getPublisher() {
        return publisher;
    }

    public void setPublisher(String publisher) {
        this.publisher = publisher;
    }

    public String getCategory() {
        return category;
    }

    public void setCategory(String category) {
        this.category = category;
    }

    public double getPrice() {
        return price;
    }

    public void setPrice(double price) {
        this.price = price;
    }

    public int getTotal() {
        return total;
    }

    public void setTotal(int total) {
        this.total = total;
    }

    public int getAvailable() {
        return available;
    }

    public void setAvailable(int available) {
        this.available = available;
    }

    public String getLocation() {
        return location;
    }

    public void setLocation(String location) {
        this.location = location;
    }

    public boolean isEnabled() {
        return enabled;
    }

    public void setEnabled(boolean enabled) {
        this.enabled = enabled;
    }

    public String getCreatedAt() {
        return createdAt;
    }

    public void setCreatedAt(String createdAt) {
        this.createdAt = createdAt;
    }

    @Override
    public String toString() {
        return "[" + id + "] " + title + " / " + author;
    }
}
