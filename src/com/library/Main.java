package com.library;

import com.library.cli.LibraryCLI;
import com.library.common.BusinessException;
import com.library.common.ConsoleIo;
import com.library.service.AppContext;
import com.library.web.WebServer;

import java.nio.file.Path;
import java.nio.file.Paths;

/**
 * 程序总入口。
 * <p>
 * 用法：
 * <pre>
 *   java -cp out com.library.Main                 启动命令行界面（默认）
 *   java -cp out com.library.Main web             启动 Web 界面（默认 8080 端口）
 *   java -cp out com.library.Main web --port 9090 指定端口
 *   java -cp out com.library.Main --data D:/lib   指定数据目录
 *   java -cp out com.library.Main --empty         不写入演示数据
 * </pre>
 */
public final class Main {

    private Main() {
    }

    public static void main(String[] args) {
        // 先对齐控制台编码（中文 Windows 下控制台多为 GBK，而 JDK 18+ 默认 UTF-8），
        // 否则菜单与中文输入都会乱码，看起来就像"启动失败"
        ConsoleIo.install();

        String mode = "cli";
        int port = 8080;
        boolean withDemoData = true;
        Path dataDir = Paths.get(System.getProperty("library.data", "data"));

        for (int i = 0; i < args.length; i++) {
            String arg = args[i];
            switch (arg) {
                case "cli":
                case "--cli":
                    mode = "cli";
                    break;
                case "web":
                case "--web":
                    mode = "web";
                    break;
                case "-p":
                case "--port":
                    if (i + 1 < args.length) {
                        port = parsePort(args[++i], mode);
                    }
                    break;
                case "-d":
                case "--data":
                    if (i + 1 < args.length) {
                        dataDir = Paths.get(args[++i]);
                    }
                    break;
                case "--empty":
                    withDemoData = false;
                    break;
                case "-h":
                case "--help":
                    printHelp();
                    return;
                case "-v":
                case "--version":
                    printVersion();
                    return;
                default:
                    if (arg.startsWith("--port=")) {
                        port = parsePort(arg.substring("--port=".length()), mode);
                    } else if (arg.startsWith("--data=")) {
                        dataDir = Paths.get(arg.substring("--data=".length()));
                    } else {
                        System.err.println("未知参数：" + arg);
                        printHelp();
                        return;
                    }
            }
        }

        AppContext context;
        try {
            context = AppContext.create(dataDir, withDemoData);
        } catch (BusinessException e) {
            System.err.println("系统初始化失败：" + e.getMessage());
            return;
        }

        if ("web".equals(mode)) {
            new WebServer(context, port).start();
        } else {
            new LibraryCLI(context).run();
        }
    }

    private static int parsePort(String text, String mode) {
        try {
            int value = Integer.parseInt(text.trim());
            if (value < 1 || value > 65535) {
                throw new NumberFormatException("端口超出范围");
            }
            return value;
        } catch (NumberFormatException e) {
            System.err.println("端口参数无效：" + text + "，将使用默认端口 8080（模式：" + mode + "）");
            return 8080;
        }
    }

    private static void printVersion() {
        System.out.println(AppInfo.APP_NAME + " v" + AppInfo.VERSION);
        System.out.println("作者：" + AppInfo.AUTHOR);
        System.out.println("仓库：" + AppInfo.REPO_URL);
    }

    private static void printHelp() {
        System.out.println();
        System.out.println(AppInfo.APP_NAME + " v" + AppInfo.VERSION
                + " —— 纯 Java 实现，无任何第三方依赖");
        System.out.println("作者：" + AppInfo.AUTHOR + "   仓库：" + AppInfo.REPO_URL);
        System.out.println();
        System.out.println("用法：java -cp out com.library.Main [模式] [选项]");
        System.out.println();
        System.out.println("  模式：");
        System.out.println("    cli                启动命令行界面（默认）");
        System.out.println("    web                启动 Web 界面");
        System.out.println();
        System.out.println("  选项：");
        System.out.println("    -p, --port <端口>   Web 监听端口，默认 8080");
        System.out.println("    -d, --data <目录>   数据目录，默认 ./data");
        System.out.println("        --empty         首次运行时不写入演示数据");
        System.out.println("    -v, --version       显示版本与作者信息");
        System.out.println("    -h, --help          显示本帮助");
        System.out.println();
        System.out.println("示例：");
        System.out.println("    java -cp out com.library.Main web --port 9000");
        System.out.println("    java -cp out com.library.Main cli --data ./mydata");
        System.out.println();
    }
}
