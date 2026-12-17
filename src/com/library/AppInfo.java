package com.library;

/**
 * 应用元信息。
 * <p>
 * 作者、仓库地址、版本号等只在这里定义一次，
 * CLI 启动横幅、Web 服务横幅、页面页脚、帮助信息都从这里取值，
 * 避免同一份信息在多个文件里各写一遍、改一处漏一处。
 */
public final class AppInfo {

    /** 系统名称 */
    public static final String APP_NAME = "图书管理系统";

    /** 英文名 */
    public static final String APP_NAME_EN = "Library Management System";

    /** 版本号 */
    public static final String VERSION = "1.0.0";

    /** 作者 */
    public static final String AUTHOR = "Ruitao Jiang";

    /** 作者 / 项目主页 */
    public static final String REPO_URL = "https://github.com/ruitaojiang/library-system";

    private AppInfo() {
    }

    /** 单行版权声明，用于 CLI 横幅与页脚 */
    public static String copyright() {
        return "(c) 2026 " + AUTHOR + "  " + REPO_URL;
    }
}
