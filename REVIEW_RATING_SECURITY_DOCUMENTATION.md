# MakeMyTour — Task 2: Complete Review & Rating System + HttpOnly Cookie Security Upgrade

## Executive Summary

As part of the **Java Spring Boot Internship Task 2**, the MakeMyTour travel booking platform has been extended with a full-stack, production-grade **Review & Rating System** for Hotels and Flights, combined with an **HttpOnly Cookie Security Upgrade** for session management and **CSRF Protection**.

All work was completed strictly on the active Git branch `recovery-and-safe-preparation`, fully preserving existing training project features (user auth, search, booking, admin inventory) and Task 1 (Booking Cancellation & Refund Management).

---

## Architecture Overview

```mermaid
flowchart TD
    subgraph Browser ["Next.js 15 Client (Port 3000)"]
        UI["ReviewSection / ReviewFormDialog / ReportDialog"]
        AdminUI["Admin Dashboard (Review Moderation Tab)"]
        Axios["Shared Axios Client (withCredentials=true)"]
    end

    subgraph SecurityLayer ["Spring Boot Security & Interceptor (Port 8080)"]
        CORS["Strict CORS (localhost:3000, credentials=true)"]
        CSRF["CsrfInterceptor (Validates X-CSRF-TOKEN on POST/PUT/DELETE)"]
        AuthSess["AuthSessionService (Extracts MK_SESSION cookie)"]
    end

    subgraph BackendServices ["Spring Boot 3.4.1 Services"]
        RevCtrl["ReviewController & AdminReviewController"]
        UserCtrl["UserController (HttpOnly Cookie & CSRF Issuer)"]
        RevSvc["ReviewService"]
        FileSvc["FileStorageService (Magic Bytes & 5MB Limit)"]
    end

    subgraph Storage ["Persistent Storage"]
        Atlas[("MongoDB Atlas (makemytrip_dev)")]
        Disk["Local Filesystem (uploads/reviews/)"]
    end

    UI --> Axios
    AdminUI --> Axios
    Axios -->|Cookie: MK_SESSION + Header: X-CSRF-TOKEN| CORS
    CORS --> CSRF
    CSRF --> AuthSess
    AuthSess --> RevCtrl
    AuthSess --> UserCtrl
    RevCtrl --> RevSvc
    RevCtrl --> FileSvc
    FileSvc --> Disk
    RevSvc --> Atlas
```

---

## 1. Review & Rating System

### A. Data Models and MongoDB Collections

Four dedicated collections were created in the existing MongoDB Atlas database (`makemytrip_dev`):

1. **`reviews`** (`Review.java`):
   - Stores traveler reviews with fields: `userId`, `userFullName`, `userEmail`, `targetType` (`HOTEL` or `FLIGHT`), `targetId`, `targetName`, `bookingId`, `rating` (1–5), `title`, `comment`, `photos` (List of URLs), `helpfulCount`, `reportCount`, `status` (`APPROVED`, `HIDDEN`, `REPORTED`), `createdAt`, `updatedAt`.
   - **Compound Indexes:**
     - `{ "targetType": 1, "targetId": 1 }`
     - `{ "targetType": 1, "targetId": 1, "status": 1, "createdAt": -1 }`
     - `{ "userId": 1, "bookingId": 1 }` (unique constraint ensuring one review per confirmed booking).

2. **`review_replies`** (`ReviewReply.java`):
   - Stores replies to reviews with fields: `reviewId`, `userId`, `userFullName`, `userEmail`, `replyText`, `status`, `reportCount`, `createdAt`.
   - **Compound Index:** `{ "reviewId": 1, "status": 1, "createdAt": 1 }`.

3. **`review_reports`** (`ReviewReport.java`):
   - Stores inappropriate content reports with fields: `contentId`, `contentType` (`REVIEW` or `REPLY`), `reporterUserId`, `reporterEmail`, `reason`, `details`, `status` (`PENDING`, `RESOLVED`, `DISMISSED`), `createdAt`.
   - **Unique Index:** `{ "contentId": 1, "reporterUserId": 1 }` (prevents duplicate reports from the same user).

4. **`review_votes`** (`ReviewVote.java`):
   - Tracks helpful votes with fields: `reviewId`, `userId`, `createdAt`.
   - **Unique Index:** `{ "reviewId": 1, "userId": 1 }` (guarantees one vote per user).

---

### B. Verified Booking Eligibility & Duplicate Prevention

- **Eligibility Rule:** Only users who possess a `CONFIRMED` booking reservation in their user profile matching the target entity (`type == 'Hotel'` for hotels, `type == 'Flight'` for flights) and target entity ID (`bookingId == targetId`) are permitted to submit reviews.
- **Duplicate Prevention:** Before creating a review, the server checks `reviewRepository.findByBookingId(bookingReservationId)`. If an existing review is found, an `IllegalStateException` is thrown.
- **Self-Review & Edit Guard:** Authors can edit their own reviews (`PUT /reviews/{id}`). Non-authors are forbidden (`HTTP 403`).

---

### C. Photo Upload & Magic Bytes Security Validation

- **Secure Storage (`FileStorageService.java`):** Photos are stored on the server's filesystem under `uploads/reviews/` with UUID-generated filenames to prevent path traversal and collision.
- **Binary Magic Bytes Inspection:**
  - `JPEG`: starts with `0xFF, 0xD8, 0xFF`
  - `PNG`: starts with `0x89, 0x50, 0x4E, 0x47` (`.PNG`)
  - `WebP`: starts with `RIFF` and contains `WEBP` at bytes 8–11
  - Any file failing magic bytes verification (e.g. disguised `.exe`, `.html`, `.js`, or `.sh` files) is immediately rejected with `IllegalArgumentException`.
- **Photo Limits:** Enforces a maximum of 5 photographs per review and a strict 5MB size limit per file. Binary photo blobs are never stored inside user or review documents.

---

### D. Helpful Voting with Atomic Database Updates

- **Atomic Toggle:** Users can vote reviews as helpful (`POST /reviews/{id}/vote`).
  - If the user has not voted yet, a `ReviewVote` record is inserted and `helpfulCount` is incremented atomically using MongoDB's `$inc` operator.
  - If the user has already voted, the `ReviewVote` record is deleted and `helpfulCount` is decremented atomically.
- **Self-Vote Prevention:** If `review.userId.equals(currentUserId)`, voting is rejected with `IllegalArgumentException("You cannot mark your own review as helpful")`.

---

### E. Content Reporting & Moderation

- **Predefined Reasons Whitelist:**
  - `Spam`
  - `Offensive language`
  - `Fake or misleading review`
  - `Irrelevant content`
  - `Harassment`
  - `Inappropriate photographs`
  - `Other`
- **Duplicate Prevention:** A user can only report a specific review or reply once. Duplicate reports throw `IllegalStateException`.
- **Admin Moderation Actions:**
  - `APPROVE`: Unhides review/reply, sets status to `APPROVED`, resets `reportCount` to 0, and marks reports `RESOLVED`.
  - `HIDE`: Sets status to `HIDDEN`, removes it from public feeds, marks reports `RESOLVED`.
  - `DELETE`: Permanently deletes review/reply, cascades deletion to replies, votes, and photo files on disk.
  - `DISMISS`: Dismisses reports as `DISMISSED` without altering the review.

---

## 2. HttpOnly Cookie Security & CSRF Protection

### A. HttpOnly Cookie Sessions (`MK_SESSION`)

- **Architecture:** Replaced localStorage session token transmission with secure, server-side session cookies. The existing custom session management in `AuthSessionService.java` is preserved (not converted to JWT).
- **Cookie Attributes:**
  - `Name`: `MK_SESSION`
  - `HttpOnly`: `true` (inaccessible to frontend JavaScript and XSS attacks)
  - `Path`: `/`
  - `SameSite`: `Lax` (safely transmitted across Next.js port 3000 and Spring Boot port 8080)
  - `Secure`: Dynamically set based on request protocol (`request.isSecure()`)
  - `Max-Age`: 7 days on login/signup, `0` on logout
- **Token Removal:** Raw session tokens are stripped (`token: null`) from all JSON response bodies (`login`, `signup`, `getuserbyemail`, `editprofile`).

### B. CSRF Defense

- **CSRF Token Generation:** Each session is paired with a cryptographically secure random token (`csrf_<uuid>`).
- **CSRF Cookie:** Issued as `XSRF-TOKEN` (`HttpOnly=false`, `SameSite=Lax`, `Path=/`) so frontend Axios clients can read and include it.
- **CSRF Interceptor (`CsrfInterceptor.java`):**
  - Mutating HTTP methods (`POST`, `PUT`, `DELETE`, `PATCH`) carrying the `MK_SESSION` cookie are intercepted.
  - Compares the `X-CSRF-TOKEN` (or `X-XSRF-TOKEN`) request header against the server-side session token.
  - If missing or mismatched, returns `HTTP 403 Forbidden` (`{"error": "Invalid or missing CSRF token"}`).
  - Public endpoints (`/user/login`, `/user/signup`, `/user/logout`, `/auth/csrf`) and static assets (`/uploads/**`) are exempt.

### C. CORS Configuration

- Configured in `SecurityConfig.java`:
  - `allowedOrigins("http://localhost:3000", "http://127.0.0.1:3000")`
  - `allowedMethods("GET", "POST", "PUT", "DELETE", "OPTIONS", "PATCH")`
  - `allowCredentials(true)`
  - Replaced legacy `@CrossOrigin(origins = "*")` with explicit origins to prevent credentialed CORS rejection.

---

## 3. API Endpoints Reference

| Method | Endpoint | Description | Auth Required |
|---|---|---|---|
| `GET` | `/auth/csrf` | Fetch CSRF token for guest/initial load | Public |
| `POST` | `/user/login` | Sets `MK_SESSION` and `XSRF-TOKEN` cookies | Public |
| `POST` | `/user/signup` | Creates user, sets cookies | Public |
| `POST` | `/user/logout` | Invalidates session, clears cookies (`Max-Age=0`) | Authenticated |
| `POST` | `/reviews/upload-photo` | Validates magic bytes, uploads image | Authenticated |
| `POST` | `/reviews` | Creates review with confirmed booking check | Authenticated |
| `GET` | `/reviews` | Queries reviews with rating/photo filters & sort | Public / Authenticated |
| `GET` | `/reviews/stats` | Aggregated average rating & distribution bars | Public |
| `GET` | `/reviews/eligibility` | Checks if current user has eligible booking | Authenticated |
| `PUT` | `/reviews/{id}` | Edits review (author only) | Author |
| `DELETE` | `/reviews/{id}` | Deletes review | Author or ADMIN |
| `POST` | `/reviews/{id}/vote` | Atomic helpful vote toggle | Authenticated (non-author) |
| `POST` | `/reviews/{id}/report` | Reports review with predefined reason | Authenticated |
| `POST` | `/reviews/{id}/replies` | Adds reply to review thread | Authenticated |
| `DELETE` | `/reviews/replies/{id}` | Deletes reply | Author or ADMIN |
| `POST` | `/reviews/replies/{id}/report`| Reports reply | Authenticated |
| `GET` | `/admin/reviews/reports` | Lists reported reviews and replies | ADMIN only |
| `PUT` | `/admin/reviews/{id}/moderate`| Moderation action (APPROVE/HIDE/DELETE/DISMISS) | ADMIN only |
| `PUT` | `/admin/reviews/replies/{id}/moderate`| Moderation action on reply | ADMIN only |

---

## 4. Test Verification & Results

### A. Backend Test Suite (36/36 Passed)

Executed against live MongoDB Atlas cluster `cluster0.nzxeeve.mongodb.net`:

1. **`ReviewServiceTest`** (10 Unit Tests):
   - Rating boundary validation (1–5 stars)
   - Booking eligibility enforcement
   - Confirmed booking review submission
   - Duplicate review prevention for identical reservation
   - Author-only editing permissions
   - Review deletion permissions (Author vs. Admin vs. Unauthorized)
   - Self-voting prevention & helpful count toggle
   - Content reporting reason validation & duplicate report guard
   - Admin moderation actions (`APPROVE`, `HIDE`, `DISMISS`)
   - Rating distribution calculation & percentage rounding
   - **Result: 10/10 PASSED**

2. **`ReviewIntegrationTest`** (3 Integration Tests):
   - HttpOnly cookie authentication and token removal from JSON body
   - Photo upload magic bytes validation (valid JPEG vs. malicious disguised payload)
   - Complete review lifecycle (create, list, filter, vote, reply, report, admin moderate)
   - **Result: 3/3 PASSED**

3. **`RefundCalculationServiceTest` & `BookingCancellationIntegrationTest`** (23 Task 1 Tests):
   - All 23 Task 1 cancellation & refund tests verified with zero regressions
   - **Result: 23/23 PASSED**

**Overall Maven Test Result: `BUILD SUCCESS` (36 tests run, 0 failures, 0 errors).**

---

### B. Live Endpoint Verification (27/27 Passed)

Executed using `scratch/verify_task2_live.js` against running Spring Boot server on port 8080:

- `[PASS]` 1. `GET /auth/csrf` returns 200 and CSRF cookie
- `[PASS]` 2. `POST /user/signup` returns 200
- `[PASS]` 3. Signup issues `MK_SESSION` HttpOnly cookie
- `[PASS]` 4. Raw token is omitted from JSON body (`token: null`)
- `[PASS]` 5. User ID resolved
- `[PASS]` 6. Mutating request with cookie but missing `X-CSRF-TOKEN` is rejected (403 Forbidden)
- `[PASS]` 7. `POST /reviews/upload-photo` with valid magic bytes returns 200 and photoUrl
- `[PASS]` 8. `GET /hotel` returns hotels without CORS or credential errors
- `[PASS]` 9. Eligibility before booking is false
- `[PASS]` 10. `POST /booking/hotel` creates confirmed booking
- `[PASS]` 11. Eligibility after booking is true
- `[PASS]` 12. `POST /reviews` creates verified review (201 Created)
- `[PASS]` 13. Duplicate review for same booking is rejected
- `[PASS]` 14. `GET /reviews/stats` returns updated rating stats
- `[PASS]` 15. `GET /reviews` returns paginated reviews list
- `[PASS]` 16. Self helpful vote is rejected
- `[PASS]` 17. User 2 toggles helpful vote ON (`helpfulCount=1`)
- `[PASS]` 18. User 2 toggles helpful vote OFF (`helpfulCount=0`)
- `[PASS]` 19. `POST /reviews/{id}/replies` adds reply (201 Created)
- `[PASS]` 20. `POST /reviews/{id}/report` files report successfully
- `[PASS]` 21. Duplicate report from same user is rejected
- `[PASS]` 22. Admin login returns 200 with HttpOnly session
- `[PASS]` 23. `GET /admin/reviews/reports` returns reported content
- `[PASS]` 24. `PUT /admin/reviews/{id}/moderate` HIDE succeeds
- `[PASS]` 25. `PUT /admin/reviews/{id}/moderate` APPROVE succeeds
- `[PASS]` 26. `POST /user/logout` returns 200
- `[PASS]` 27. Logout clears `MK_SESSION` and `XSRF-TOKEN` cookies (`Max-Age=0`)

---

### C. Frontend Production Build

- Ran `npm run build` in `makemytour`.
- Linting and TypeScript type checking completed with 0 errors.
- All 7 static and dynamic routes compiled successfully (Exit Code 0).

