package com.library.common;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * 极简 JSON 输出工具：只负责"对象 -> JSON 文本"，不做解析。
 * <p>
 * Web 接口的请求体统一使用 application/x-www-form-urlencoded（由 {@link TextCodec} 解析），
 * 所以服务端只需要单向的序列化能力，几十行代码即可覆盖需求，无需第三方库。
 * 支持的输入类型：null、String、Number、Boolean、Map、Iterable、数组。
 */
public final class Json {

    private Json() {
    }

    /** 创建一个有序 Map，用于构造 JSON 对象。 */
    public static Map<String, Object> obj() {
        return new LinkedHashMap<>();
    }

    /** 创建一个 List，用于构造 JSON 数组。 */
    public static List<Object> arr() {
        return new ArrayList<>();
    }

    /** 序列化：任意支持的类型转成 JSON 文本。 */
    public static String toJson(Object value) {
        StringBuilder sb = new StringBuilder(128);
        write(value, sb);
        return sb.toString();
    }

    private static void write(Object value, StringBuilder sb) {
        if (value == null) {
            sb.append("null");
            return;
        }
        if (value instanceof String) {
            quote((String) value, sb);
            return;
        }
        if (value instanceof Number || value instanceof Boolean) {
            sb.append(value);
            return;
        }
        if (value instanceof Map) {
            sb.append('{');
            boolean first = true;
            for (Map.Entry<?, ?> entry : ((Map<?, ?>) value).entrySet()) {
                if (!first) {
                    sb.append(',');
                }
                first = false;
                quote(String.valueOf(entry.getKey()), sb);
                sb.append(':');
                write(entry.getValue(), sb);
            }
            sb.append('}');
            return;
        }
        if (value instanceof Iterable) {
            sb.append('[');
            boolean first = true;
            for (Object item : (Iterable<?>) value) {
                if (!first) {
                    sb.append(',');
                }
                first = false;
                write(item, sb);
            }
            sb.append(']');
            return;
        }
        if (value instanceof Object[]) {
            sb.append('[');
            Object[] array = (Object[]) value;
            for (int i = 0; i < array.length; i++) {
                if (i > 0) {
                    sb.append(',');
                }
                write(array[i], sb);
            }
            sb.append(']');
            return;
        }
        // 其余类型统一按字符串输出，保证不会因未知类型导致序列化失败
        quote(String.valueOf(value), sb);
    }

    /** 给字符串加引号并转义。 */
    public static String quote(String text) {
        StringBuilder sb = new StringBuilder(text.length() + 8);
        quote(text, sb);
        return sb.toString();
    }

    private static void quote(String text, StringBuilder sb) {
        sb.append('"');
        for (int i = 0; i < text.length(); i++) {
            char c = text.charAt(i);
            switch (c) {
                case '"':
                    sb.append("\\\"");
                    break;
                case '\\':
                    sb.append("\\\\");
                    break;
                case '\n':
                    sb.append("\\n");
                    break;
                case '\r':
                    sb.append("\\r");
                    break;
                case '\t':
                    sb.append("\\t");
                    break;
                default:
                    if (c < 0x20) {
                        sb.append(String.format("\\u%04x", (int) c));
                    } else {
                        sb.append(c);
                    }
            }
        }
        sb.append('"');
    }
}
