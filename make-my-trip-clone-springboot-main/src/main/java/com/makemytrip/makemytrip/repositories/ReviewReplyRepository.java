package com.makemytrip.makemytrip.repositories;

import com.makemytrip.makemytrip.models.ReviewReply;
import org.springframework.data.mongodb.repository.MongoRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface ReviewReplyRepository extends MongoRepository<ReviewReply, String> {

    List<ReviewReply> findByReviewIdAndStatusOrderByCreatedAtAsc(String reviewId, String status);

    List<ReviewReply> findByReviewIdOrderByCreatedAtAsc(String reviewId);

    List<ReviewReply> findByUserId(String userId);

    void deleteByReviewId(String reviewId);
}

