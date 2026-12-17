package com.library.web;

import com.library.AppInfo;
import com.library.service.AppContext;
import com.sun.net.httpserver.HttpExchange;
import com.sun.net.httpserver.HttpHandler;
import com.sun.net.httpserver.HttpServer;

import java.io.IOException;
import java.io.OutputStream;
import java.net.InetSocketAddress;
import java.nio.charset.StandardCharsets;
import java.util.concurrent.Executors;

/**
 * 内嵌 Web 服务。
 * <p>
 * 使用 JDK 自带的 com.sun.net.httpserver（JDK 8 起就随 JDK 一起发布），
 * 因此不需要 Tomcat / Spring / Jetty 等任何第三方容器，双击脚本即可起服务。
 * <p>
 * 路由划分：
 * <ul>
 *   <li>/            -> 单页界面（HTML 内嵌在 Page 类中）</li>
 *   <li>/api/*       -> JSON 接口（见 {@link ApiHandler}）</li>
 * </ul>
 */
public class WebServer {

    private final AppContext context;
    private final int port;
    private HttpServer server;

    public WebServer(AppContext context, int port) {
        this.context = context;
        this.port = port;
    }

    /** 启动服务并阻塞当前线程（Ctrl+C 结束） */
    public void start() {
        try {
            server = HttpServer.create(new InetSocketAddress(port), 0);
        } catch (IOException e) {
            System.err.println("启动失败：端口 " + port + " 可能已被占用，可通过 --port 指定其他端口");
            System.err.println("原因：" + e.getMessage());
            return;
        }

        server.createContext("/", new PageHandler());
        server.createContext("/api/", new ApiHandler(context));
        // 固定线程池：界面请求都很短，8 个线程足够，且避免无限制创建线程
        server.setExecutor(Executors.newFixedThreadPool(8));
        server.start();

        System.out.println();
        System.out.println("  +--------------------------------------------------+");
        System.out.println("  |            图  书  管  理  系  统                |");
        System.out.println("  |        Library Management System (Web)           |");
        System.out.println("  +--------------------------------------------------+");
        System.out.println("  v" + AppInfo.VERSION + "  by " + AppInfo.AUTHOR);
        System.out.println("  " + AppInfo.REPO_URL);
        System.out.println("  访问地址：http://localhost:" + port);
        System.out.println("  数据目录：" + context.getDataDir());
        System.out.println("  按 Ctrl+C 停止服务");
        System.out.println();
    }

    /** 停止服务 */
    public void stop() {
        if (server != null) {
            server.stop(0);
        }
    }

    /** 静态页面处理器：只提供内置的单页界面 */
    private static final class PageHandler implements HttpHandler {

        @Override
        public void handle(HttpExchange exchange) throws IOException {
            String path = exchange.getRequestURI().getPath();
            if ("/favicon.ico".equals(path)) {
                exchange.sendResponseHeaders(204, -1);
                exchange.close();
                return;
            }
            if (!"/".equals(path) && !"/index.html".equals(path)) {
                byte[] body = ("页面不存在：" + path).getBytes(StandardCharsets.UTF_8);
                exchange.getResponseHeaders().set("Content-Type", "text/plain; charset=utf-8");
                exchange.sendResponseHeaders(404, body.length);
                try (OutputStream out = exchange.getResponseBody()) {
                    out.write(body);
                }
                exchange.close();
                return;
            }
            byte[] body = Page.HTML.getBytes(StandardCharsets.UTF_8);
            exchange.getResponseHeaders().set("Content-Type", "text/html; charset=utf-8");
            exchange.getResponseHeaders().set("Cache-Control", "no-store");
            exchange.sendResponseHeaders(200, body.length);
            try (OutputStream out = exchange.getResponseBody()) {
                out.write(body);
            }
            exchange.close();
        }
    }
}
