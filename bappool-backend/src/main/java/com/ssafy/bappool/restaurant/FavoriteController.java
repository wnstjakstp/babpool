package com.ssafy.bappool.restaurant;

import com.ssafy.bappool.common.auth.LoginUser;
import com.ssafy.bappool.common.auth.SessionUser;
import com.ssafy.bappool.restaurant.dto.RestaurantCard;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

/** 찜 목록 (김민서). 주소가 /api/users/... 라서 UserController 대신 따로 둔다 (준서 파일과 충돌 방지) */
@RestController
@RequiredArgsConstructor
public class FavoriteController {
    private final RestaurantService restaurantService;

    /** API-S08 내 찜 목록 (로그인 필수) */
    @GetMapping("/api/users/me/favorites")
    public List<RestaurantCard> myFavorites(@LoginUser SessionUser user) {
        return restaurantService.favorites(user.userId());
    }
}