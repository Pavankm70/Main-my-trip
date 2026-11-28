package com.makemytrip.makemytrip.controllers;

import com.makemytrip.makemytrip.models.ModerationActionRequest;
import com.makemytrip.makemytrip.models.Users;
import com.makemytrip.makemytrip.services.AuthSessionService;
import com.makemytrip.makemytrip.services.ReviewService;
import jakarta.servlet.http.HttpServletRequest;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/admin/reviews")
@CrossOrigin(origins = {"http://localhost:3000", "http://127.0.0.1:3000"}, allowCredentials = "true")
public class AdminReviewController {

    @Autowired
    private ReviewService reviewService;

    @Autowired
    private AuthSessionService authSessionService;

    @GetMapping("/reports")
    public ResponseEntity<List<Map<String, Object>>> getReportedContent(
            HttpServletRequest request,
            @RequestParam(required = false, defaultValue = "PENDING") String status) {
        // Enforce administrative privileges
        authSessionService.authenticateAdmin(request);
        List<Map<String, Object>> reports = reviewService.getReportedContentForAdmin(status);
        return ResponseEntity.ok(reports);
    }

    @PutMapping("/{id}/moderate")
    public ResponseEntity<Map<String, String>> moderateReview(
            HttpServletRequest request,
            @PathVariable String id,
            @RequestBody ModerationActionRequest actionRequest) {
        Users adminUser = authSessionService.authenticateAdmin(request);
        reviewService.moderateReview(id, actionRequest.getAction(), actionRequest.getNotes(), adminUser);
        return ResponseEntity.ok(Map.of(
                "message", "Moderation action executed successfully",
                "action", actionRequest.getAction()
        ));
    }

    @PutMapping("/replies/{id}/moderate")
    public ResponseEntity<Map<String, String>> moderateReply(
            HttpServletRequest request,
            @PathVariable String id,
            @RequestBody ModerationActionRequest actionRequest) {
        Users adminUser = authSessionService.authenticateAdmin(request);
        reviewService.moderateReply(id, actionRequest.getAction(), actionRequest.getNotes(), adminUser);
        return ResponseEntity.ok(Map.of(
                "message", "Reply moderation action executed successfully",
                "action", actionRequest.getAction()
        ));
    }
}

