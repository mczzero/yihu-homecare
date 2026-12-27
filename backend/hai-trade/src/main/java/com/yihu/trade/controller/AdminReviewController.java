package com.yihu.trade.controller;

import com.yihu.common.PageResult;
import com.yihu.common.R;
import com.yihu.trade.dto.TradeDtos.ReplyRequest;
import com.yihu.trade.dto.TradeDtos.StatusRequest;
import com.yihu.trade.entity.Review;
import com.yihu.trade.service.ReviewService;
import jakarta.validation.Valid;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/trade/admin/reviews")
public class AdminReviewController {
    private final ReviewService reviewService;

    public AdminReviewController(ReviewService reviewService) {
        this.reviewService = reviewService;
    }

    @GetMapping
    public R<PageResult<Review>> list(@RequestParam(required = false) String keyword,
                                      @RequestParam(required = false) Integer status,
                                      @RequestParam(defaultValue = "1") long page,
                                      @RequestParam(defaultValue = "10") long size) {
        return R.ok(reviewService.adminList(keyword, status, page, size));
    }

    @PutMapping("/{id}/reply")
    public R<Review> reply(@PathVariable Long id, @Valid @RequestBody ReplyRequest request) {
        return R.ok("回复已发布", reviewService.reply(id, request.reply()));
    }

    @PatchMapping("/{id}/status")
    public R<Review> changeStatus(@PathVariable Long id, @Valid @RequestBody StatusRequest request) {
        return R.ok(request.status() == 1 ? "评价已显示" : "评价已隐藏", reviewService.changeStatus(id, request.status()));
    }
}
