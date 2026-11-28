# Booking Cancellation and Refund Management System
**MakeMyTour Internship Project — Task 1 Deliverable Documentation & Security Audit**

---

## 1. Feature Overview & Architecture

The **Booking Cancellation and Refund Management System** provides an end-to-end workflow enabling customers to cancel flight and hotel reservations directly from their profile dashboard, preview and calculate partial refunds based on predefined policies, restore seats or hotel rooms atomically, track refund progress via an interactive visual timeline, and empower administrators to audit and manage refund payout statuses.

### Architectural Highlights
- **Layered Spring Boot 3 Architecture**: Clean separation among Controllers (`BookingController`, `AdminController`, `UserController`), Security & Session Management (`AuthSessionService`), Business Services (`BookingService`, `RefundCalculationService`), Repositories (`UserRepository`, `FlightRepository`, `HotelRepository`), and Domain Models (`Users`, `Flight`, `Hotel`).
- **Server-Side Authenticated Principal Verification**: Customer and administrative identity are derived strictly from the server-side verified principal via `Authorization: Bearer <token>`. Client-supplied IDs in request parameters or bodies are never trusted as proof of identity. Cross-user access is blocked with HTTP 403 Forbidden.
- **Embedded Document Persistence**: Extends existing MongoDB Atlas `users` documents without creating unnecessary secondary collections. Each booking inside `users.bookings` retains complete immutability for its historical booking parameters while maintaining its own cancellation and refund lifecycle state.
- **Atomic Concurrency-Proof Inventory Restoration**: Utilizes MongoDB's atomic document-level locking via `MongoTemplate.updateFirst` with an `elemMatch` condition (`bookingStatus != "CANCELLED"`). Inventory restoration is executed via atomic `$inc` operators **only if** the status transition succeeds in the database, guaranteeing exactly-once inventory restoration under concurrent requests.
- **BigDecimal Financial Computation**: All refund calculations adhere strictly to `BigDecimal` with 2 decimal places and `RoundingMode.HALF_UP` rounding.
- **Modern Responsive Frontend**: Built with Next.js 15, React 19, TypeScript, and Tailwind CSS. Provides a live modal preview (`CancellationDialog`), an interactive visual refund tracker (`RefundTracker`), and an administrative management dashboard tab (`AdminRefundManagement`).

---

## 2. Modified and Newly Created Files

### Backend Files
| File Path | Status | Primary Responsibility |
|---|---|---|
| `src/main/java/com/makemytrip/makemytrip/models/Users.java` | Modified | Added backward-compatible fields to embedded `Users.Booking` (`id`, `createdAt`, `bookingStatus`, `cancellationReason`, `cancellationNote`, `cancelledAt`, `refundId`, `refundStatus`, `originalAmount`, `refundPercentage`, `refundAmount`, `nonRefundableAmount`, `refundPolicyId`, `expectedRefundAt`, `refundUpdatedAt`, `refundUpdatedBy`). Added session `token` and missing setters (`setEmail`, `setId`). |
| `src/main/java/com/makemytrip/makemytrip/models/CancellationReason.java` | **New** | Predefined enum-like constant class and validation helper (`isValid()`) for all 8 business cancellation reasons. |
| `src/main/java/com/makemytrip/makemytrip/models/RefundStatus.java` | **New** | Constants and state machine validation helper (`isValidTransition()`) for `PENDING`, `PROCESSED`, `COMPLETED`, `REQUIRES_REVIEW`, and `FAILED`. |
| `src/main/java/com/makemytrip/makemytrip/models/CancellationRequest.java` | **New** | Request payload DTO carrying `userId`, `bookingId`, `reason`, and optional `cancellationNote`. |
| `src/main/java/com/makemytrip/makemytrip/models/RefundCalculationResult.java` | **New** | DTO returning financial refund calculation preview and policy details. |
| `src/main/java/com/makemytrip/makemytrip/models/RefundStatusUpdateRequest.java` | **New** | Request payload DTO for administrative refund status modifications with audit notes. |
| `src/main/java/com/makemytrip/makemytrip/models/RefundSummaryDTO.java` | **New** | Flattened summary DTO for admin dashboard table display, status filtering, and audit trail tracking (`refundUpdatedBy`). |
| `src/main/java/com/makemytrip/makemytrip/exceptions/UnauthorizedException.java` | **New** | Custom runtime exception mapped to HTTP 401 Unauthorized for unauthenticated requests. |
| `src/main/java/com/makemytrip/makemytrip/services/AuthSessionService.java` | **New** | Secure session management service issuing tokens on login/signup, verifying server-side principals from `Authorization` headers, and enforcing ADMIN roles. |
| `src/main/java/com/makemytrip/makemytrip/services/RefundCalculationService.java` | **New** | Dedicated service implementing the 24-hour 50% refund calculation, configurable threshold properties, exact `Duration` boundary checks, and `BigDecimal` rounding. |
| `src/main/java/com/makemytrip/makemytrip/services/BookingService.java` | Modified | Added `previewCancellation`, atomic `cancelBooking` (with database-level conditional update and `$inc` inventory restoration), `getUserRefunds`, `getRefundDetails`, `getAllRefundsForAdmin`, and `updateRefundStatus` with state machine validation and audit recording. |
| `src/main/java/com/makemytrip/makemytrip/controllers/BookingController.java` | Modified | Exposed authenticated endpoints: `GET /booking/cancel/preview`, `POST /booking/cancel`, `GET /booking/refunds`, and `GET /booking/refunds/{refundId}` with server-side principal verification and cross-user ownership guards. |
| `src/main/java/com/makemytrip/makemytrip/controllers/AdminController.java` | Modified | Exposed authenticated administrative endpoints: `GET /admin/refunds` and `PUT /admin/refunds/{refundId}/status` requiring verified ADMIN role. |
| `src/main/java/com/makemytrip/makemytrip/controllers/UserController.java` | Modified | Generates and attaches verified session tokens to `Users` upon successful `login` and `signup`. |
| `src/main/java/com/makemytrip/makemytrip/config/GlobalExceptionHandler.java` | Modified | Standardized exception handling: `UnauthorizedException` (401), `SecurityException` (403), `IllegalArgumentException` (400), and `IllegalStateException` (409 Conflict). |
| `src/main/resources/application.properties` | Modified | Added configurable properties for refund policy windows, percentages, and dual support for `${MONGODB_URI:${MONGO_DB_URI:...}}`. |
| `src/test/java/com/makemytrip/makemytrip/RefundCalculationServiceTest.java` | **New** | Unit test suite (7 test cases) covering `BigDecimal` financial math, half-up rounding, exact 24-hour boundary, and 24h + 1s review routing. |
| `src/test/java/com/makemytrip/makemytrip/BookingCancellationIntegrationTest.java` | **New** | Full integration test suite (16 test methods) testing end-to-end cancellation, atomic concurrency safety, authentication enforcement, cross-user denial, and Atlas persistence. |

### Frontend Files
| File Path | Status | Primary Responsibility |
|---|---|---|
| `makemytour/src/api/index.js` | Modified | Added client API methods with automatic `Authorization: Bearer <token>` attachment: `previewcancellation`, `cancelbooking`, `getuserrefunds`, `getrefunddetails`, `getadminrefunds`, and `updateadminrefundstatus`. |
| `makemytour/src/components/CancellationDialog.tsx` | **New** | Reusable modal dialog with booking summary, live calculation preview, predefined reason selector, note input, and cancellation trigger. |
| `makemytour/src/components/RefundTracker.tsx` | **New** | Visual timeline component depicting refund progression, financial details, policy information, and resolution estimates. |
| `makemytour/src/pages/profile/index.tsx` | Modified | Extended "My Bookings" with status badges (`CONFIRMED`, `CANCELLED`), cancellation modal triggers, and embedded refund tracking. |
| `makemytour/src/pages/admin/index.tsx` | Modified | Added 4th navigation tab "Refunds" with `AdminRefundManagement` data table, status filtering, and modal status update actions. |

---

## 3. Predefined Cancellation Reasons

All cancellation requests must supply one of the following exact reasons:
1. `Change in travel plans`
2. `Found a better alternative`
3. `Flight or hotel schedule change`
4. `Personal reasons`
5. `Medical emergency`
6. `Duplicate booking`
7. `Incorrect booking details`
8. `Other` (allows optional user-supplied explanation note)

*Validation:* If the reason string does not match any entry in this whitelist, `RefundCalculationService` and `BookingService` reject the request with `IllegalArgumentException: Invalid cancellation reason. Must be one of the predefined options.` (HTTP 400).

---

## 4. Refund Policy & Mathematical Precision

### Configurable Policy Parameters (`application.properties`)
```properties
makemytrip.refund.standard-window-hours=24
makemytrip.refund.standard-percentage=50.0
makemytrip.refund.expected-timeline=Estimated 5-7 business days
makemytrip.refund.review-timeline=Pending administrative policy review (1-2 business days)
```

### Calculation Rules & Exact Boundary
1. **Eligible Window ($\le 24$ hours)**:
   - Evaluated using `Duration.between(reservationTime, cancellationTime).compareTo(Duration.ofHours(standardWindowHours)) <= 0`.
   - **At exactly 24 hours (24h 0m 0s)**: Duration comparison returns `0 <= 0` $\rightarrow$ qualifies for **50% refund**.
   - Formula:
     $$\text{refundAmount} = \text{round}\left(\text{originalAmount} \times \frac{50}{100}, 2, \text{HALF\_UP}\right)$$
     $$\text{nonRefundableAmount} = \text{originalAmount} - \text{refundAmount}$$
   - Policy ID: `STANDARD_24H_50_PERCENT`
   - Initial Refund Status: `PENDING`
2. **Outside Standard Window ($> 24$ hours)**:
   - **At 24 hours and 1 second**: Duration comparison returns `> 0` $\rightarrow$ routes to administrative manual review.
   - Policy ID: `MANUAL_POLICY_REVIEW`
   - Initial Refund Status: `REQUIRES_REVIEW`
   - Automatic refund amount: `0.00` (non-refundable: `originalAmount`), pending administrator audit. No arbitrary percentages are invented.
3. **Safety Bounds**:
   - Refund amount is strictly bounded: $0.00 \le \text{refundAmount} \le \text{originalAmount}$.
   - Non-negative assertions prevent negative refund amounts or refunds exceeding the original booking amount.

---

## 5. Refund Status Lifecycle & State Transitions

```mermaid
stateDiagram-v2
    [*] --> CONFIRMED : Initial Booking
    CONFIRMED --> PENDING : Cancellation (<= 24h)
    CONFIRMED --> REQUIRES_REVIEW : Cancellation (> 24h)
    PENDING --> PROCESSED : Admin approves payout batch
    PENDING --> REQUIRES_REVIEW : Admin flags for review
    PENDING --> FAILED : Payment gateway / bank failure
    REQUIRES_REVIEW --> PROCESSED : Admin resolves & approves
    REQUIRES_REVIEW --> FAILED : Admin denies refund
    PROCESSED --> COMPLETED : Settlement confirmed (terminal)
    PROCESSED --> FAILED : Transfer failed (terminal)
    COMPLETED --> [*]
    FAILED --> [*]
```

### State Machine Transition Rules
- **Terminal States**: `COMPLETED` and `FAILED` are terminal. Any attempt to transition a completed or failed refund back to `PENDING` or `PROCESSED` is rejected with `IllegalStateException` (HTTP 409).
- **Distinction Between PROCESSED and COMPLETED**:
  - `PROCESSED`: Administrative approval for disbursement batch.
  - `COMPLETED`: Final administrative reconciliation. The mock/manual workflow does not claim that automated monetary wire transfers were initiated.
- **Audit Trail**: Every administrative status update records `refundUpdatedBy` (the verified admin's user ID), `refundUpdatedAt` (timestamp), and the admin's audit note.

---

## 6. Concurrent Cancellation Safety & Inventory Restoration

- **Atomic Conditional Database Update**:
  - `BookingService.cancelBooking` issues a MongoDB conditional update:
    ```java
    Query query = new Query(Criteria.where("_id").is(userId)
        .and("bookings").elemMatch(Criteria.where("id").is(bookingId)
            .and("bookingStatus").ne("CANCELLED")));
    UpdateResult result = mongoTemplate.updateFirst(query, update, Users.class);
    ```
  - Only the single request that executes when `bookingStatus != "CANCELLED"` modifies the document (`modifiedCount == 1`).
  - Concurrent requests receive `modifiedCount == 0` and are immediately rejected with `IllegalStateException`.
- **Atomic Inventory Restoration**:
  - Inventory is restored **only if** `result.getModifiedCount() == 1`.
  - Seats and rooms are restored using MongoDB's atomic `$inc` operator:
    ```java
    mongoTemplate.updateFirst(Query.query(Criteria.where("_id").is(flightId)),
        new Update().inc("availableSeats", seats), Flight.class);
    ```
  - Even under high concurrency (verified with 10 simultaneous threads), inventory is restored **exactly once**.

---

## 7. Security & Authorization Model

1. **Server-Side Identity Verification**:
   - Every cancellation and refund endpoint inspects the `Authorization: Bearer <token>` header.
   - `AuthSessionService` resolves the verified server-side principal.
   - If the header is missing or the token is invalid/expired, `UnauthorizedException` is thrown (HTTP 401 Unauthorized).
2. **Cross-User Ownership Enforcement**:
   - A user can only preview or cancel bookings that belong to their own account.
   - Attempts to pass another user's `userId` or operate on another user's booking/refund are rejected with `SecurityException` (HTTP 403 Forbidden).
3. **Role-Based Admin Protection**:
   - Administrative endpoints (`GET /admin/refunds`, `PUT /admin/refunds/{refundId}/status`) verify that the authenticated principal possesses the `ADMIN` role.
   - Requests from users with the `USER` role are rejected with `SecurityException` (HTTP 403 Forbidden).

---

## 8. API Endpoint Reference

| Method | Endpoint | Auth | Description / Status Codes |
|---|---|---|---|
| `GET` | `/booking/cancel/preview?userId={u}&bookingId={b}` | User | Previews refund amount and turnaround time. (`200 OK`, `401 Unauthorized`, `403 Forbidden`, `400 Bad Request`) |
| `POST` | `/booking/cancel` | User | Submits cancellation request. Identity derived from server principal. (`200 OK`, `401 Unauthorized`, `403 Forbidden`, `409 Conflict`) |
| `GET` | `/booking/refunds?userId={u}` | User | Lists cancelled bookings and refund statuses for authenticated user. (`200 OK`, `401 Unauthorized`, `403 Forbidden`) |
| `GET` | `/booking/refunds/{refundId}?userId={u}` | User | Fetches refund tracking details for a specific refund. (`200 OK`, `401 Unauthorized`, `403 Forbidden`, `404 Not Found`) |
| `GET` | `/admin/refunds?status={s}` | Admin | Retrieves all refund records across all users with optional status filter. (`200 OK`, `401 Unauthorized`, `403 Forbidden`) |
| `PUT` | `/admin/refunds/{refundId}/status` | Admin | Updates refund status with audit note. Records admin ID. (`200 OK`, `401 Unauthorized`, `403 Forbidden`, `409 Conflict`) |

---

## 9. Automated Test Verification Summary

### Backend Unit & Integration Tests
```
[INFO] Running com.makemytrip.makemytrip.BookingCancellationIntegrationTest
[INFO] Tests run: 16, Failures: 0, Errors: 0, Skipped: 0, Time elapsed: 36.87 s
[INFO] Running com.makemytrip.makemytrip.RefundCalculationServiceTest
[INFO] Tests run: 7, Failures: 0, Errors: 0, Skipped: 0, Time elapsed: 0.026 s
[INFO] 
[INFO] Results:
[INFO] Tests run: 23, Failures: 0, Errors: 0, Skipped: 0
[INFO] ------------------------------------------------------------------------
[INFO] BUILD SUCCESS
```

### Coverage Highlights (23 Tests Passed)
- **Authentication**: Missing/invalid auth tokens return HTTP 401 (`test21_missingAndInvalidAuthenticationRejected`).
- **Authorization**: Non-admin users cannot access admin endpoints (`test22_nonAdminAccessToAdminEndpointsRejected`).
- **Cross-User Protection**: Users cannot preview or cancel another user's bookings (`test23_crossUserCancellationAndPreviewBlocked`).
- **Concurrency Safety**: 10 simultaneous cancellation threads on the same booking result in exactly 1 success, 9 conflict rejections, and inventory restored exactly once (`test24_concurrentCancellationSafety_atomicRestoration`).
- **State Machine Transitions**: Transitions from `PENDING` $\rightarrow$ `PROCESSED` $\rightarrow$ `COMPLETED` succeed; terminal `COMPLETED` cannot reopen to `PENDING` (`test25_refundStatusTransitionEnforcement`).
- **Exact 24-Hour Boundary**: Exactly 24h qualifies for 50% refund; 24h + 1s routes to `REQUIRES_REVIEW` (`testExact24HoursBoundaryQualifies`, `testPast24HoursByOneSecondRequiresReview`).
- **Regression**: Existing signup, login, flight/hotel search, and normal booking workflows fully preserved (`test18_19_20_existingFunctionalityPreserved`).

### Frontend Production Build
```
Route (pages)                              Size     First Load JS
┌ ○ /                                      9.36 kB         175 kB
├ ○ /admin                                 5.56 kB         171 kB
├ ○ /book-flight/[id]                      5 kB            171 kB
├ ○ /book-hotel/[id]                       4.54 kB         170 kB
└ ○ /profile                               6.46 kB         172 kB
✓ Compiled successfully (Exit Code 0)
```

---

## 10. Local Execution Instructions

### Backend (Spring Boot on Port 8080)
```powershell
cd c:\Users\Admin\Downloads\make-my-trip-clone-springboot-main\make-my-trip-clone-springboot-main
.\mvnw.cmd spring-boot:run
```

### Frontend (Next.js on Port 3000)
```powershell
cd c:\Users\Admin\Downloads\make-my-trip-clone-springboot-main\make-my-trip-clone-springboot-main\makemytour
npm run dev
```

---

## 11. Atlas Data Preservation & Safety

- Existing database `makemytrip_dev` collections (`users`, `flight`, `hotels`) remain completely intact.
- No collections were deleted, dropped, or duplicated.
- Integration tests generate uniquely identified temporary test entities (`testSuffix`), verify functionality, and preserve original production documents.
- Active branch is `recovery-and-safe-preparation`.

---

## 12. Frontend-Backend Authentication Token Integration Fix

### Root Cause
When a user opened or refreshed their `/profile` page, the component triggered `getuserbyemail(user.email)`. The database-returned `Users` document does not persist ephemeral session tokens in the database, so `token` was `null`. When `dispatch(setUser(freshUser))` executed, the Redux store and `localStorage.getItem("user")` were overwritten with `token: null`. Consequently, subsequent calls to `previewcancellation` and `cancelbooking` sent requests without an `Authorization` header, causing the backend to reject them with HTTP 401 (`Missing Authorization token`).

### Architecture Fix
1. **Dedicated Token Storage**: The session token is now stored independently under `localStorage.setItem("token", token)` upon signup and login.
2. **Redux Token Preservation**: `userSlice.reducers.setUser` in `store/index.js` checks and preserves any active token when user profile refreshes occur without a token payload.
3. **Backend Session Attachment**: `UserController.getuserbyemail` and `editprofile` automatically attach the user's active session token using `authSessionService.getActiveTokenForUser(user.getId())`.
4. **Global Axios Interceptor**: Configured an Axios request interceptor in `makemytour/src/api/index.js` that checks `localStorage.getItem("token")` and `user.token` / `user.id`, automatically injecting `Authorization: Bearer <token>` into all backend requests.
5. **ID Resolution**: `CancellationDialog.tsx` resolves `user?.id || user?._id`, guaranteeing valid user and booking identifiers are passed.
6. **Graceful Expiration Handling**: `CancellationDialog.tsx` intercepts HTTP 401 errors and displays user-friendly session expiration alerts.
