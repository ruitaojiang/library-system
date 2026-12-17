package com.library.common;

/**
 * 数据文件字段解析工具。
 * 数据文件是纯文本，字段读出来都是字符串，这里集中做"安全转换"，
 * 转换失败时回退到默认值，保证单行脏数据不会让整个系统无法启动。
 */
public final class Values {

    private Values() {
    }

    /** 取第 index 个字段，越界或 null 时返回空串。 */
    public static String str(String[] fields, int index) {
        if (fields == null || index < 0 || index >= fields.length || fields[index] == null) {
            return "";
        }
        return fields[index];
    }

    public static int toInt(String text, int defaultValue) {
        if (text == null) {
            return defaultValue;
        }
        try {
            return Integer.parseInt(text.trim());
        } catch (NumberFormatException e) {
            return defaultValue;
        }
    }

    public static double toDouble(String text, double defaultValue) {
        if (text == null) {
            return defaultValue;
        }
        try {
            return Double.parseDouble(text.trim());
        } catch (NumberFormatException e) {
            return defaultValue;
        }
    }

    /** 解析布尔值，兼容 true/false、1/0、Y/N 三种写法。 */
    public static boolean toBool(String text) {
        if (text == null) {
            return false;
        }
        String value = text.trim();
        return "true".equalsIgnoreCase(value) || "1".equals(value) || "Y".equalsIgnoreCase(value);
    }
}
