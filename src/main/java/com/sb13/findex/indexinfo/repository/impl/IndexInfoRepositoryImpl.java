package com.sb13.findex.indexinfo.repository.impl;

import com.sb13.findex.global.exception.InvalidRequestException;
import com.querydsl.core.BooleanBuilder;
import com.querydsl.core.types.*;
import com.querydsl.core.types.dsl.*;
import com.querydsl.jpa.impl.JPAQueryFactory;
import com.sb13.findex.indexinfo.dto.condition.IndexInfoSearchCondition;
import com.sb13.findex.indexinfo.dto.response.*;
import com.sb13.findex.indexinfo.entity.*;
import com.sb13.findex.indexinfo.repository.IndexInfoRepositoryCustom;
import com.sb13.findex.indexinfo.repository.IndexInfoSortField;
import com.sb13.findex.indexinfo.utli.*;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Repository;

import java.util.List;

@RequiredArgsConstructor
@Repository
public class IndexInfoRepositoryImpl
        implements IndexInfoRepositoryCustom {

    private final JPAQueryFactory queryFactory;

    private static final QIndexInfo indexInfo = QIndexInfo.indexInfo;

    /*
    지수 정보 목록 조회
    검색 조건과 커서를 적용하고
    요청한 사이즈보다 1개 더 조회합니다.
     */
    //이 메서드는 재로(조건, 정렬)을 다른 메서드에서 받아 조립만 한다. 실제로 만들어지는 SQL모양은ㄴ 아래와 같다.

    /**
     *SELECT * FROM index_info
     * WHERE (검색 조건) AND (책갈피 조건)
     * ORDER BY index_name ASC, id ASC
     * LIMIT 11
     * 1개를 더 가져오는 이유는 서비스가 11개 왔네? 다음 페이지가 있구나를 추가 쿼리 없이 알기 위해서이다.
     */
    @Override
    public List<IndexInfo> searchIndexInfo(
            IndexInfoSearchCondition condition
    ) {
        int size =
                IndexInfoPaginationUtils.resolveSize(condition.size());

        return queryFactory
                .selectFrom(indexInfo)
                .where(
                        filterCondition(condition),
                        cursorCondition(condition)
                )
                .orderBy(
                        sortOrder(condition),
                        idOrder(condition)
                )
                .limit(size + 1)
                .fetch();
    }

    // 검색 조건
    private BooleanBuilder filterCondition(
            IndexInfoSearchCondition condition
    ) {
        BooleanBuilder builder = new BooleanBuilder(); //빈 조건 바구니(비어있으면 "조건 없음")
        //1. 분류명 값이 있고, 공백만 있는게 아니면
        if (condition.indexClassification() != null
                && !condition.indexClassification().isBlank()) {

            builder.and(
                    indexInfo.indexClassification.contains(
                            condition.indexClassification().trim()
                    )
            );
        }

        if (condition.indexName() != null
                && !condition.indexName().isBlank()) {

            builder.and(
                    indexInfo.indexName.contains(
                            condition.indexName().trim()
                    )
            );
        }

        if (condition.favorite() != null) {
            builder.and(
                    indexInfo.favorite.eq(condition.favorite())
            );
        }

        return builder;
    }

    /**
     * 커서 기반 페이지네이션 조건을 생성합니다.
     * cursor 또는 idAfter가 없으면 첫 페이지이므로
     * 커서 조건을 적용하지 않습니다.
     */
    private BooleanBuilder cursorCondition(
            IndexInfoSearchCondition condition
    ) {
        if (!hasCursor(condition)) {
            return null;
        }

        IndexInfoSortField sortField =
                IndexInfoSortField.from(condition.sortField());

        boolean ascending =
                isAscending(condition.sortDirection());

        return switch (sortField) {
            case INDEX_CLASSIFICATION -> compareCursor(
                    indexInfo.indexClassification,
                    condition.cursor(),
                    condition.idAfter(),
                    ascending
            );

            case INDEX_NAME -> compareCursor(
                    indexInfo.indexName,
                    condition.cursor(),
                    condition.idAfter(),
                    ascending
            );

            case EMPLOYED_ITEMS_COUNT -> compareCursor(
                    indexInfo.employedItemsCount,
                    parseIntegerCursor(condition.cursor()),   // 변경: Integer.valueOf(...) 대신 새 메서드 호출
                    condition.idAfter(),
                    ascending
            );
        };
    }
    /**
     * 채용 종목 수 정렬의 커서는 숫자여야 합니다.
     * 숫자로 바꿀 수 없는 값이 오면 사용자 요청 오류(400)로 처리합니다.
     */
    private Integer parseIntegerCursor(String cursor) {
        try {
            return Integer.valueOf(cursor.strip());   // " 200 " 처럼 앞뒤 공백이 있어도 OK
        } catch (NumberFormatException e) {           // "abc", "1.5", 너무 큰 수 등
            throw new InvalidRequestException(
                    "채용 종목 수 정렬의 cursor는 숫자여야 합니다: " + cursor,
                    e                                  // 원래 예외도 같이 넘겨서 원인 추적 가능
            );
        }
    }

    /**
     * 문자열 등 Comparable 타입 필드의 커서 조건을 생성합니다.
     * ASC:
     * 정렬 필드 > cursor
     * OR
     * 정렬 필드 = cursor AND id > idAfter
     * DESC:
     * 정렬 필드 < cursor
     * OR
     * 정렬 필드 = cursor AND id < idAfter
     */
    private <T extends Comparable> BooleanBuilder compareCursor(
            ComparableExpression<T> sortPath,
            T cursor,
            Long idAfter,
            boolean ascending
    ) {
        BooleanBuilder builder = new BooleanBuilder();

        if (ascending) {
            builder.and(
                    sortPath.gt(cursor)
                            .or(
                                    sortPath.eq(cursor)
                                            .and(indexInfo.id.gt(idAfter))
                            )
            );
        } else {
            builder.and(
                    sortPath.lt(cursor)
                            .or(
                                    sortPath.eq(cursor)
                                            .and(indexInfo.id.lt(idAfter))
                            )
            );
        }

        return builder;
    }

    /**
     * 숫자 타입 필드의 커서 조건을 생성합니다.
     */
    private <T extends Number & Comparable<?>> BooleanBuilder compareCursor(
            NumberExpression<T> sortPath,
            T cursor,
            Long idAfter,
            boolean ascending
    ) {
        BooleanBuilder builder = new BooleanBuilder();

        if (ascending) {
            builder.and(
                    sortPath.gt(cursor)
                            .or(
                                    sortPath.eq(cursor)
                                            .and(indexInfo.id.gt(idAfter))
                            )
            );
        } else {
            builder.and(
                    sortPath.lt(cursor)
                            .or(
                                    sortPath.eq(cursor)
                                            .and(indexInfo.id.lt(idAfter))
                            )
            );
        }

        return builder;
    }

    /**
     * 요청된 정렬 필드와 정렬 방향에 맞는
     * OrderSpecifier를 반환합니다.
     */
    private OrderSpecifier<?> sortOrder(
            IndexInfoSearchCondition condition
    ) {
        IndexInfoSortField sortField =
                IndexInfoSortField.from(condition.sortField());

        Order order = isAscending(condition.sortDirection())
                ? Order.ASC
                : Order.DESC;

        return switch (sortField) {
            case INDEX_CLASSIFICATION ->
                    new OrderSpecifier<>(
                            order,
                            indexInfo.indexClassification
                    );

            case INDEX_NAME ->
                    new OrderSpecifier<>(
                            order,
                            indexInfo.indexName
                    );

            case EMPLOYED_ITEMS_COUNT ->
                    new OrderSpecifier<>(
                            order,
                            indexInfo.employedItemsCount
                    );
        };
    }

    /**
     * 정렬 필드의 값이 같은 데이터를 안정적으로 정렬하기 위해
     * id를 보조 정렬 기준으로 사용합니다.
     */
    private OrderSpecifier<Long> idOrder(
            IndexInfoSearchCondition condition
    ) {
        Order order = isAscending(condition.sortDirection())
                ? Order.ASC
                : Order.DESC;

        return new OrderSpecifier<>(
                order,
                indexInfo.id
        );
    }

    /**
     * sortDirection이 없으면 ASC를 기본값으로 사용합니다.
     * asc와 desc 이외의 값이 들어오면 예외를 발생시킵니다.
     */
    private boolean isAscending(
            String sortDirection
    ) {
        if (sortDirection == null || sortDirection.isBlank()) {
            return true;
        }

        String direction = sortDirection.strip();

        if ("asc".equalsIgnoreCase(direction)) {
            return true;
        }

        if ("desc".equalsIgnoreCase(direction)) {
            return false;
        }

        throw new InvalidRequestException(
                "지원하지 않는 정렬 방향입니다: " + sortDirection
        );
    }

    /**
     * cursor와 idAfter가 모두 있어야
     * 다음 페이지 조회로 판단합니다.
     */
    private boolean hasCursor(
            IndexInfoSearchCondition condition
    ) {
        return condition.cursor() != null
                && !condition.cursor().isBlank()
                && condition.idAfter() != null;
    }

    @Override
    public long countIndexInfo(IndexInfoSearchCondition condition) {
        Long count = queryFactory
                .select(indexInfo.count())
                .from(indexInfo)
                .where(filterCondition(condition))
                .fetchOne();

        return count == null ? 0L : count;
    }

    @Override
    public List<IndexInfoSummaryResponse> findAllSummaries() {
        return queryFactory
                .select(Projections.constructor(
                        IndexInfoSummaryResponse.class,
                        indexInfo.id,
                        indexInfo.indexClassification,
                        indexInfo.indexName
                        ))
                .from(indexInfo)
                .orderBy(indexInfo.indexName.asc())
                .fetch();
    }
}
