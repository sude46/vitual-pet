package com.petdiary.util;

import java.util.Collections;
import java.util.List;

/**
 * 简单分页结果
 */
public class PageResult<T> {

    private final List<T> list;
    private final int page;
    private final int size;
    private final long total;

    public PageResult(List<T> list, int page, int size, long total) {
        this.list = list == null ? Collections.emptyList() : list;
        this.page = page;
        this.size = size;
        this.total = total;
    }

    public static <T> PageResult<T> empty(int page, int size) {
        return new PageResult<>(Collections.emptyList(), page, size, 0);
    }

    public List<T> getList() {
        return list;
    }

    public int getPage() {
        return page;
    }

    public int getSize() {
        return size;
    }

    public long getTotal() {
        return total;
    }

    public int getTotalPages() {
        if (size <= 0) {
            return 1;
        }
        return (int) Math.max(1, (total + size - 1) / size);
    }

    public boolean isHasPrev() {
        return page > 1;
    }

    public boolean isHasNext() {
        return page < getTotalPages();
    }
}
