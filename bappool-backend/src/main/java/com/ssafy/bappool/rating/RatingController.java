package com.ssafy.bappool.rating;

import com.ssafy.bappool.common.auth.LoginUser;
import com.ssafy.bappool.common.auth.SessionUser;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RestController;

import java.util.Map;

@RestController
@RequiredArgsConstructor
public class RatingController {
    private final RatingService ratingService;

    /** API-S03 */
    @GetMapping("/api/restaurants/{id}/rating")
    public Map<String, Object> basis(@PathVariable Long id) {
        return ratingService.getRatingBasis(id);
    }

    /** API-U09 */
    @GetMapping("/api/users/me/trust")
    public Map<String, Object> myTrust(@LoginUser SessionUser user) {
        return ratingService.getMyTrust(user.userId());
    }
}
