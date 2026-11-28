package com.makemytrip.makemytrip.repositories;

import com.makemytrip.makemytrip.models.Review;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.mongodb.repository.MongoRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface ReviewRepository extends MongoRepository<Review, String> {

    Page<Review> findByTargetTypeAndTargetIdAndStatus(String targetType, String targetId, String status, Pageable pageable);

    Page<Review> findByTargetTypeAndTargetIdAndStatusAndRating(String targetType, String targetId, String status, int rating, Pageable pageable);

    List<Review> findByTargetTypeAndTargetIdAndStatus(String targetType, String targetId, String status);

    List<Review> findByTargetTypeAndTargetId(String targetType, String targetId);

    List<Review> findByUserId(String userId);

    Optional<Review> findByUserIdAndBookingId(String userId, String bookingId);

    Optional<Review> findByBookingId(String bookingId);

    Page<Review> findByStatus(String status, Pageable pageable);

    List<Review> findByReportCountGreaterThan(int threshold);
}

