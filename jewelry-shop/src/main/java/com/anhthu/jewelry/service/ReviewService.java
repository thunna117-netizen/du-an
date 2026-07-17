package com.anhthu.jewelry.service;

import com.anhthu.jewelry.model.Product;
import com.anhthu.jewelry.model.Review;
import com.anhthu.jewelry.model.User;
import com.anhthu.jewelry.repository.OrderRepository;
import com.anhthu.jewelry.repository.ProductRepository;
import com.anhthu.jewelry.repository.ReviewRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class ReviewService {

    @Autowired
    private ReviewRepository reviewRepository;

    @Autowired
    private OrderRepository orderRepository;

    @Autowired
    private ProductRepository productRepository;

    public List<Review> getReviewsByProduct(Integer productId) {
        return reviewRepository.findByProduct_ProductIdOrderByCreatedAtDesc(productId);
    }

    public List<Review> getAllReviews() {
        return reviewRepository.findAll();
    }

    public boolean canUserReview(User user, Integer productId) {
        if (user == null) return false;
        return orderRepository.existsByUserAndProductAndCompletedStatus(user, productId);
    }

    public Review addReview(User user, Integer productId, Integer rating, String comment) {
        if (!canUserReview(user, productId)) {
            throw new RuntimeException("Bạn phải mua sản phẩm này và hoàn thành đơn hàng mới được đánh giá.");
        }
        Product product = productRepository.findById(productId)
                .orElseThrow(() -> new RuntimeException("Product not found"));

        Review review = new Review();
        review.setUser(user);
        review.setProduct(product);
        review.setRating(rating);
        review.setComment(comment);
        return reviewRepository.save(review);
    }

    public void deleteReview(Integer reviewId) {
        reviewRepository.deleteById(reviewId);
    }
}
