package com.library.service;

import com.library.model.Book;
import com.library.model.BorrowRecord;
import com.library.model.Reader;
import com.library.model.ReaderType;
import com.library.model.RecordStatus;
import com.library.repository.BookRepository;
import com.library.repository.BorrowRecordRepository;
import com.library.repository.ReaderRepository;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.TreeMap;

/**
 * 统计服务：为仪表盘与报表提供聚合数据。
 */
public class StatsService {

    private final BookRepository bookRepository;
    private final ReaderRepository readerRepository;
    private final BorrowRecordRepository recordRepository;

    public StatsService(BookRepository bookRepository,
                        ReaderRepository readerRepository,
                        BorrowRecordRepository recordRepository) {
        this.bookRepository = bookRepository;
        this.readerRepository = readerRepository;
        this.recordRepository = recordRepository;
    }

    /** 汇总概览 */
    public Stats overview() {
        Stats stats = new Stats();

        List<Book> books = bookRepository.findAll();
        stats.bookKinds = books.size();
        for (Book book : books) {
            stats.bookCopies += book.getTotal();
            stats.availableCopies += book.getAvailable();
        }

        stats.readerCount = readerRepository.size();

        List<BorrowRecord> records = recordRepository.findAll();
        stats.borrowTotal = records.size();
        Map<String, Integer> borrowTimes = new LinkedHashMap<>();
        for (BorrowRecord record : records) {
            borrowTimes.merge(record.getBookId(), 1, Integer::sum);
            if (!record.isReturned()) {
                stats.borrowingCount++;
                if (record.status() == RecordStatus.OVERDUE) {
                    stats.overdueCount++;
                }
            }
        }

        // 分类馆藏分布：按册数统计，使用 TreeMap 保证输出顺序稳定
        Map<String, Integer> categoryMap = new TreeMap<>();
        for (Book book : books) {
            String category = book.getCategory() == null || book.getCategory().trim().isEmpty()
                    ? "未分类" : book.getCategory().trim();
            categoryMap.merge(category, book.getTotal(), Integer::sum);
        }
        for (Map.Entry<String, Integer> entry : categoryMap.entrySet()) {
            stats.categories.add(new Stats.Item(entry.getKey(), entry.getValue()));
        }

        // 热门图书 TOP 5
        List<Map.Entry<String, Integer>> ranking = new ArrayList<>(borrowTimes.entrySet());
        ranking.sort((a, b) -> b.getValue() - a.getValue());
        for (int i = 0; i < Math.min(5, ranking.size()); i++) {
            Book book = bookRepository.findById(ranking.get(i).getKey());
            stats.topBooks.add(new Stats.Item(
                    book == null ? "（已删除）" : book.getTitle(),
                    ranking.get(i).getValue()));
        }

        // 读者类型分布
        Map<ReaderType, Integer> typeMap = new LinkedHashMap<>();
        for (ReaderType type : ReaderType.values()) {
            typeMap.put(type, 0);
        }
        for (Reader reader : readerRepository.findAll()) {
            typeMap.merge(reader.getType(), 1, Integer::sum);
        }
        for (Map.Entry<ReaderType, Integer> entry : typeMap.entrySet()) {
            stats.readerTypes.add(new Stats.Item(entry.getKey().getLabel(), entry.getValue()));
        }

        return stats;
    }
}
