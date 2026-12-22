package com.ssafy.bappool.review;

import com.ssafy.bappool.common.auth.LoginUser;
import com.ssafy.bappool.common.auth.SessionUser;
import com.ssafy.bappool.common.dto.PageResponse;
import com.ssafy.bappool.review.dto.ReportRequest;
import com.ssafy.bappool.review.dto.ReviewCreateResponse;
import com.ssafy.bappool.review.dto.ReviewRequest;
import com.ssafy.bappool.review.dto.ReviewResponse;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

/** 컨트롤러는 '요청 받기 → 서비스 호출 → 응답' 만 한다. 규칙·SQL 은 서비스와 매퍼에 */
@RestController
@RequestMapping("/api")
@RequiredArgsConstructor
public class ReviewController {
    private final ReviewService reviewService;

    /** API-R01 */
    @GetMapping("/restaurants/{id}/reviews")
    public PageResponse<ReviewResponse> list(@PathVariable Long id,
                                             @RequestParam(defaultValue = "trust") String sort,
                                             @RequestParam(required = false) Integer page,
                                             @RequestParam(required = false) Integer size,
                                             @LoginUser(required = false) SessionUser user) {
        return reviewService.listByRestaurant(id, sort, page, size, user == null ? null : user.userId());
    }

    /** API-R02 */
    @PostMapping("/restaurants/{id}/reviews")
    @ResponseStatus(HttpStatus.CREATED)
    public ReviewCreateResponse create(@PathVariable Long id, @LoginUser SessionUser user,
                                       @Valid @RequestBody ReviewRequest req) {
        return reviewService.create(user.userId(), id, req);
    }

    /** API-R03 */
    @GetMapping("/reviews/{reviewId}")
    public ReviewResponse get(@PathVariable Long reviewId) {
        return reviewService.get(reviewId);
    }

    /** API-R04 */
    @PutMapping("/reviews/{reviewId}")
    public ReviewResponse update(@PathVariable Long reviewId, @LoginUser SessionUser user,
                                 @Valid @RequestBody ReviewRequest req) {
        return reviewService.update(user.userId(), reviewId, req);
    }

    /** API-R05 */
    @DeleteMapping("/reviews/{reviewId}")
    public void delete(@PathVariable Long reviewId, @LoginUser SessionUser user) {
        reviewService.delete(user.userId(), reviewId);
    }

    /** API-R06 */
    @PostMapping("/reviews/{reviewId}/helpful")
    public void addHelpful(@PathVariable Long reviewId, @LoginUser SessionUser user) {
        reviewService.addHelpful(user.userId(), reviewId);
    }

    /** API-R07 */
    @DeleteMapping("/reviews/{reviewId}/helpful")
    public void removeHelpful(@PathVariable Long reviewId, @LoginUser SessionUser user) {
        reviewService.removeHelpful(user.userId(), reviewId);
    }

    /** API-R08 */
    @PostMapping("/reviews/{reviewId}/reports")
    @ResponseStatus(HttpStatus.CREATED)
    public void report(@PathVariable Long reviewId, @LoginUser SessionUser user,
                       @Valid @RequestBody ReportRequest req) {
        reviewService.report(user.userId(), reviewId, req);
    }
}
