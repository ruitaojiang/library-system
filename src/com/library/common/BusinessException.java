package com.library.common;

/**
 * 业务异常。
 * <p>
 * 用于表达"用户操作不合法"这类可预期的错误（例如图书已借完、读者已达到借阅上限）。
 * 上层（CLI 菜单 / Web 接口）捕获后转换成友好提示，不打印调用栈。
 */
public class BusinessException extends RuntimeException {

    private static final long serialVersionUID = 1L;

    public BusinessException(String message) {
        super(message);
    }

    public BusinessException(String message, Throwable cause) {
        super(message, cause);
    }
}
