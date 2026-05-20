package com.campustrade.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.campustrade.entity.Review;
import com.campustrade.entity.User;
import com.campustrade.mapper.ReviewMapper;
import com.campustrade.service.ReviewService;
import com.campustrade.service.UserService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

@Service
public class ReviewServiceImpl extends ServiceImpl<ReviewMapper, Review> implements ReviewService {

    @Autowired
    private UserService userService;

    @Override
    public Review getByOrderId(Long orderId) {
        LambdaQueryWrapper<Review> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(Review::getOrderId, orderId);
        return this.getOne(wrapper, false);
    }

    @Override
    public void fillReviewDetails(Review review) {
        if (review == null) {
            return;
        }
        User reviewer = userService.getUserById(review.getReviewerId());
        User reviewee = userService.getUserById(review.getRevieweeId());
        review.setReviewer(reviewer);
        review.setReviewee(reviewee);
    }
}
