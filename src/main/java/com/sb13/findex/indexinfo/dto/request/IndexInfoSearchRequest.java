package com.sb13.findex.indexinfo.dto.request;

import com.sb13.findex.indexinfo.dto.condition.IndexInfoSearchCondition;
import jakarta.validation.constraints.*;
//목록 검색 조건(주소창의 ? indexName=코스피&size=10 같은 값)
//위 주소창의 값을 자동으로 채워주는 방식
public record IndexInfoSearchRequest(
        String indexClassification,
        String indexName,
        Boolean favorite,
        String cursor,
        @Positive
        Long idAfter,
        @Positive
        Integer size,
        String sortField,
        String sortDirection

) {
    public IndexInfoSearchCondition toCondition() {
        return new IndexInfoSearchCondition(
                indexClassification,
                indexName,
                favorite,
                cursor,
                idAfter,
                size,
                sortField,
                sortDirection
        );

    }
}
