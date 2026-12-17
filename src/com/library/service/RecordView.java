package com.library.service;

import com.library.model.Book;
import com.library.model.BorrowRecord;
import com.library.model.Reader;
import com.library.model.RecordStatus;

/**
 * 借阅记录视图：把借阅记录与图书、读者的关键信息组装在一起，供 CLI 与 Web 直接展示。
 * 这样展示层不需要再自己去查库，避免 N+1 查询散落在各处。
 */
public class RecordView {

    private final BorrowRecord record;
    private final Book book;
    private final Reader reader;

    public RecordView(BorrowRecord record, Book book, Reader reader) {
        this.record = record;
        this.book = book;
        this.reader = reader;
    }

    public BorrowRecord getRecord() {
        return record;
    }

    public String getId() {
        return record.getId();
    }

    public String getBookId() {
        return record.getBookId();
    }

    public String getBookTitle() {
        return book == null ? "（图书已删除）" : book.getTitle();
    }

    public String getBookIsbn() {
        return book == null ? "-" : book.getIsbn();
    }

    public String getReaderId() {
        return record.getReaderId();
    }

    public String getReaderName() {
        return reader == null ? "（读者已删除）" : reader.getName();
    }

    public String getBorrowDate() {
        return record.getBorrowDate();
    }

    public String getDueDate() {
        return record.getDueDate();
    }

    public String getReturnDate() {
        return record.isReturned() ? record.getReturnDate() : "";
    }

    public RecordStatus getStatus() {
        return record.status();
    }

    public String getStatusText() {
        return record.status().getLabel();
    }

    public int getRenewCount() {
        return record.getRenewCount();
    }

    public double getFine() {
        return record.getFine();
    }

    public long getOverdueDays() {
        return record.overdueDays();
    }

    /** 是否可以归还 */
    public boolean isReturnable() {
        return !record.isReturned();
    }

    /** 是否可以续借：未归还、未达续借上限、且未逾期 */
    public boolean isRenewable() {
        return !record.isReturned()
                && record.getRenewCount() < BorrowService.MAX_RENEW
                && record.status() != RecordStatus.OVERDUE;
    }
}
