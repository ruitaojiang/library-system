package com.library.web;

import com.library.AppInfo;
import com.library.common.BusinessException;
import com.library.common.Json;
import com.library.common.TextCodec;
import com.library.model.Book;
import com.library.model.BorrowRecord;
import com.library.model.Reader;
import com.library.model.ReaderType;
import com.library.service.AppContext;
import com.library.service.BookService;
import com.library.service.BorrowService;
import com.library.service.RecordView;
import com.library.service.ReaderService;
import com.library.service.Stats;
import com.library.service.StatsService;
import com.sun.net.httpserver.HttpExchange;
import com.sun.net.httpserver.HttpHandler;

import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;

/**
 * JSON 接口处理器。
 * <p>
 * 约定：
 * <ul>
 *   <li>请求统一用 POST + application/x-www-form-urlencoded，参数解析交给 {@link TextCodec}；</li>
 *   <li>响应统一为 {"code":0,"msg":"ok","data":...}，code 非 0 表示业务失败；</li>
 *   <li>业务异常返回 HTTP 200 + code=1，前端只需看 code，避免把可预期错误当网络错误处理。</li>
 * </ul>
 */
public class ApiHandler implements HttpHandler {

    private final AppContext context;
    private final BookService bookService;
    private final ReaderService readerService;
    private final BorrowService borrowService;
    private final StatsService statsService;

    public ApiHandler(AppContext context) {
        this.context = context;
        this.bookService = context.getBookService();
        this.readerService = context.getReaderService();
        this.borrowService = context.getBorrowService();
        this.statsService = context.getStatsService();
    }

    @Override
    public void handle(HttpExchange exchange) throws IOException {
        try {
            Map<String, String> params = TextCodec.parseParams(exchange.getRequestURI().getRawQuery());
            if ("POST".equalsIgnoreCase(exchange.getRequestMethod())) {
                params.putAll(TextCodec.parseParams(readBody(exchange.getRequestBody())));
            }
            String path = exchange.getRequestURI().getPath();
            Object data = route(path, params);
            respond(exchange, ok(data));
        } catch (BusinessException e) {
            respond(exchange, fail(e.getMessage()));
        } catch (RuntimeException e) {
            respond(exchange, fail("服务器处理异常：" + e));
        } finally {
            exchange.close();
        }
    }

    /** 路由分发 */
    private Object route(String path, Map<String, String> p) {
        switch (path) {
            case "/api/meta":
                return meta();
            case "/api/stats":
                return statsToMap(statsService.overview());

            case "/api/books":
                return booksToMaps(bookService.search(p.get("keyword"), p.get("category")));
            case "/api/books/save":
                return saveBook(p);
            case "/api/books/delete":
                bookService.delete(p.get("id"));
                return "删除成功";
            case "/api/books/toggle":
                return bookService.toggleEnabled(p.get("id"));

            case "/api/readers":
                return readersToMaps(readerService.search(p.get("keyword")));
            case "/api/readers/save":
                return saveReader(p);
            case "/api/readers/delete":
                readerService.delete(p.get("id"));
                return "删除成功";
            case "/api/readers/toggle":
                return readerService.toggleEnabled(p.get("id"));

            case "/api/records":
                return recordsToMaps(borrowService.search(p.get("status"), p.get("keyword")));
            case "/api/borrow":
                return recordToMap(borrowService.borrow(p.get("readerKey"), p.get("bookKey")));
            case "/api/return":
                return recordToMap(borrowService.returnBook(p.get("recordId")));
            case "/api/renew":
                return recordToMap(borrowService.renew(p.get("recordId")));

            default:
                throw new BusinessException("未知接口：" + path);
        }
    }

    // ==================================================================
    // 接口实现
    // ==================================================================

    /** 页面初始化所需的元数据：版本与作者、数据目录、分类列表、读者类型、数量概览 */
    private Object meta() {
        Map<String, Object> map = Json.obj();
        map.put("version", AppInfo.VERSION);
        map.put("author", AppInfo.AUTHOR);
        map.put("repoUrl", AppInfo.REPO_URL);
        map.put("dataDir", context.getDataDir().toString());
        map.put("today", context.today());
        map.put("categories", bookService.categories());

        List<Object> types = Json.arr();
        for (ReaderType type : ReaderType.values()) {
            Map<String, Object> item = Json.obj();
            item.put("code", type.name());
            item.put("label", type.getLabel());
            item.put("maxBorrow", type.getMaxBorrow());
            item.put("loanDays", type.getLoanDays());
            types.add(item);
        }
        map.put("readerTypes", types);

        Stats stats = statsService.overview();
        map.put("bookKinds", stats.bookKinds);
        map.put("readerCount", stats.readerCount);
        return map;
    }

    private Object saveBook(Map<String, String> p) {
        Book input = new Book();
        input.setIsbn(text(p, "isbn"));
        input.setTitle(text(p, "title"));
        input.setAuthor(text(p, "author"));
        input.setPublisher(text(p, "publisher"));
        input.setCategory(text(p, "category"));
        input.setPrice(number(p, "price", 0));
        input.setTotal((int) number(p, "total", 1));
        input.setLocation(text(p, "location"));

        String id = text(p, "id");
        Book saved = id.isEmpty() ? bookService.create(input) : bookService.update(id, input);
        return bookToMap(saved);
    }

    private Object saveReader(Map<String, String> p) {
        Reader input = new Reader();
        input.setName(text(p, "name"));
        input.setType(ReaderType.of(text(p, "type")));
        input.setPhone(text(p, "phone"));
        input.setEmail(text(p, "email"));

        String id = text(p, "id");
        Reader saved = id.isEmpty() ? readerService.create(input) : readerService.update(id, input);
        return readerToMap(saved);
    }

    // ==================================================================
    // 实体 -> JSON 映射
    // ==================================================================

    private List<Object> booksToMaps(List<Book> books) {
        List<Object> list = Json.arr();
        for (Book book : books) {
            list.add(bookToMap(book));
        }
        return list;
    }

    private Map<String, Object> bookToMap(Book book) {
        Map<String, Object> map = Json.obj();
        map.put("id", book.getId());
        map.put("isbn", book.getIsbn());
        map.put("title", book.getTitle());
        map.put("author", book.getAuthor());
        map.put("publisher", book.getPublisher());
        map.put("category", book.getCategory());
        map.put("price", book.getPrice());
        map.put("total", book.getTotal());
        map.put("available", book.getAvailable());
        map.put("borrowed", book.borrowedCount());
        map.put("location", book.getLocation());
        map.put("enabled", book.isEnabled());
        map.put("statusText", book.statusText());
        map.put("createdAt", book.getCreatedAt());
        return map;
    }

    private List<Object> readersToMaps(List<Reader> readers) {
        List<Object> list = Json.arr();
        for (Reader reader : readers) {
            list.add(readerToMap(reader));
        }
        return list;
    }

    private Map<String, Object> readerToMap(Reader reader) {
        Map<String, Object> map = Json.obj();
        map.put("id", reader.getId());
        map.put("name", reader.getName());
        map.put("type", reader.getType().name());
        map.put("typeLabel", reader.getType().getLabel());
        map.put("phone", reader.getPhone());
        map.put("email", reader.getEmail());
        map.put("enabled", reader.isEnabled());
        map.put("maxBorrow", reader.maxBorrow());
        map.put("loanDays", reader.loanDays());
        map.put("borrowingCount", readerService.borrowingCount(reader.getId()));
        map.put("registeredAt", reader.getRegisteredAt());
        return map;
    }

    private List<Object> recordsToMaps(List<RecordView> views) {
        List<Object> list = Json.arr();
        for (RecordView view : views) {
            list.add(viewToMap(view));
        }
        return list;
    }

    /** 借阅记录视图 -> JSON（含展示所需的图书名、读者名、状态与可操作性） */
    private Map<String, Object> viewToMap(RecordView view) {
        Map<String, Object> map = Json.obj();
        map.put("id", view.getId());
        map.put("bookId", view.getBookId());
        map.put("bookTitle", view.getBookTitle());
        map.put("bookIsbn", view.getBookIsbn());
        map.put("readerId", view.getReaderId());
        map.put("readerName", view.getReaderName());
        map.put("borrowDate", view.getBorrowDate());
        map.put("dueDate", view.getDueDate());
        map.put("returnDate", view.getReturnDate());
        map.put("status", view.getStatus().name());
        map.put("statusText", view.getStatusText());
        map.put("renewCount", view.getRenewCount());
        map.put("fine", view.getFine());
        map.put("overdueDays", view.getOverdueDays());
        map.put("returnable", view.isReturnable());
        map.put("renewable", view.isRenewable());
        return map;
    }

    /** 单条记录（借书 / 还书 / 续借的返回值） */
    private Map<String, Object> recordToMap(BorrowRecord record) {
        Map<String, Object> map = Json.obj();
        map.put("id", record.getId());
        map.put("bookId", record.getBookId());
        map.put("readerId", record.getReaderId());
        map.put("borrowDate", record.getBorrowDate());
        map.put("dueDate", record.getDueDate());
        map.put("returnDate", record.getReturnDate());
        map.put("status", record.status().name());
        map.put("statusText", record.status().getLabel());
        map.put("renewCount", record.getRenewCount());
        map.put("fine", record.getFine());
        return map;
    }

    private Map<String, Object> statsToMap(Stats stats) {
        Map<String, Object> map = Json.obj();
        map.put("bookKinds", stats.bookKinds);
        map.put("bookCopies", stats.bookCopies);
        map.put("availableCopies", stats.availableCopies);
        map.put("readerCount", stats.readerCount);
        map.put("borrowingCount", stats.borrowingCount);
        map.put("overdueCount", stats.overdueCount);
        map.put("borrowTotal", stats.borrowTotal);
        map.put("categories", itemsToMaps(stats.categories));
        map.put("topBooks", itemsToMaps(stats.topBooks));
        map.put("readerTypes", itemsToMaps(stats.readerTypes));
        return map;
    }

    private List<Object> itemsToMaps(List<Stats.Item> items) {
        List<Object> list = Json.arr();
        for (Stats.Item item : items) {
            Map<String, Object> map = Json.obj();
            map.put("name", item.name);
            map.put("count", item.count);
            list.add(map);
        }
        return list;
    }

    // ==================================================================
    // HTTP 辅助
    // ==================================================================

    private Map<String, Object> ok(Object data) {
        Map<String, Object> body = Json.obj();
        body.put("code", 0);
        body.put("msg", "ok");
        body.put("data", data);
        return body;
    }

    private Map<String, Object> fail(String message) {
        Map<String, Object> body = Json.obj();
        body.put("code", 1);
        body.put("msg", message == null ? "操作失败" : message);
        body.put("data", null);
        return body;
    }

    private void respond(HttpExchange exchange, Map<String, Object> payload) throws IOException {
        byte[] body = Json.toJson(payload).getBytes(StandardCharsets.UTF_8);
        exchange.getResponseHeaders().set("Content-Type", "application/json; charset=utf-8");
        exchange.getResponseHeaders().set("Cache-Control", "no-store");
        exchange.sendResponseHeaders(200, body.length);
        try (OutputStream out = exchange.getResponseBody()) {
            out.write(body);
        }
    }

    private static String readBody(InputStream in) throws IOException {
        ByteArrayOutputStream buffer = new ByteArrayOutputStream();
        byte[] chunk = new byte[4096];
        int read;
        while ((read = in.read(chunk)) > 0) {
            buffer.write(chunk, 0, read);
        }
        return buffer.toString(StandardCharsets.UTF_8);
    }

    private static String text(Map<String, String> params, String key) {
        String value = params.get(key);
        return value == null ? "" : value;
    }

    private static double number(Map<String, String> params, String key, double defaultValue) {
        String value = params.get(key);
        if (value == null || value.trim().isEmpty()) {
            return defaultValue;
        }
        try {
            return Double.parseDouble(value.trim());
        } catch (NumberFormatException e) {
            throw new BusinessException("参数 " + key + " 必须是数字：" + value);
        }
    }
}
