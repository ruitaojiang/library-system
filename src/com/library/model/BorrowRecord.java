package com.library.model;

import com.library.common.Dates;
import com.library.common.Values;

import java.time.LocalDate;

/**
 * 借阅记录实体。
 * <p>
 * 字段顺序即数据文件 records.dat 的列顺序：
 * 记录号|图书编号|读者编号|借出日期|应还日期|归还日期|续借次数|罚金
 * <p>
 * 注意：归还日期为空表示"尚未归还"；借阅状态不落盘，由 {@link #status()} 实时推导。
 */
public class BorrowRecord {

    /** 记录号，如 L0001 */
    private String id;

    private String bookId;
    private String readerId;

    /** 借出日期 yyyy-MM-dd */
    private String borrowDate = "";

    /** 应还日期 yyyy-MM-dd */
    private String dueDate = "";

    /** 归还日期 yyyy-MM-dd，未归还时为空串 */
    private String returnDate = "";

    /** 已续借次数 */
    private int renewCount;

    /** 归还时结算的逾期罚金（元） */
    private double fine;

    public BorrowRecord() {
    }

    /** 是否已归还 */
    public boolean isReturned() {
        return returnDate != null && !returnDate.isEmpty();
    }

    /** 借阅状态：已归还 / 已逾期 / 借阅中 */
    public RecordStatus status() {
        if (isReturned()) {
            return RecordStatus.RETURNED;
        }
        LocalDate due = Dates.parse(dueDate);
        if (due != null && due.isBefore(LocalDate.now())) {
            return RecordStatus.OVERDUE;
        }
        return RecordStatus.BORROWED;
    }

    /**
     * 逾期天数：
     * 已归还的按"归还日期 - 应还日期"计算，未归还的按"今天 - 应还日期"计算；未逾期返回 0。
     */
    public long overdueDays() {
        LocalDate due = Dates.parse(dueDate);
        if (due == null) {
            return 0;
        }
        LocalDate end = isReturned() ? Dates.parse(returnDate) : LocalDate.now();
        if (end == null) {
            end = LocalDate.now();
        }
        long days = Dates.daysBetween(due, end);
        return Math.max(days, 0);
    }

    public String[] toFields() {
        return new String[]{
                id, bookId, readerId, borrowDate, dueDate, returnDate,
                String.valueOf(renewCount), String.valueOf(fine)
        };
    }

    public static BorrowRecord fromFields(String[] fields) {
        BorrowRecord record = new BorrowRecord();
        record.id = Values.str(fields, 0);
        record.bookId = Values.str(fields, 1);
        record.readerId = Values.str(fields, 2);
        record.borrowDate = Values.str(fields, 3);
        record.dueDate = Values.str(fields, 4);
        record.returnDate = Values.str(fields, 5);
        record.renewCount = Values.toInt(Values.str(fields, 6), 0);
        record.fine = Values.toDouble(Values.str(fields, 7), 0);
        return record;
    }

    public String getId() {
        return id;
    }

    public void setId(String id) {
        this.id = id;
    }

    public String getBookId() {
        return bookId;
    }

    public void setBookId(String bookId) {
        this.bookId = bookId;
    }

    public String getReaderId() {
        return readerId;
    }

    public void setReaderId(String readerId) {
        this.readerId = readerId;
    }

    public String getBorrowDate() {
        return borrowDate;
    }

    public void setBorrowDate(String borrowDate) {
        this.borrowDate = borrowDate;
    }

    public String getDueDate() {
        return dueDate;
    }

    public void setDueDate(String dueDate) {
        this.dueDate = dueDate;
    }

    public String getReturnDate() {
        return returnDate;
    }

    public void setReturnDate(String returnDate) {
        this.returnDate = returnDate;
    }

    public int getRenewCount() {
        return renewCount;
    }

    public void setRenewCount(int renewCount) {
        this.renewCount = renewCount;
    }

    public double getFine() {
        return fine;
    }

    public void setFine(double fine) {
        this.fine = fine;
    }
}
