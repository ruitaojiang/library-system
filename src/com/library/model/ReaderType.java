package com.library.model;

/**
 * 读者类型枚举。
 * 不同类型决定"最多能同时借几本"和"借期多长"，规则集中在这里，方便日后扩展。
 */
public enum ReaderType {

    /** 学生：最多 5 本，借期 30 天 */
    STUDENT("学生", 5, 30),

    /** 教师：最多 10 本，借期 60 天 */
    TEACHER("教师", 10, 60),

    /** 社会读者：最多 3 本，借期 20 天 */
    PUBLIC("社会读者", 3, 20);

    private final String label;
    private final int maxBorrow;
    private final int loanDays;

    ReaderType(String label, int maxBorrow, int loanDays) {
        this.label = label;
        this.maxBorrow = maxBorrow;
        this.loanDays = loanDays;
    }

    /** 中文名称 */
    public String getLabel() {
        return label;
    }

    /** 同时可借的最大册数 */
    public int getMaxBorrow() {
        return maxBorrow;
    }

    /** 借期天数 */
    public int getLoanDays() {
        return loanDays;
    }

    /** 容错解析：支持枚举名（STUDENT）、中文名（学生），无法识别时按社会读者处理。 */
    public static ReaderType of(String text) {
        if (text == null) {
            return PUBLIC;
        }
        String value = text.trim();
        for (ReaderType type : values()) {
            if (type.name().equalsIgnoreCase(value) || type.label.equals(value)) {
                return type;
            }
        }
        return PUBLIC;
    }
}
