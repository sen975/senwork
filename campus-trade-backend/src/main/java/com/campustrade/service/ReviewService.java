package com.campustrade.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.campustrade.entity.Review;

public interface ReviewService extends IService<Review> {

    Review getByOrderId(Long orderId);

    void fillReviewDetails(Review review);
}
