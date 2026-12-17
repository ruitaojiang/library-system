package com.library.common;

import java.io.BufferedReader;
import java.io.FileDescriptor;
import java.io.FileOutputStream;
import java.io.InputStreamReader;
import java.io.PrintStream;
import java.nio.charset.Charset;

/**
 * 控制台编码适配。
 * <p>
 * 为什么需要它：Java 的 System.out / System.in 使用的字符集在不同 JDK 与平台上并不一致。
 * 在中文 Windows 上，控制台通常工作在 GBK(936) 代码页，而 JDK 18 起 JVM 默认编码已改为 UTF-8，
 * 于是 CLI 里手输的中文会被按 UTF-8 解码成乱码，甚至连菜单都选不对，看起来就像"启动失败"。
 * <p>
 * 这里的策略是：**以控制台真实使用的编码为准**，依次探测
 * <ol>
 *   <li>{@code sun.stdout.encoding}：JDK 17 起在 Windows 控制台下由 JVM 设置；</li>
 *   <li>{@code native.encoding}：JDK 18 起提供，表示操作系统原生编码；</li>
 *   <li>{@code Charset.defaultCharset()}：兜底。</li>
 * </ol>
 * 探测到之后，把 System.out / System.err 重新包装成该编码，并让 CLI 用它读取 System.in，
 * 这样无论用户是 GBK 控制台还是 {@code chcp 65001} 之后的 UTF-8 控制台，输入输出都能对齐。
 * <p>
 * 文件读写不走这里：数据文件始终用 UTF-8（见 {@link FileStore}），与平台无关。
 */
public final class ConsoleIo {

    /** 探测到的控制台编码 */
    private static final Charset CONSOLE_CHARSET = detect();

    private ConsoleIo() {
    }

    /** 控制台编码 */
    public static Charset charset() {
        return CONSOLE_CHARSET;
    }

    /**
     * 让 System.out / System.err 使用控制台真实编码。
     * 在 main 方法最开始调用一次即可。
     */
    public static void install() {
        System.out.flush();
        System.err.flush();
        System.setOut(new PrintStream(new FileOutputStream(FileDescriptor.out), true, CONSOLE_CHARSET));
        System.setErr(new PrintStream(new FileOutputStream(FileDescriptor.err), true, CONSOLE_CHARSET));
    }

    /** 按控制台编码读取标准输入 */
    public static BufferedReader reader() {
        return new BufferedReader(new InputStreamReader(System.in, CONSOLE_CHARSET));
    }

    private static Charset detect() {
        Charset charset = byName(System.getProperty("sun.stdout.encoding"));
        if (charset != null) {
            return charset;
        }
        charset = byName(System.getProperty("native.encoding"));
        if (charset != null) {
            return charset;
        }
        return Charset.defaultCharset();
    }

    private static Charset byName(String name) {
        if (name == null || name.trim().isEmpty()) {
            return null;
        }
        try {
            return Charset.forName(name.trim());
        } catch (RuntimeException e) {
            // 不认识的编码名（个别终端会给出怪值）直接跳过，交给下一级兜底
            return null;
        }
    }
}
