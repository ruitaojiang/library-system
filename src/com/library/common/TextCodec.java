package com.library.common;

import java.net.URLDecoder;
import java.nio.charset.StandardCharsets;
import java.util.LinkedHashMap;
import java.util.Map;

/**
 * 轻量文本编解码工具，解决两件事：
 * <ol>
 *   <li>把任意字符串安全地写进"一行一条记录、字段用 | 分隔"的数据文件（转义 / 反转义）；</li>
 *   <li>解析 HTTP 请求中的 application/x-www-form-urlencoded 参数。</li>
 * </ol>
 * 有了它，整个项目无需引入任何第三方序列化库即可完成持久化与接口入参解析。
 */
public final class TextCodec {

    /** 数据文件的字段分隔符 */
    public static final char SEPARATOR = '|';

    private TextCodec() {
    }

    /**
     * 转义单个字段：把会破坏"单行 + | 分隔"结构的字符替换成转义序列。
     * 规则：\ -> \\ ，| -> \| ，换行 -> \n ，回车 -> \r 。
     */
    public static String escape(String raw) {
        if (raw == null || raw.isEmpty()) {
            return "";
        }
        StringBuilder sb = new StringBuilder(raw.length() + 8);
        for (int i = 0; i < raw.length(); i++) {
            char c = raw.charAt(i);
            switch (c) {
                case '\\':
                    sb.append("\\\\");
                    break;
                case '|':
                    sb.append("\\|");
                    break;
                case '\n':
                    sb.append("\\n");
                    break;
                case '\r':
                    sb.append("\\r");
                    break;
                default:
                    sb.append(c);
            }
        }
        return sb.toString();
    }

    /** 反转义：与 {@link #escape(String)} 互逆。 */
    public static String unescape(String text) {
        if (text == null || text.isEmpty()) {
            return "";
        }
        StringBuilder sb = new StringBuilder(text.length());
        for (int i = 0; i < text.length(); i++) {
            char c = text.charAt(i);
            if (c != '\\' || i == text.length() - 1) {
                sb.append(c);
                continue;
            }
            char next = text.charAt(++i);
            switch (next) {
                case 'n':
                    sb.append('\n');
                    break;
                case 'r':
                    sb.append('\r');
                    break;
                case '\\':
                    sb.append('\\');
                    break;
                case '|':
                    sb.append('|');
                    break;
                default:
                    // 未知转义序列原样保留，保证数据可读
                    sb.append('\\').append(next);
            }
        }
        return sb.toString();
    }

    /** 把一串原始字段拼成一行（自动转义）。 */
    public static String joinRow(String... fields) {
        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < fields.length; i++) {
            if (i > 0) {
                sb.append(SEPARATOR);
            }
            sb.append(escape(fields[i]));
        }
        return sb.toString();
    }

    /** 按未转义的 | 切分一行，并自动反转义。 */
    public static String[] splitRow(String line) {
        if (line == null || line.isEmpty()) {
            return new String[0];
        }
        java.util.List<String> fields = new java.util.ArrayList<>(8);
        StringBuilder cell = new StringBuilder();
        for (int i = 0; i < line.length(); i++) {
            char c = line.charAt(i);
            if (c == '\\' && i < line.length() - 1) {
                cell.append(c).append(line.charAt(++i));   // 保留转义序列，交给 unescape 处理
                continue;
            }
            if (c == SEPARATOR) {
                fields.add(unescape(cell.toString()));
                cell.setLength(0);
                continue;
            }
            cell.append(c);
        }
        fields.add(unescape(cell.toString()));
        return fields.toArray(new String[0]);
    }

    /**
     * 解析 urlencoded 字符串，例如 "keyword=java&page=2"。
     * 空串或 null 返回空 Map。
     */
    public static Map<String, String> parseParams(String encoded) {
        Map<String, String> params = new LinkedHashMap<>();
        if (encoded == null || encoded.isEmpty()) {
            return params;
        }
        for (String pair : encoded.split("&")) {
            if (pair.isEmpty()) {
                continue;
            }
            int idx = pair.indexOf('=');
            String key = idx < 0 ? pair : pair.substring(0, idx);
            String value = idx < 0 ? "" : pair.substring(idx + 1);
            params.put(decode(key), decode(value));
        }
        return params;
    }

    /** URL 解码（UTF-8），非法转义序列时按原文返回，避免抛异常打断请求。 */
    public static String decode(String text) {
        if (text == null || text.isEmpty()) {
            return "";
        }
        try {
            return URLDecoder.decode(text, StandardCharsets.UTF_8);
        } catch (IllegalArgumentException e) {
            return text;
        }
    }
}
