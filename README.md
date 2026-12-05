# MakeMyTour — Enterprise Full-Stack Travel Booking Platform (MakeMyTrip Clone)

[![Spring Boot](https://img.shields.io/badge/Spring%20Boot-3.4.1-brightgreen.svg?logo=springboot)](https://spring.io/projects/spring-boot)
[![Java](https://img.shields.io/badge/Java-17%2B-orange.svg?logo=openjdk)](https://www.oracle.com/java/)
[![Next.js](https://img.shields.io/badge/Next.js-15.0-black.svg?logo=next.js)](https://nextjs.org/)
[![React](https://img.shields.io/badge/React-19.0-blue.svg?logo=react)](https://react.dev/)
[![TypeScript](https://img.shields.io/badge/TypeScript-5.x-blue.svg?logo=typescript)](https://www.typescriptlang.org/)
[![MongoDB](https://img.shields.io/badge/MongoDB-Atlas%20%2F%20Local-green.svg?logo=mongodb)](https://www.mongodb.com/)
[![Tailwind CSS](https://img.shields.io/badge/Tailwind%20CSS-3.4-38B2AC.svg?logo=tailwind-css)](https://tailwindcss.com/)
[![License](https://img.shields.io/badge/License-MIT-yellow.svg)](LICENSE)

---

## 📌 Overview

**MakeMyTour** is a production-grade, full-stack travel booking application inspired by **MakeMyTrip**. Built with a decoupled microservice-ready client-server architecture, it pairs a resilient **Java 17 & Spring Boot 3.4.1** backend with a modern, high-performance **Next.js 15 & React 19** frontend.

The platform provides an end-to-end travel experience:
- **Flight & Hotel Search & Discovery** with dynamic pricing, real-time inventory checks, and rich media.
- **Seamless Booking Flow** with instant seat and room allocation.
- **Self-Service Cancellation & Automated Refund Engine** featuring strict 24-hour policies, atomic inventory restoration, and an interactive refund tracker.
- **Verified Review & Rating System** with verified stay checks, photo uploads (with magic byte validation), helpful upvoting, report moderation, and admin replies.
- **Comprehensive Admin Back-Office** for inventory creation/management, customer management, refund authorization, and review moderation.
- **Enterprise Security** with BCrypt password hashing, HttpOnly session cookies, CSRF protection, and server-side principal verification.

---

## 🏗️ System Architecture

```
                                  ┌─────────────────────────────────────────┐
                                  │       Client Browser / Web App          │
                                  │   Next.js 15 + React 19 + TypeScript    │
                                  │        Tailwind CSS + Redux             │
                                  └────────────────────┬────────────────────┘
                                                       │
                                   HTTP / REST (Axios withCredentials: true)
                                   Headers: Cookie (MK_SESSION), X-CSRF-TOKEN
                                                       │
                                                       ▼
                                  ┌─────────────────────────────────────────┐
                                  │     Spring Boot 3.4.1 REST API          │
                                  │               Port: 8080                │
                                  ├─────────────────────────────────────────┤
                                  │ 🛡️ Security Layer:                      │
                                  │    - Strict CORS Policy                 │
                                  │    - CsrfInterceptor (Token Check)      │
                                  │    - AuthSessionService (Session Cookie)│
                                  ├─────────────────────────────────────────┤
                                  │ 📦 Controllers & Services:              │
                                  │    - UserController & Auth              │
                                  │    - BookingController & BookingService │
                                  │    - RefundCalculationService           │
                                  │    - ReviewController & ReviewService   │
                                  │    - AdminController & Moderation       │
                                  │    - FileStorageService (Uploads)       │
                                  └───────────────┬─────────────────────────┘
                                                  │
                                       Spring Data MongoDB
                                                  │
                                                  ▼
                                  ┌─────────────────────────────────────────┐
                                  │       MongoDB Database (Port 27017)     │
                                  │          Local or MongoDB Atlas         │
                                  │  Collections: users, flight, hotels,    │
                                  │               reviews, review_reports,  │
                                  │               review_votes, replies    │
                                  └─────────────────────────────────────────┘
```

---

## ✨ Key Features

### 1. 🛫 Flight & 🏨 Hotel Booking
- **Search & Filter:** Search by departure/arrival city, travel dates, passenger counts, and room requirements.
- **Dynamic Inventory Management:** Atomic seat decrement during booking and instant atomic restoration upon cancellation.
- **Rich Details:** Detailed property view, flight amenities, departure/arrival schedules, and photo galleries.

### 2. 💳 Cancellation & Automated Refund System
- **Real-Time Refund Calculation:** Preview exact refund amounts before cancellation based on policy duration windows.
- **24-Hour Policy Window:** Cancellations within 24 hours of booking yield a configurable 50% refund; past 24 hours route to administrative review.
- **Atomic Concurrency-Proof Inventory Restoration:** MongoDB `$inc` updates execute only once upon verified status transition (`elemMatch` guard).
- **Interactive Visual Refund Tracker:** Customers track refunds through `PENDING` ➔ `PROCESSED` ➔ `COMPLETED` stages with estimated resolution timelines.
- **Financial Precision:** All calculations leverage `BigDecimal` with 2 decimal places and `RoundingMode.HALF_UP`.

### 3. ⭐ Customer Reviews & Ratings
- **Verified Bookings Only:** Users can only post reviews for completed, confirmed bookings they personally made.
- **Photo Uploads:** Reviewers can attach images, secured with mime-type checking and file magic bytes validation (JPEG/PNG/WebP, max 5MB).
- **Helpful Voting:** Authenticated users can upvote helpful reviews with duplicate vote prevention.
- **Abuse Reporting & Moderation:** Community reporting mechanism feeds directly into an administrative review moderation queue.
- **Business Replies:** Admins can reply directly to reviews to engage with travelers.

### 4. 🔒 Enterprise Security & Session Management
- **HttpOnly Cookies:** Session tokens stored in secure `MK_SESSION` cookies to mitigate XSS risks.
- **CSRF Defense:** `CsrfInterceptor` validates custom `X-CSRF-TOKEN` headers on state-changing requests (`POST`, `PUT`, `DELETE`).
- **Cryptographic Password Hashing:** User passwords securely hashed using BCrypt.
- **Server-Side Verified Principals:** Identity derived strictly from authenticated session context; request parameters are never trusted for authorization.

### 5. 🛠️ Administrative Operations
- **Inventory Management:** Full CRUD over flight schedules, seat configurations, hotel listings, and room rates.
- **Customer Management:** View registered users, active reservations, and user history.
- **Refund Approvals:** Audit trail recording administrative user, timestamp, and transition state.
- **Review Moderation:** Approve, reject, or hide flagged reviews.

---

## 📂 Project Structure

```
.
├── make-my-trip-clone-springboot-main/         # Main Application Workspace
│   ├── makemytour/                             # Frontend Application (Next.js 15)
│   │   ├── public/                             # Static assets, SVG icons, logos
│   │   ├── src/
│   │   │   ├── api/index.js                    # Centralized Axios API client with CSRF & Cookie support
│   │   │   ├── components/                     # Reusable UI components
│   │   │   │   ├── CancellationDialog.tsx      # Modal for booking cancellation preview
│   │   │   │   ├── RefundTracker.tsx           # Visual timeline for refund progression
│   │   │   │   ├── Reviews/                    # Review cards, list, form dialog, report dialog
│   │   │   │   ├── Flights/                    # Flight list & search cards
│   │   │   │   ├── Hotel/                      # Hotel list & search cards
│   │   │   │   ├── Navbar.tsx & Fotter.tsx     # Navigation & footer layout
│   │   │   │   └── ui/                         # Radix UI / Tailwind primitives (buttons, dialogs, etc.)
│   │   │   ├── pages/
│   │   │   │   ├── index.tsx                   # Landing page with Flight/Hotel search tabs
│   │   │   │   ├── admin/index.tsx             # Admin dashboard (Flights, Hotels, Users, Refunds, Reviews)
│   │   │   │   ├── book-flight/[id]/index.tsx  # Flight booking checkout
│   │   │   │   ├── book-hotel/[id]/index.tsx   # Hotel booking checkout
│   │   │   │   └── profile/index.tsx           # User profile & My Bookings management
│   │   │   ├── store/                          # Redux Toolkit state slices
│   │   │   └── styles/                         # Tailwind & global CSS
│   │   ├── package.json                        # Frontend dependencies & scripts
│   │   ├── tsconfig.json                       # TypeScript configuration
│   │   └── next.config.ts                      # Next.js configuration
│   │
│   ├── src/                                    # Backend Application (Spring Boot 3.4.1)
│   │   ├── main/java/com/makemytrip/makemytrip/
│   │   │   ├── MakemytripApplication.java      # Spring Boot application entrypoint
│   │   │   ├── config/                         # Security, CORS & Interceptors
│   │   │   │   ├── SecurityConfig.java         # CORS configuration & PasswordEncoder bean
│   │   │   │   ├── CsrfInterceptor.java        # CSRF token validator
│   │   │   │   └── GlobalExceptionHandler.java # Uniform REST error handling
│   │   │   ├── controllers/                    # REST API Endpoints
│   │   │   │   ├── RootController.java         # Health check ("/")
│   │   │   │   ├── UserController.java         # Auth, profile, session & CSRF endpoints
│   │   │   │   ├── BookingController.java      # Flight/Hotel bookings, cancel preview & refunds
│   │   │   │   ├── ReviewController.java       # Review submission, voting, reporting
│   │   │   │   ├── AdminController.java        # Admin inventory & refund management
│   │   │   │   └── AdminReviewController.java  # Admin review moderation & reply actions
│   │   │   ├── models/                         # Domain Entities & DTOs
│   │   │   │   ├── Users.java                  # User profile & embedded Booking document
│   │   │   │   ├── Flight.java                 # Flight schedule entity
│   │   │   │   ├── Hotel.java                  # Hotel entity
│   │   │   │   ├── Review.java                 # Review entity
│   │   │   │   ├── CancellationRequest.java    # Cancellation DTO
│   │   │   │   └── RefundSummaryDTO.java       # Refund management DTO
│   │   │   ├── repositories/                   # Spring Data MongoDB Repositories
│   │   │   └── services/                       # Core Business Logic
│   │   │       ├── BookingService.java         # Booking lifecycle & atomic status transitions
│   │   │       ├── RefundCalculationService.java # BigDecimal refund mathematics
│   │   │       ├── ReviewService.java          # Review curation & moderation
│   │   │       ├── AuthSessionService.java     # Secure session validation
│   │   │       └── FileStorageService.java     # Secure multipart image storage
│   │   ├── main/resources/
│   │   │   └── application.properties          # Server port, MongoDB URI & policy settings
│   │   └── test/java/                          # Comprehensive Unit & Integration Tests
│   │
│   ├── pom.xml                                 # Maven configuration & dependencies
│   ├── mvnw & mvnw.cmd                         # Maven wrapper binaries
│   ├── Dockerfile                              # Containerization recipe
│   └── .env.example                            # Sample environment variables template
│
├── ATLAS_CONNECTION_AND_RUNTIME_REPORT.md      # MongoDB Atlas runtime verification report
├── BOOKING_CANCELLATION_REFUND.md              # Cancellation & refund system documentation
├── REVIEW_RATING_SECURITY_DOCUMENTATION.md     # Review system & security architecture guide
├── PROJECT_INTEGRITY_REPORT.md                 # Baseline integrity & audit report
└── README.md                                   # Root project documentation (this file)
```

---

## 🚀 Getting Started

### Prerequisites

| Tool | Required Version | Verification Command |
|---|---|---|
| **Java (JDK)** | 17 or higher | `java -version` |
| **Node.js** | 18.x or higher | `node -v` |
| **npm** | 9.x or higher | `npm -v` |
| **MongoDB** | 6.x / 7.x or MongoDB Atlas | `mongod --version` |

---

### Step 1: Clone the Repository

```bash
git clone https://github.com/Pavankm70/Main-my-trip.git
cd Main-my-trip
```

---

### Step 2: Configure Environment Variables

The backend supports both local MongoDB and MongoDB Atlas cloud connections.

Copy the example environment file:
```bash
cp make-my-trip-clone-springboot-main/.env.example make-my-trip-clone-springboot-main/.env
```

Edit `make-my-trip-clone-springboot-main/.env` (or configure system environment variables):
```properties
# MongoDB Connection (Local or Atlas)
MONGODB_URI=mongodb://localhost:27017/makemytrip_dev
MONGODB_DATABASE=makemytrip_dev

# Optional: MongoDB Atlas Cluster Example
# MONGODB_URI=mongodb+srv://<user>:<password>@cluster0.mongodb.net/makemytrip_dev?retryWrites=true&w=majority

# Backend Server Port
SERVER_PORT=8080

# Refund Policy Configurations
REFUND_WINDOW_HOURS=24
REFUND_PERCENTAGE=50.0
```

---

### Step 3: Start the Backend (Spring Boot)

1. Navigate to the backend directory:
   ```bash
   cd make-my-trip-clone-springboot-main
   ```

2. Build and verify dependencies using the Maven wrapper:
   - **Windows:**
     ```powershell
     .\mvnw.cmd clean compile
     ```
   - **Linux / macOS:**
     ```bash
     ./mvnw clean compile
     ```

3. Run the Spring Boot server:
   - **Windows:**
     ```powershell
     .\mvnw.cmd spring-boot:run
     ```
   - **Linux / macOS:**
     ```bash
     ./mvnw spring-boot:run
     ```

4. Verify health check:
   - Open your browser or run: `curl http://localhost:8080/`
   - Expected response: `✅ It's running on port 8080!`

---

### Step 4: Start the Frontend (Next.js)

1. Open a new terminal and navigate to the frontend directory:
   ```bash
   cd make-my-trip-clone-springboot-main/makemytour
   ```

2. Install dependencies:
   ```bash
   npm ci
   ```

3. Launch the development server:
   ```bash
   npm run dev
   ```

4. Access the application in your browser:
   - **Web Application:** `http://localhost:3000`
   - **Admin Dashboard:** `http://localhost:3000/admin`
   - **User Profile & Bookings:** `http://localhost:3000/profile`

---

## 📡 REST API Reference

### Health & Public APIs
| Method | Endpoint | Access | Description |
|---|---|---|---|
| `GET` | `/` | Public | Basic root status message |
| `GET` | `/health` | Public | Structured JSON health check (`status`, `service`, `timestamp`) |
| `GET` | `/flight` | Public | List all available flights |
| `GET` | `/hotel` | Public | List all available hotels |

### Authentication & Users
| Method | Endpoint | Access | Description |
|---|---|---|---|
| `POST` | `/user/signup` | Public | Register new user account |
| `POST` | `/user/login` | Public | Authenticate user, issues `MK_SESSION` cookie |
| `GET` | `/user/me` | Authenticated | Retrieve current user profile & CSRF token |
| `POST` | `/user/logout` | Authenticated | Invalidate session & clear session cookies |
| `GET` | `/user/email?email=...` | Authenticated | Lookup user by email address |
| `POST` | `/user/edit?id=...` | Authenticated | Update user profile details |

### Bookings, Cancellations & Refunds
| Method | Endpoint | Access | Description |
|---|---|---|---|
| `POST` | `/booking/flight` | Authenticated | Book flight tickets and assign seats |
| `POST` | `/booking/hotel` | Authenticated | Book hotel rooms |
| `GET` | `/booking/cancel/preview` | Authenticated | Preview refund breakdown before confirming cancellation |
| `POST` | `/booking/cancel` | Authenticated | Cancel booking with atomic seat/room restoration |
| `GET` | `/booking/refunds` | Authenticated | List all refunds for the authenticated user |
| `GET` | `/booking/refunds/{refundId}` | Authenticated | Retrieve specific refund details & tracking timeline |

### Reviews & Ratings
| Method | Endpoint | Access | Description |
|---|---|---|---|
| `GET` | `/reviews?targetType={type}&targetId={id}` | Public | Get approved reviews for a flight or hotel |
| `GET` | `/reviews/stats?targetType={type}&targetId={id}` | Public | Get review summary statistics (average, count) |
| `POST` | `/reviews` | Authenticated | Submit verified review with rating & optional photos |
| `PUT` | `/reviews/{reviewId}` | Authenticated | Edit previously submitted review |
| `POST` | `/reviews/{reviewId}/vote` | Authenticated | Upvote helpful review |
| `POST` | `/reviews/{reviewId}/report` | Authenticated | Report review for abuse or violations |

### Admin Operations
| Method | Endpoint | Access | Description |
|---|---|---|---|
| `GET` | `/admin/users` | Admin | Retrieve all registered users and booking stats |
| `POST` | `/admin/flight` | Admin | Add a new flight schedule |
| `PUT` | `/admin/flight/{id}` | Admin | Update existing flight details |
| `POST` | `/admin/hotel` | Admin | Add a new hotel property |
| `PUT` | `/admin/hotel/{id}` | Admin | Update existing hotel details |
| `GET` | `/admin/refunds` | Admin | View all system refunds with filtering & audit info |
| `PUT` | `/admin/refunds/{refundId}/status` | Admin | Update refund status (`PROCESSED`, `COMPLETED`, etc.) |
| `GET` | `/admin/reviews` | Admin | List reviews for moderation queue |
| `POST` | `/admin/reviews/{id}/action` | Admin | Approve, reject, or hide flagged review |
| `POST` | `/admin/reviews/{id}/reply` | Admin | Post administrative vendor reply |

---

## 🧪 Testing & Quality Assurance

The codebase includes comprehensive unit and integration test suites covering critical financial math, security policies, and concurrency control.

### Run Backend Tests
```bash
cd make-my-trip-clone-springboot-main
.\mvnw.cmd test
```

### Test Coverage Highlights
- **`RefundCalculationServiceTest`**: Validates `BigDecimal` precision, half-up rounding, 24-hour policy cutoffs, and administrative review triggers.
- **`BookingCancellationIntegrationTest`**: End-to-end cancellation flow, cross-user authorization enforcement, and atomic MongoDB inventory rollback.
- **`ReviewServiceTest` & `ReviewIntegrationTest`**: Verified booking validation, rating aggregation, helpful vote deduplication, and photo upload integrity.

---

## 🛡️ Security Features

1. **HttpOnly Cookie Authentication:** Session identifiers are protected from client-side script inspection.
2. **CSRF Interceptor:** Requires `X-CSRF-TOKEN` matching for all mutating state operations (`POST`, `PUT`, `DELETE`).
3. **MIME & Magic Bytes Validation:** File uploads inspect binary header signatures to prevent malicious payload uploads.
4. **Principal Ownership Enforcement:** Cross-user data mutation is forbidden at the service layer, preventing IDOR vulnerabilities.
5. **BCrypt Password Encryption:** High-work-factor cryptographic hashing for stored user credentials.

---

## 🤝 Contributing

1. Fork the repository
2. Create your feature branch (`git checkout -b feature/AmazingFeature`)
3. Commit your changes (`git commit -m 'feat: Add some AmazingFeature'`)
4. Push to the branch (`git push origin feature/AmazingFeature`)
5. Open a Pull Request

---

## 📄 License

This project is licensed under the MIT License — see the [LICENSE](LICENSE) file for details.
