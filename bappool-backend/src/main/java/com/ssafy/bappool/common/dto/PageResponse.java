package com.ssafy.bappool.common.dto;

import java.util.List;

/** 목록 응답 공통 모양: {"content":[...],"page":0,"size":20,"totalElements":134,"totalPages":7} */
public record PageResponse<T>(List<T> content, int page, int size, long totalElements, int totalPages) {
    public static <T> PageResponse<T> of(List<T> content, int page, int size, long total) {
        int pages = size == 0 ? 0 : (int) Math.ceil((double) total / size);
        return new PageResponse<>(content, page, size, total, pages);
    }
    /** ?page=&size= 정리: size 최대 50 */
    public static int clampSize(Integer size) {
        if (size == null || size <= 0) return 20;
        return Math.min(size, 50);
    }
    public static int clampPage(Integer page) {
        return page == null || page < 0 ? 0 : page;
    }
}
