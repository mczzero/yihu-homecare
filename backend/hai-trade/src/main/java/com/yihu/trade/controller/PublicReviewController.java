package com.yihu.trade.controller;

import com.yihu.common.R;
import com.yihu.trade.dto.TradeDtos.ReviewPageView;
import com.yihu.trade.entity.Review;
import com.yihu.trade.service.ReviewService;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/trade/reviews")
public class PublicReviewController {
    private final ReviewService reviewService;

    public PublicReviewController(ReviewService reviewService) {
        this.reviewService = reviewService;
    }

    @GetMapping
    public R<ReviewPageView> list(@RequestParam(required = false) String itemType,
                                  @RequestParam(required = false) Long itemId) {
        return R.ok(reviewService.listPublic(itemType, itemId));
    }

    @GetMapping("/featured")
    public R<List<Review>> featured(@RequestParam(defaultValue = "3") int limit) {
        return R.ok(reviewService.featured(limit));
    }
}
