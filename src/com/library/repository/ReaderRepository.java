package com.library.repository;

import com.library.model.Reader;

import java.nio.file.Path;

/**
 * 读者仓储：readers.dat
 */
public class ReaderRepository extends AbstractRepository<Reader> {

    public ReaderRepository(Path dataDir) {
        super(dataDir.resolve("readers.dat"),
                "读者数据（编号|姓名|类型|手机号|邮箱|是否启用|注册时间）");
    }

    @Override
    protected String idOf(Reader reader) {
        return reader.getId();
    }

    @Override
    protected Reader fromFields(String[] fields) {
        return Reader.fromFields(fields);
    }

    @Override
    protected String[] toFields(Reader reader) {
        return reader.toFields();
    }

    /** 生成下一个读者编号 */
    public String nextId() {
        return nextId("R");
    }

    /** 按手机号查找，方便柜台用手机号代替编号操作 */
    public synchronized Reader findByPhone(String phone) {
        if (phone == null || phone.trim().isEmpty()) {
            return null;
        }
        String key = phone.trim();
        for (Reader reader : findAll()) {
            if (key.equalsIgnoreCase(reader.getPhone())) {
                return reader;
            }
        }
        return null;
    }
}
