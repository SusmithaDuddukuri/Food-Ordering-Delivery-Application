package com.fooddelivery.service;

import com.fooddelivery.model.Review;
import com.fooddelivery.repository.ReviewRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class ReviewService {

    private final ReviewRepository reviewRepository;

    public ReviewService(ReviewRepository reviewRepository) {
        this.reviewRepository = reviewRepository;
    }

    public List<Review> findByRestaurant(Long restaurantId) {
        return reviewRepository.findByRestaurantId(restaurantId);
    }

    public List<Review> findByCustomer(Long customerId) {
        return reviewRepository.findByCustomerId(customerId);
    }

    @Transactional
    public Review save(Review review) {
        return reviewRepository.save(review);
    }
}
