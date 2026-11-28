package com.makemytrip.makemytrip.repositories;

import com.makemytrip.makemytrip.models.ReviewVote;
import org.springframework.data.mongodb.repository.MongoRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface ReviewVoteRepository extends MongoRepository<ReviewVote, String> {

    Optional<ReviewVote> findByReviewIdAndUserId(String reviewId, String userId);

    void deleteByReviewIdAndUserId(String reviewId, String userId);

    void deleteByReviewId(String reviewId);

    int countByReviewId(String reviewId);
}

