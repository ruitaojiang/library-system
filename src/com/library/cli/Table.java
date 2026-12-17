package com.library.cli;

import java.util.List;

/**
 * 控制台表格渲染工具。
 * <p>
 * 两个关键处理：
 * <ol>
 *   <li>中文字符在终端里占 2 个字符宽度，按"显示宽度"补齐才能对齐；</li>
 *   <li>过长内容自动截断，避免一张表被撑爆、换行错位。</li>
 * </ol>
 * 边框使用 ASCII 字符，保证 Windows / Linux / macOS 各种终端与代码页下都能正常显示。
 */
public final class Table {

    /** 单列最大显示宽度，超过则截断 */
    private static final int MAX_COLUMN_WIDTH = 30;

    private Table() {
    }

    /**
     * 渲染表格文本。
     *
     * @param headers 表头
     * @param rows    数据行，每行长度应与表头一致（不足的按空处理）
     */
    public static String render(String[] headers, List<String[]> rows) {
        int cols = headers.length;
        int[] widths = new int[cols];
        for (int i = 0; i < cols; i++) {
            widths[i] = displayWidth(headers[i]);
        }
        for (String[] row : rows) {
            for (int i = 0; i < cols; i++) {
                widths[i] = Math.max(widths[i], displayWidth(cell(row, i)));
            }
        }
        for (int i = 0; i < cols; i++) {
            widths[i] = Math.min(widths[i], MAX_COLUMN_WIDTH);
        }

        StringBuilder sb = new StringBuilder();
        sb.append(line(widths)).append('\n');
        sb.append(rowLine(headers, widths)).append('\n');
        sb.append(line(widths)).append('\n');
        for (String[] row : rows) {
            sb.append(rowLine(row, widths)).append('\n');
        }
        sb.append(line(widths));
        return sb.toString();
    }

    private static String cell(String[] row, int index) {
        if (row == null || index >= row.length || row[index] == null) {
            return "";
        }
        return row[index];
    }

    /** 分隔线，如 +------+------+ */
    private static String line(int[] widths) {
        StringBuilder sb = new StringBuilder();
        sb.append('+');
        for (int width : widths) {
            for (int i = 0; i < width + 2; i++) {
                sb.append('-');
            }
            sb.append('+');
        }
        return sb.toString();
    }

    /** 数据行，如 | 内容 | 内容 | */
    private static String rowLine(String[] cells, int[] widths) {
        StringBuilder sb = new StringBuilder();
        sb.append('|');
        for (int i = 0; i < widths.length; i++) {
            sb.append(' ').append(pad(cell(cells, i), widths[i])).append(' ');
            sb.append('|');
        }
        return sb.toString();
    }

    /** 先截断再右侧补空格，使显示宽度正好等于目标宽度 */
    private static String pad(String text, int targetWidth) {
        String value = truncate(text == null ? "" : text, targetWidth);
        StringBuilder sb = new StringBuilder(value);
        int padding = targetWidth - displayWidth(value);
        for (int i = 0; i < padding; i++) {
            sb.append(' ');
        }
        return sb.toString();
    }

    /** 超宽时截断并用 .. 结尾 */
    private static String truncate(String text, int maxWidth) {
        if (displayWidth(text) <= maxWidth) {
            return text;
        }
        StringBuilder sb = new StringBuilder();
        int width = 0;
        for (int i = 0; i < text.length(); ) {
            int codePoint = text.codePointAt(i);
            int charWidth = charWidth(codePoint);
            if (width + charWidth > maxWidth - 2) {
                break;
            }
            sb.appendCodePoint(codePoint);
            width += charWidth;
            i += Character.charCount(codePoint);
        }
        return sb.append("..").toString();
    }

    /** 计算字符串在终端里的显示宽度 */
    public static int displayWidth(String text) {
        if (text == null) {
            return 0;
        }
        int width = 0;
        for (int i = 0; i < text.length(); ) {
            int codePoint = text.codePointAt(i);
            width += charWidth(codePoint);
            i += Character.charCount(codePoint);
        }
        return width;
    }

    /** 单个字符的显示宽度：CJK 及全角符号算 2，其余算 1 */
    private static int charWidth(int codePoint) {
        if (codePoint < 0x20) {
            return 0;
        }
        if (codePoint < 0x7F) {
            return 1;
        }
        if ((codePoint >= 0x1100 && codePoint <= 0x115F)
                || (codePoint >= 0x2E80 && codePoint <= 0xA4CF)
                || (codePoint >= 0xAC00 && codePoint <= 0xD7A3)
                || (codePoint >= 0xF900 && codePoint <= 0xFAFF)
                || (codePoint >= 0xFE30 && codePoint <= 0xFE6F)
                || (codePoint >= 0xFF00 && codePoint <= 0xFF60)
                || (codePoint >= 0xFFE0 && codePoint <= 0xFFE6)) {
            return 2;
        }
        return 1;
    }
}
