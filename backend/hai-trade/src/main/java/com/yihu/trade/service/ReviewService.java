package com.yihu.trade.service;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.yihu.common.BizException;
import com.yihu.common.PageResult;
import com.yihu.trade.dto.TradeDtos.ReviewPageView;
import com.yihu.trade.entity.Review;
import com.yihu.trade.mapper.ReviewMapper;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;

import java.time.LocalDateTime;
import java.util.List;

@Service
public class ReviewService {
    private final ReviewMapper reviewMapper;

    public ReviewService(ReviewMapper reviewMapper) {
        this.reviewMapper = reviewMapper;
    }

    public ReviewPageView listPublic(String itemType, Long itemId) {
        LambdaQueryWrapper<Review> wrapper = new LambdaQueryWrapper<Review>().eq(Review::getStatus, 1);
        if (StringUtils.hasText(itemType) && itemId != null) {
            wrapper.eq(Review::getItemType, itemType.trim().toUpperCase()).eq(Review::getItemId, itemId);
        } else if (itemType != null && itemId != null) {
            return new ReviewPageView(0, 0, List.of());
        }
        wrapper.orderByDesc(Review::getCreatedAt).last("LIMIT 100");
        List<Review> records = reviewMapper.selectList(wrapper);
        double average = records.stream().mapToInt(r -> r.getRating() == null ? 0 : r.getRating()).average().orElse(0);
        average = Math.round(average * 10.0) / 10.0;
        return new ReviewPageView(average, records.size(), records);
    }

    public List<Review> featured(int limit) {
        int safeLimit = Math.max(1, Math.min(limit, 12));
        return reviewMapper.selectList(new LambdaQueryWrapper<Review>().eq(Review::getStatus, 1)
                .orderByDesc(Review::getRating).orderByDesc(Review::getCreatedAt).last("LIMIT " + safeLimit));
    }

    public PageResult<Review> adminList(String keyword, Integer status, long page, long size) {
        LambdaQueryWrapper<Review> wrapper = new LambdaQueryWrapper<>();
        if (status != null) {
            wrapper.eq(Review::getStatus, status);
        }
        if (StringUtils.hasText(keyword)) {
            String kw = keyword.trim();
            wrapper.and(q -> q.like(Review::getContent, kw).or().like(Review::getUserName, kw).or().like(Review::getItemName, kw));
        }
        wrapper.orderByDesc(Review::getCreatedAt);
        Page<Review> result = reviewMapper.selectPage(new Page<>(page, Math.max(1, Math.min(size, 100))), wrapper);
        return new PageResult<>(result.getRecords(), result.getTotal(), result.getCurrent(), result.getSize());
    }

    @Transactional
    public Review reply(Long id, String reply) {
        Review review = requireReview(id);
        review.setReply(reply.trim());
        review.setUpdatedAt(LocalDateTime.now());
        reviewMapper.updateById(review);
        return review;
    }

    @Transactional
    public Review changeStatus(Long id, Integer status) {
        Review review = requireReview(id);
        review.setStatus(status);
        review.setUpdatedAt(LocalDateTime.now());
        reviewMapper.updateById(review);
        return review;
    }

    private Review requireReview(Long id) {
        Review review = id == null ? null : reviewMapper.selectById(id);
        if (review == null) {
            throw new BizException(404, "评价不存在");
        }
        return review;
    }
}
