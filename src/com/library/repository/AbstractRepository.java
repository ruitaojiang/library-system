package com.library.repository;

import com.library.common.FileStore;
import com.library.common.TextCodec;

import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;

/**
 * 仓储基类：封装"内存集合 + 单文件持久化"的通用逻辑。
 * <p>
 * 子类只需要实现三件事：如何从字段数组还原对象、如何把对象转成字段数组、如何取主键。
 * 所有对外的读写方法都加了 synchronized，保证 CLI 与 Web 并发访问时数据不串。
 *
 * @param <T> 领域对象类型
 */
public abstract class AbstractRepository<T> {

    /** 数据文件 */
    private final Path file;

    /** 文件头注释，说明字段含义 */
    private final String header;

    /** 内存数据 */
    private final List<T> items = new ArrayList<>();

    protected AbstractRepository(Path file, String header) {
        this.file = file;
        this.header = header;
        load();
    }

    /** 取主键 */
    protected abstract String idOf(T item);

    /** 字段数组 -> 对象 */
    protected abstract T fromFields(String[] fields);

    /** 对象 -> 字段数组 */
    protected abstract String[] toFields(T item);

    /** 从磁盘加载（文件不存在时视为空库） */
    private void load() {
        items.clear();
        for (String line : FileStore.readLines(file)) {
            String trimmed = line.trim();
            if (trimmed.isEmpty() || trimmed.startsWith("#")) {
                continue;
            }
            try {
                items.add(fromFields(TextCodec.splitRow(line)));
            } catch (RuntimeException e) {
                // 单行脏数据不应导致整个系统无法启动，跳过并给出提示
                System.err.println("[警告] 跳过无法解析的数据行：" + line);
            }
        }
    }

    /** 全量写回磁盘。数据量不大，全量覆盖最简单可靠。 */
    public synchronized void flush() {
        List<String> lines = new ArrayList<>(items.size() + 1);
        lines.add("# " + header);
        for (T item : items) {
            lines.add(TextCodec.joinRow(toFields(item)));
        }
        FileStore.writeLines(file, lines);
    }

    /** 查询全部（返回新列表，调用方增删元素不会影响仓库内部结构） */
    public synchronized List<T> findAll() {
        return new ArrayList<>(items);
    }

    /** 按主键查询，忽略大小写 */
    public synchronized T findById(String id) {
        if (id == null || id.trim().isEmpty()) {
            return null;
        }
        String key = id.trim();
        for (T item : items) {
            if (key.equalsIgnoreCase(idOf(item))) {
                return item;
            }
        }
        return null;
    }

    /** 新增或更新：按主键判断，存在则替换，不存在则追加，然后立即落盘 */
    public synchronized void save(T item) {
        String id = idOf(item);
        for (int i = 0; i < items.size(); i++) {
            if (id.equalsIgnoreCase(idOf(items.get(i)))) {
                items.set(i, item);
                flush();
                return;
            }
        }
        items.add(item);
        flush();
    }

    /** 按主键删除 */
    public synchronized boolean remove(String id) {
        for (int i = 0; i < items.size(); i++) {
            if (id != null && id.equalsIgnoreCase(idOf(items.get(i)))) {
                items.remove(i);
                flush();
                return true;
            }
        }
        return false;
    }

    /** 记录条数 */
    public synchronized int size() {
        return items.size();
    }

    /**
     * 生成下一个业务编号：前缀 + 4 位序号，如 B0007。
     * 取现有编号中的最大数字 + 1，删除数据后不会与前缀冲突。
     */
    protected synchronized String nextId(String prefix) {
        int max = 0;
        for (T item : items) {
            String id = idOf(item);
            if (id == null || !id.toUpperCase().startsWith(prefix)) {
                continue;
            }
            String digits = id.substring(prefix.length()).replaceAll("\\D+", "");
            if (!digits.isEmpty()) {
                max = Math.max(max, Integer.parseInt(digits));
            }
        }
        return String.format("%s%04d", prefix, max + 1);
    }
}
