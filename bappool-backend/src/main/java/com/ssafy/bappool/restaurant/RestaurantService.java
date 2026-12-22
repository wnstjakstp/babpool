package com.ssafy.bappool.restaurant;

import com.ssafy.bappool.common.dto.PageResponse;
import com.ssafy.bappool.common.exception.ApiException;
import com.ssafy.bappool.common.exception.ErrorCode;
import com.ssafy.bappool.restaurant.dto.RestaurantCard;
import com.ssafy.bappool.restaurant.dto.RestaurantDetail;
import com.ssafy.bappool.restaurant.dto.RestaurantSearch;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.Arrays;
import java.util.List;

@Service
@RequiredArgsConstructor
public class RestaurantService {
    private final RestaurantMapper restaurantMapper;

    /** API-S01 목록·검색 */
    public PageResponse<RestaurantCard> search(RestaurantSearch cond, Integer page, Integer size) {
        cond.setPage(PageResponse.clampPage(page));
        cond.setSize(PageResponse.clampSize(size));
        cond.setOffset(cond.getPage() * cond.getSize());
        if (cond.getQ() != null && cond.getQ().trim().length() >= 2) {
            // "강남 초밥" → [강남, 초밥] : 단어마다 이름·카테고리·구 이름 중 하나에 들어 있어야 함
            List<String> kws = Arrays.asList(cond.getQ().trim().split("\\s+"));
            cond.setKeywords(kws);
        }
        List<RestaurantCard> list = restaurantMapper.search(cond);
        long total = restaurantMapper.count(cond);
        return PageResponse.of(list, cond.getPage(), cond.getSize(), total);
    }

    /** API-S02 상세 */
    public RestaurantDetail detail(Long restaurantId) {
        RestaurantDetail d = restaurantMapper.findDetail(restaurantId);
        if (d == null) throw new ApiException(ErrorCode.NOT_FOUND);
        return d;
    }
}
