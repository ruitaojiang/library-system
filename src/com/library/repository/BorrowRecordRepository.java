package com.library.repository;

import com.library.model.BorrowRecord;

import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;

/**
 * 借阅记录仓储：records.dat
 * 除通用 CRUD 外，提供借阅业务常用的几类查询。
 */
public class BorrowRecordRepository extends AbstractRepository<BorrowRecord> {

    public BorrowRecordRepository(Path dataDir) {
        super(dataDir.resolve("records.dat"),
                "借阅记录（记录号|图书编号|读者编号|借出日期|应还日期|归还日期|续借次数|罚金）");
    }

    @Override
    protected String idOf(BorrowRecord record) {
        return record.getId();
    }

    @Override
    protected BorrowRecord fromFields(String[] fields) {
        return BorrowRecord.fromFields(fields);
    }

    @Override
    protected String[] toFields(BorrowRecord record) {
        return record.toFields();
    }

    /** 生成下一个记录号 */
    public String nextId() {
        return nextId("L");
    }

    /** 某读者所有"未归还"的记录 */
    public synchronized List<BorrowRecord> findActiveByReader(String readerId) {
        List<BorrowRecord> result = new ArrayList<>();
        for (BorrowRecord record : findAll()) {
            if (!record.isReturned() && record.getReaderId().equalsIgnoreCase(readerId)) {
                result.add(record);
            }
        }
        return result;
    }

    /** 某图书是否存在"未归还"的记录（删除图书前校验用） */
    public synchronized boolean hasActiveByBook(String bookId) {
        for (BorrowRecord record : findAll()) {
            if (!record.isReturned() && record.getBookId().equalsIgnoreCase(bookId)) {
                return true;
            }
        }
        return false;
    }

    /** 某读者是否有"未归还"的记录（删除读者前校验用） */
    public synchronized boolean hasActiveByReader(String readerId) {
        return !findActiveByReader(readerId).isEmpty();
    }

    /** 某读者是否正在借阅某本书且未归还 */
    public synchronized boolean hasActive(String readerId, String bookId) {
        for (BorrowRecord record : findActiveByReader(readerId)) {
            if (record.getBookId().equalsIgnoreCase(bookId)) {
                return true;
            }
        }
        return false;
    }
}
