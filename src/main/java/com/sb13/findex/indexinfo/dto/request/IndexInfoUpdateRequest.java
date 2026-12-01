package com.sb13.findex.indexinfo.dto.request;

import com.sb13.findex.indexinfo.dto.command.*;
import jakarta.validation.constraints.*;

import java.math.*;
import java.time.*;

public record IndexInfoUpdateRequest(
        //타입이 int -> Integer 형식이여야 null도 가능함 선택값
        @Positive(message = "편입 종목 수는 0보다 커야 합니다.")
        Integer employedItemsCount,
        LocalDate basePointInTime,
        @Positive(message = "기준 지수는 0보다 커야 합니다.")
        BigDecimal baseIndex,
        Boolean favorite
) {
    public IndexInfoUpdateCommand toCommand() {
        return new IndexInfoUpdateCommand(
                employedItemsCount,
                basePointInTime,
                baseIndex,
                favorite
        );
    }
}
