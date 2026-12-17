package com.library.service;

import java.util.ArrayList;
import java.util.List;

/**
 * 统计结果载体。
 * 用普通字段而不是 Map，好处是 CLI 与 Web 两层都能拿到强类型数据，字段名改动时可编译期发现。
 */
public class Stats {

    /** 图书种类数 */
    public int bookKinds;

    /** 馆藏总册数 */
    public int bookCopies;

    /** 当前可借册数 */
    public int availableCopies;

    /** 读者人数 */
    public int readerCount;

    /** 借阅中（未归还）笔数 */
    public int borrowingCount;

    /** 其中已逾期笔数 */
    public int overdueCount;

    /** 历史累计借阅笔数 */
    public int borrowTotal;

    /** 分类馆藏分布（按册数） */
    public List<Item> categories = new ArrayList<>();

    /** 热门图书 TOP N（按借阅次数） */
    public List<Item> topBooks = new ArrayList<>();

    /** 读者类型分布 */
    public List<Item> readerTypes = new ArrayList<>();

    /** 通用"名称 + 数量"统计项 */
    public static class Item {
        public final String name;
        public final int count;

        public Item(String name, int count) {
            this.name = name;
            this.count = count;
        }
    }
}
