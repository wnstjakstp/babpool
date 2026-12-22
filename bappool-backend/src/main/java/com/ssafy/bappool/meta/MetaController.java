package com.ssafy.bappool.meta;

import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

/** 기준 정보: 구(G01), 카테고리(G02). 서비스 계층 없이 바로 Mapper 를 불러도 되는 유일한 예 */
@RestController
@RequestMapping("/api")
@RequiredArgsConstructor
public class MetaController {
    private final MetaMapper metaMapper;

    @GetMapping("/districts")
    public List<MetaMapper.DistrictRow> districts() { return metaMapper.findDistricts(); }

    @GetMapping("/categories")
    public List<MetaMapper.CategoryRow> categories() { return metaMapper.findCategories(); }
}
