package com.sb13.findex.indexinfo.service;

import com.sb13.findex.indexinfo.entity.IndexInfo;
import com.sb13.findex.indexinfo.repository.IndexInfoRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

import java.util.List;
//SyncJobManager이 이걸 쓴다.
//동기화부터가 indexinforepsitory에 직접 들엉오지 않고, 이 창구를 통해서만 지수 정보를 빌려가도록 만든것
@Component
@RequiredArgsConstructor
public class IndexInfoReader {
    private final IndexInfoRepository indexInfoRepository;

    public List<IndexInfo> findIndexInfosByIds(List<Long> indexInfoIds) {
        return indexInfoRepository.findAllById(indexInfoIds);
    }
}
