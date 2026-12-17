package com.library.model;

/**
 * 借阅状态。
 * 该状态不落盘，而是由"是否已归还 + 应还日期"实时推导出来，避免数据不一致。
 */
public enum RecordStatus {

    BORROWED("借阅中"),
    RETURNED("已归还"),
    OVERDUE("已逾期");

    private final String label;

    RecordStatus(String label) {
        this.label = label;
    }

    public String getLabel() {
        return label;
    }
}
