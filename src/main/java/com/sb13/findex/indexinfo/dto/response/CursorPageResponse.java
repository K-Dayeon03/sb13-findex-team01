package com.sb13.findex.indexinfo.dto.response;

import java.util.*;
//<T> 제네릭으로 무엇이든 담을 수 있는 상자
//CursorPageResponse<IndexInfoREsponse>라고 작성하면 지수 정보 목록을 담는 상자
public record CursorPageResponse<T>(
        List<T> content,
        String nextCursor,
        Long nextIdAfter,
        int size,
        long totalElements,
        boolean hasNext
) {
}
