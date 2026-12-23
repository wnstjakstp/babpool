package com.ssafy.bappool.restaurant;

import com.ssafy.bappool.common.auth.LoginUser;
import com.ssafy.bappool.common.auth.SessionUser;
import com.ssafy.bappool.common.dto.PageResponse;
import com.ssafy.bappool.common.exception.ApiException;
import com.ssafy.bappool.common.exception.ErrorCode;
import com.ssafy.bappool.restaurant.dto.RestaurantCard;
import com.ssafy.bappool.restaurant.dto.RestaurantDetail;
import com.ssafy.bappool.restaurant.dto.RestaurantSearch;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;


import java.util.List;

@RestController
@RequestMapping("/api/restaurants")
@RequiredArgsConstructor
public class RestaurantController {
    private final RestaurantService restaurantService;

    /**
     * API-S01  GET /api/restaurants?districtId=&categoryId=&priceLevel=&q=&sort=score&page=0&size=20
     */
    @GetMapping
    public PageResponse<RestaurantCard> list(@ModelAttribute RestaurantSearch cond,
                                             @RequestParam(required = false) Integer page,
                                             @RequestParam(required = false) Integer size,
                                             @LoginUser(required = false) SessionUser user) {
        cond.setUserId(user == null ? null : user.userId());   // URL 의 userId 는 무시하고 세션 값으로 덮어씀
        return restaurantService.search(cond, page, size);
    }

    /**
     * API-S02 (로그인 안 해도 볼 수 있음 → required = false)
     */
    @GetMapping("/{id}")
    public RestaurantDetail detail(@PathVariable Long id,
                                   @LoginUser(required = false) SessionUser user) {
        Long userId = (user == null) ? null : user.userId();
        return restaurantService.detail(id, userId);
    }

    /**
     * API-S06 찜하기 (로그인 필수)
     */
    @PostMapping("/{id}/favorite")
    public void favorite(@PathVariable Long id, @LoginUser SessionUser user) {
        restaurantService.addFavorite(user.userId(), id);
    }

    /**
     * API-S07 찜 취소 (로그인 필수)
     */
    @DeleteMapping("/{id}/favorite")
    public void unfavorite(@PathVariable Long id, @LoginUser SessionUser user) {
        restaurantService.removeFavorite(user.userId(), id);
    }

    // ===== 5단계 (김민서) : 아래는 자리만 잡아 둔 것. 구현하면 throw 를 지우고 서비스로 연결 =====

    /**
     * API-S04 지도 범위 안 (swLat, swLng, neLat, neLng) 최대 200곳
     */
    @GetMapping("/in-bounds")
    public List<RestaurantCard> inBounds(@RequestParam double swLat, @RequestParam double swLng,
                                         @RequestParam double neLat, @RequestParam double neLng,
                                         @RequestParam(required = false) Integer categoryId,
                                         @LoginUser(required = false) SessionUser user) {
        Long userId = (user == null) ? null : user.userId();
        return restaurantService.inBounds(swLat, swLng, neLat, neLng, categoryId, userId);
    }

    /**
     * API-S05 내 주변 (lat, lng, radius=500|1000|3000, sort=distance|score)
     */
    @GetMapping("/nearby")
    public List<RestaurantCard> nearby(@RequestParam double lat, @RequestParam double lng,
                                       @RequestParam(defaultValue = "1000") int radius) {
        throw new ApiException(ErrorCode.NOT_IMPLEMENTED);
    }

}