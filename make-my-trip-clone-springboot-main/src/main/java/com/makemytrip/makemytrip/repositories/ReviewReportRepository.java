package com.makemytrip.makemytrip.repositories;

import com.makemytrip.makemytrip.models.ReviewReport;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.mongodb.repository.MongoRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface ReviewReportRepository extends MongoRepository<ReviewReport, String> {

    Optional<ReviewReport> findByContentIdAndReporterUserId(String contentId, String reporterUserId);

    Page<ReviewReport> findByStatusOrderByCreatedAtDesc(String status, Pageable pageable);

    List<ReviewReport> findByStatusOrderByCreatedAtDesc(String status);

    List<ReviewReport> findByContentId(String contentId);

    int countByContentId(String contentId);

    void deleteByContentId(String contentId);
}

