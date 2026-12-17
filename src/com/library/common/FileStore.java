package com.library.common;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.util.ArrayList;
import java.util.List;

/**
 * 简单的行式文件存储工具。
 * <p>
 * 数据量在"几千条"级别，因此采用最朴素可靠的策略：整文件读入内存，变更后全量写回。
 * 写回时先写临时文件再原子替换，避免写到一半断电导致数据文件残缺。
 */
public final class FileStore {

    private FileStore() {
    }

    /** 读取全部文本行（UTF-8）。文件不存在时返回空列表，不报错。 */
    public static List<String> readLines(Path file) {
        List<String> lines = new ArrayList<>();
        if (file == null || !Files.exists(file)) {
            return lines;
        }
        try {
            lines.addAll(Files.readAllLines(file, StandardCharsets.UTF_8));
        } catch (IOException e) {
            throw new BusinessException("读取数据文件失败：" + file + "，原因：" + e.getMessage(), e);
        }
        return lines;
    }

    /** 全量写入文本行（UTF-8），自动创建父目录，并做"写临时文件 -> 原子替换"。 */
    public static void writeLines(Path file, List<String> lines) {
        Path tmp = file.resolveSibling(file.getFileName().toString() + ".tmp");
        try {
            Path parent = file.toAbsolutePath().getParent();
            if (parent != null) {
                Files.createDirectories(parent);
            }
            Files.write(tmp, lines, StandardCharsets.UTF_8);
        } catch (IOException e) {
            throw new BusinessException("写入数据文件失败：" + file + "，原因：" + e.getMessage(), e);
        }
        try {
            Files.move(tmp, file, StandardCopyOption.REPLACE_EXISTING, StandardCopyOption.ATOMIC_MOVE);
        } catch (IOException atomicMoveFailed) {
            // 少数文件系统（如部分网络盘）不支持原子移动，退化为普通覆盖
            try {
                Files.move(tmp, file, StandardCopyOption.REPLACE_EXISTING);
            } catch (IOException e) {
                throw new BusinessException("保存数据文件失败：" + file + "，原因：" + e.getMessage(), e);
            }
        }
    }
}
