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

    /** API-S02 상세 (userId 는 비로그인이면 null → favorite=false) */
    public RestaurantDetail detail(Long restaurantId, Long userId) {
        RestaurantDetail d = restaurantMapper.findDetail(restaurantId, userId);
        if (d == null) throw new ApiException(ErrorCode.NOT_FOUND);
        return d;
    }

    // ===== 찜 (김민서) =====

    /** API-S06 찜하기 */
    public void addFavorite(Long userId, Long restaurantId) {
        if (!restaurantMapper.existsOpen(restaurantId)) throw new ApiException(ErrorCode.NOT_FOUND); // 없는 가게는 거절
        restaurantMapper.insertFavorite(userId, restaurantId);
    }

    /** API-S07 찜 취소 */
    public void removeFavorite(Long userId, Long restaurantId) { // 검사 없이 바로 실행함 -> 같은 요청 여러 번 보내도 결과 같음 : 멱등성
        restaurantMapper.deleteFavorite(userId, restaurantId);
    }

    /** API-S08 내 찜 목록 */
    public List<RestaurantCard> favorites(Long userId) {
        return restaurantMapper.findFavorites(userId);
    }

    /** API-S04 지도 범위 안 가게 (최대 200곳) */
    public List<RestaurantCard> inBounds(double swLat, double swLng, double neLat, double neLng,
                                         Integer categoryId, Long userId) {
        if (swLat > neLat || swLng > neLng) {   // 남서가 북동보다 크면 좌표가 뒤집힌 것
            throw new ApiException(ErrorCode.VALIDATION_ERROR);
        }
        return restaurantMapper.findInBounds(swLat, swLng, neLat, neLng, categoryId, userId);
    }
}