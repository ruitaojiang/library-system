package com.library.common;

/**
 * 参数校验辅助方法。
 */
public final class Checks {

    private Checks() {
    }

    /** 必填文本校验：空或全空白时抛出业务异常。 */
    public static void requireText(String value, String message) {
        if (value == null || value.trim().isEmpty()) {
            throw new BusinessException(message);
        }
    }
}
