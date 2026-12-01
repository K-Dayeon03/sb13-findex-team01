package com.sb13.findex.indexinfo.entity;

import com.sb13.findex.global.entity.BaseEntity;
import jakarta.persistence.*;
import lombok.*;

import java.math.*;
import java.time.*;
//지수 정보 관리
//지수의 기본 정보(이름, 분류, 기준일 등) 관리
@Entity
@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
@Table(
        name = "index_info",
        uniqueConstraints = {
                //분류명 + 지수명 조합은 테이블 안에서 딱 하나만 있어야된다는 조건
                @UniqueConstraint(
                        name = "uk_index_info_classification_name",
                        columnNames = {"index_classification", "index_name"}
                )
        }
)
public class IndexInfo extends BaseEntity {

    @Builder(access = AccessLevel.PRIVATE)
    private IndexInfo(
            String indexClassification,
            String indexName,
            int employedItemsCount,
            LocalDate basePointInTime,
            BigDecimal baseIndex,
            SourceType sourceType,
            boolean favorite
    ) {
        this.indexClassification = indexClassification;
        this.indexName = indexName;
        this.employedItemsCount = employedItemsCount;
        this.basePointInTime = basePointInTime;
        this.baseIndex = baseIndex;
        this.sourceType = sourceType;
        this.favorite = favorite;
    }
    //지수 정보 아이디
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    //지수 분류명
    @Column(name = "index_classification", length = 30, nullable = false)
    private String indexClassification;
    //지수명
    @Column(name = "index_name", length = 100, nullable = false)
    private String indexName;
    //구성 종목 수
    @Column(name = "employed_items_count", nullable = false)
    private int employedItemsCount;

    //기준시점
    @Column(name = "base_point_in_time")
    private LocalDate basePointInTime;
    //기준 지수
    @Column(name = "base_index")
    private BigDecimal baseIndex;
    //데이터출처유형
    @Column(name = "source_type", length = 30, nullable = false)
    @Enumerated(EnumType.STRING)
    private SourceType sourceType;
    //즐겨찾기
    @Column(name = "favorite", nullable = false)
    private boolean favorite;


    //새로 만들기, 새 지수 만들기
    public static IndexInfo create(
            //사람이 직접 만든 지수를 만들때 사용
            //지수 관리 -> 지수 등록
            String indexClassification,
            String indexName,
            int employedItemsCount,
            LocalDate basePointInTime,
            BigDecimal baseIndex,
            SourceType sourceType,
            boolean favorite
    ) {
        return IndexInfo.builder()
                .indexClassification(indexClassification)
                .indexName(indexName)
                .employedItemsCount(employedItemsCount)
                .basePointInTime(basePointInTime)
                .baseIndex(baseIndex)
                .sourceType(sourceType)
                .favorite(favorite)
                .build();
    }
    //보낸 것만 바꾸기(부분 수정)
    public void update(
            Integer employedItemsCount,
            LocalDate basePointInTime,
            BigDecimal baseIndex,
            Boolean favorite
    ) {
        if(employedItemsCount != null) this.employedItemsCount = employedItemsCount;

        if (basePointInTime != null) this.basePointInTime = basePointInTime;

        if (baseIndex != null) this.baseIndex = baseIndex;

        if (favorite != null) this.favorite = favorite;
    }
    // Open API 연동으로 갱신 가능한 지수정보만 수정
//    public void updateByOpenApi(
//            int employedItemsCount,
//            LocalDate basePointInTime,
//            BigDecimal baseIndex
//    ) {
//
//        if (this.sourceType != SourceType.OPEN_API) {
//            return;
//        }
//
//        this.employedItemsCount = employedItemsCount;
//        this.basePointInTime = basePointInTime;
//        this.baseIndex = baseIndex;
//    }


}
