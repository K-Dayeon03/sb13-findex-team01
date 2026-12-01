package com.sb13.findex.indexinfo.dto.condition;

import com.sb13.findex.indexinfo.dto.request.*;

public record IndexInfoSearchCondition(
        String indexClassification,
        String indexName,
        Boolean favorite,
        String cursor,
        Long idAfter,
        Integer size,
        String sortField,
        String sortDirection
) { }
