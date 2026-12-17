package com.library.model;

import com.library.common.Values;

/**
 * 读者实体。
 * <p>
 * 字段顺序即数据文件 readers.dat 的列顺序：
 * 编号|姓名|类型|手机号|邮箱|是否启用|注册时间
 */
public class Reader {

    /** 读者编号，如 R0001 */
    private String id;

    private String name;

    /** 读者类型，决定可借数量与借期 */
    private ReaderType type = ReaderType.PUBLIC;

    private String phone;
    private String email;

    /** 是否启用（停用后不能借书，用于挂失等场景） */
    private boolean enabled = true;

    private String registeredAt = "";

    public Reader() {
    }

    /** 该读者最多可同时借阅的册数 */
    public int maxBorrow() {
        return type == null ? ReaderType.PUBLIC.getMaxBorrow() : type.getMaxBorrow();
    }

    /** 该读者的借期天数 */
    public int loanDays() {
        return type == null ? ReaderType.PUBLIC.getLoanDays() : type.getLoanDays();
    }

    public String statusText() {
        return enabled ? "正常" : "已停用";
    }

    public String[] toFields() {
        return new String[]{
                id, name, type == null ? ReaderType.PUBLIC.name() : type.name(),
                phone, email, String.valueOf(enabled), registeredAt
        };
    }

    public static Reader fromFields(String[] fields) {
        Reader reader = new Reader();
        reader.id = Values.str(fields, 0);
        reader.name = Values.str(fields, 1);
        reader.type = ReaderType.of(Values.str(fields, 2));
        reader.phone = Values.str(fields, 3);
        reader.email = Values.str(fields, 4);
        reader.enabled = Values.toBool(Values.str(fields, 5));
        reader.registeredAt = Values.str(fields, 6);
        return reader;
    }

    public String getId() {
        return id;
    }

    public void setId(String id) {
        this.id = id;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public ReaderType getType() {
        return type;
    }

    public void setType(ReaderType type) {
        this.type = type;
    }

    public String getPhone() {
        return phone;
    }

    public void setPhone(String phone) {
        this.phone = phone;
    }

    public String getEmail() {
        return email;
    }

    public void setEmail(String email) {
        this.email = email;
    }

    public boolean isEnabled() {
        return enabled;
    }

    public void setEnabled(boolean enabled) {
        this.enabled = enabled;
    }

    public String getRegisteredAt() {
        return registeredAt;
    }

    public void setRegisteredAt(String registeredAt) {
        this.registeredAt = registeredAt;
    }

    @Override
    public String toString() {
        return "[" + id + "] " + name + "（" + (type == null ? "" : type.getLabel()) + "）";
    }
}
