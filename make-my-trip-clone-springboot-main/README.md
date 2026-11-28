# MakeMyTour - Full-Stack Travel Booking Platform (MakeMyTrip Clone)

MakeMyTour is an enterprise-grade full-stack travel reservation platform inspired by MakeMyTrip. It features a decoupled client-server architecture with a **Spring Boot 3.4.1 (Java 17)** backend, **MongoDB** database, and a **Next.js 15 (React 19)** frontend with **Redux Toolkit** and **Tailwind CSS**.

---

## Architecture Overview

```
[ Next.js 15 / React 19 Frontend ]  <-- REST APIs (Axios) -->  [ Spring Boot 3.4.1 Backend ]  <-- Spring Data -->  [ MongoDB Database ]
    Port: 3000                                                    Port: 8080                                           Port: 27017
```

---

## Prerequisites

1. **Java Development Kit (JDK):** Version 17 or higher (Verified with OpenJDK 21 LTS).
2. **Node.js & npm:** Node.js v18+ (Verified with Node.js v24.22.1 and npm 11.19.1).
3. **MongoDB:** MongoDB Community Server (v6.x or v7.x) running locally on port 27017 or a MongoDB Atlas cloud cluster.
4. **Apache Maven:** Bundled via `./mvnw` / `mvnw.cmd` wrapper.

---

## Quick Start Guide

### 1. Database Setup (MongoDB)

1. Ensure your MongoDB instance is running.
   - **Local instance:** `mongodb://localhost:27017/makemytrip_dev`
   - **MongoDB Atlas:** Obtain your connection string from the Atlas dashboard.
2. Configure environment variables or use the default local fallback:
   - If using Atlas or a custom URI, copy `.env.example` to `.env` or set `MONGODB_URI`:
     ```bash
     export MONGODB_URI="mongodb+srv://<username>:<password>@cluster0.mongodb.net/makemytrip_dev?retryWrites=true&w=majority"
     ```

### 2. Backend Setup & Startup (Spring Boot)

1. Open a terminal and navigate to the backend folder:
   ```bash
   cd make-my-trip-clone-springboot-main
   ```
2. Build the project:
   ```powershell
   .\mvnw.cmd clean compile
   ```
3. Run the Spring Boot application:
   ```powershell
   .\mvnw.cmd spring-boot:run
   ```
   *The backend will start on:* `http://localhost:8080`
4. Verify backend health:
   - Visit: `http://localhost:8080/`
   - Expected output: `"✅ It's running on port 8080!"`

### 3. Frontend Setup & Startup (Next.js)

1. Open a new terminal and navigate to the frontend directory:
   ```bash
   cd make-my-trip-clone-springboot-main/makemytour
   ```
2. Install dependencies (honoring `package-lock.json`):
   ```bash
   npm ci
   ```
3. Start the Next.js development server:
   ```bash
   npm run dev
   ```
   *The frontend will start on:* `http://localhost:3000`

---

## API Documentation Summary

| Method | Endpoint | Description |
|---|---|---|
| `GET` | `/` | Health check |
| `GET` | `/flight` | Fetch all available flights |
| `GET` | `/hotel` | Fetch all available hotels |
| `POST` | `/user/signup` | Register a new user |
| `POST` | `/user/login` | Authenticate user credentials (issues `MK_SESSION` cookie) |
| `GET` | `/user/me` | Fetch active user session & CSRF token |
| `POST` | `/user/logout` | Invalidate session & clear cookies |
| `GET` | `/user/email?email=...` | Fetch user profile by email |
| `POST` | `/user/edit?id=...` | Update user profile details |
| `POST` | `/booking/flight` | Book flight seats |
| `POST` | `/booking/hotel` | Book hotel rooms |
| `GET` | `/booking/cancel/preview` | Preview refund amount for a booking |
| `POST` | `/booking/cancel` | Cancel booking with atomic inventory restoration |
| `GET` | `/booking/refunds` | Get user refunds list |
| `GET` | `/booking/refunds/{refundId}` | Get single refund detail & timeline |
| `GET` | `/reviews` | Get reviews for a flight or hotel |
| `POST` | `/reviews` | Submit a review with rating and optional photos |
| `POST` | `/reviews/{id}/vote` | Upvote a review |
| `POST` | `/reviews/{id}/report` | Report an abusive review |
| `GET` | `/admin/users` | List all registered users (Admin) |
| `POST` | `/admin/flight` | Add a new flight (Admin) |
| `PUT` | `/admin/flight/{id}` | Update existing flight (Admin) |
| `POST` | `/admin/hotel` | Add a new hotel (Admin) |
| `PUT` | `/admin/hotel/{id}` | Update existing hotel (Admin) |
| `GET` | `/admin/refunds` | List all user refunds with audit trail (Admin) |
| `PUT` | `/admin/refunds/{id}/status` | Update refund status with audit note (Admin) |
| `GET` | `/admin/reviews` | Moderation queue for user reviews (Admin) |
| `POST` | `/admin/reviews/{id}/action` | Approve/reject review (Admin) |
| `POST` | `/admin/reviews/{id}/reply` | Official response to review (Admin) |

---

## Database Collections & Models

- **`users`**: User credentials (BCrypt encrypted password), personal info, and embedded `bookings` array with status and refund metadata.
- **`flight`**: Flight schedules, origin/destination cities, departure/arrival times, seat inventory, base fare.
- **`hotels`**: Hotel details, location city, room inventory, price per night, amenities list.
- **`reviews`**: Ratings (1-5 stars), text comments, verified booking flag, status, and attached photo paths.
- **`review_reports`**: Moderation reports submitted by users for inappropriate reviews.
- **`review_votes`**: Helpful vote tracking to ensure 1 vote per user per review.
- **`review_replies`**: Official vendor/admin responses to customer reviews.
