package com.library.service;

import com.library.common.BusinessException;
import com.library.common.Checks;
import com.library.common.Dates;
import com.library.model.Reader;
import com.library.model.ReaderType;
import com.library.repository.BorrowRecordRepository;
import com.library.repository.ReaderRepository;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

/**
 * 读者业务服务：读者档案的增删改查与启停用。
 */
public class ReaderService {

    private final ReaderRepository readerRepository;
    private final BorrowRecordRepository recordRepository;

    public ReaderService(ReaderRepository readerRepository, BorrowRecordRepository recordRepository) {
        this.readerRepository = readerRepository;
        this.recordRepository = recordRepository;
    }

    /** 组合查询：关键字（姓名/编号/手机号/邮箱） */
    public List<Reader> search(String keyword) {
        String kw = keyword == null ? "" : keyword.trim().toLowerCase();
        List<Reader> result = new ArrayList<>();
        for (Reader reader : readerRepository.findAll()) {
            boolean matched = kw.isEmpty()
                    || contains(reader.getName(), kw)
                    || contains(reader.getId(), kw)
                    || contains(reader.getPhone(), kw)
                    || contains(reader.getEmail(), kw);
            if (matched) {
                result.add(reader);
            }
        }
        result.sort(Comparator.comparing(Reader::getId));
        return result;
    }

    /** 按编号取读者 */
    public Reader get(String id) {
        Reader reader = readerRepository.findById(id);
        if (reader == null) {
            throw new BusinessException("读者不存在：" + id);
        }
        return reader;
    }

    /** 按编号或手机号解析读者，方便柜台操作 */
    public Reader resolve(String key) {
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

    /** 新增读者 */
    public Reader create(Reader input) {
        Checks.requireText(input.getName(), "读者姓名不能为空");
        Reader reader = new Reader();
        reader.setId(readerRepository.nextId());
        reader.setName(input.getName().trim());
        reader.setType(input.getType() == null ? ReaderType.PUBLIC : input.getType());
        reader.setPhone(trim(input.getPhone()));
        reader.setEmail(trim(input.getEmail()));
        reader.setEnabled(true);
        reader.setRegisteredAt(Dates.now());
        readerRepository.save(reader);
        return reader;
    }

    /** 修改读者档案（类型变化会即时影响可借额度与借期） */
    public Reader update(String id, Reader input) {
        Reader reader = get(id);
        Checks.requireText(input.getName(), "读者姓名不能为空");
        reader.setName(input.getName().trim());
        reader.setType(input.getType() == null ? reader.getType() : input.getType());
        reader.setPhone(trim(input.getPhone()));
        reader.setEmail(trim(input.getEmail()));
        readerRepository.save(reader);
        return reader;
    }

    /** 删除读者：仍有未归还图书时拒绝删除 */
    public void delete(String id) {
        Reader reader = get(id);
        if (recordRepository.hasActiveByReader(reader.getId())) {
            throw new BusinessException("读者【" + reader.getName() + "】还有未归还的图书，请先处理归还");
        }
        readerRepository.remove(reader.getId());
    }

    /** 启用 / 停用切换 */
    public String toggleEnabled(String id) {
        Reader reader = get(id);
        reader.setEnabled(!reader.isEnabled());
        readerRepository.save(reader);
        return reader.isEnabled() ? "已启用" : "已停用";
    }

    /** 该读者当前在借册数（用于展示额度） */
    public int borrowingCount(String readerId) {
        return recordRepository.findActiveByReader(readerId).size();
    }

    private static boolean contains(String source, String lowercaseKeyword) {
        return source != null && source.toLowerCase().contains(lowercaseKeyword);
    }

    private static String trim(String text) {
        return text == null ? "" : text.trim();
    }
}
