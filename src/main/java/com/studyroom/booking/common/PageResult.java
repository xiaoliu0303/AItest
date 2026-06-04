package com.studyroom.booking.common;

import lombok.Getter;
import lombok.Setter;

import java.util.List;

/**
 * 分页响应结果
 */
@Getter
@Setter
public class PageResult<T> {

    private int code;
    private String message;
    private List<T> data;
    private long total;
    private int page;
    private int size;

    private PageResult() {}

    public static <T> PageResult<T> success(List<T> data, long total, int page, int size) {
        PageResult<T> result = new PageResult<>();
        result.code = 200;
        result.message = "success";
        result.data = data;
        result.total = total;
        result.page = page;
        result.size = size;
        return result;
    }
}
