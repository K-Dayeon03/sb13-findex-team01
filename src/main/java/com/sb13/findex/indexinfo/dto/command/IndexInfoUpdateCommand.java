package com.sb13.findex.indexinfo.dto.command;

import com.sb13.findex.indexinfo.dto.request.*;

import java.math.*;
import java.time.*;

public record IndexInfoUpdateCommand(
        Integer employedItemsCount,
        LocalDate basePointInTime,
        BigDecimal baseIndex,
        Boolean favorite
) { }
