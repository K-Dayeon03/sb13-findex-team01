package com.sb13.findex.indexinfo.dto.command;

import com.sb13.findex.indexinfo.dto.request.*;

import java.math.*;
import java.time.*;

public record IndexInfoCreateCommand(
        String indexClassification,
        String indexName,
        int employedItemsCount,
        LocalDate basePointInTime,
        BigDecimal baseIndex,
        boolean favorite
) { }