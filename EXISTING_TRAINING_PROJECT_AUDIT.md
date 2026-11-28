# EXISTING TRAINING PROJECT AUDIT REPORT
**Project Name:** MakeMyTour (MakeMyTrip Full-Stack Clone)  
**Auditor Role:** Senior Java Spring Boot Developer, Full-Stack Architect & Software Code Auditor  
**Audit Date:** November 14, 2026  
**Project Baseline:** ElevanceSkills Java Spring Boot Training Project  
**Status:** Audit Completed — Source Code Preserved Intact (Baseline Locked)

---

## EXECUTIVE SUMMARY

This comprehensive audit document establishes the verified baseline of the **MakeMyTour** training project before beginning implementation of the six 60-day internship assignments.

The audit was conducted strictly against the actual files in the workspace:
- **Backend:** `make-my-trip-clone-springboot-main/src/` (Java 17, Spring Boot 3.4.1, Spring Data MongoDB)
- **Frontend:** `make-my-trip-clone-springboot-main/makemytour/` (Next.js 15.1.4, React 19, TypeScript, Redux Toolkit, Tailwind CSS)



### Audit Highlights & Critical Baseline Findings:
1. **Compilation Status:**
   - Backend source code (`14 Java source files + 1 test class`) compiles cleanly (`BUILD SUCCESS` with Maven 3.9.9 / OpenJDK 21 targeting Java 17).
   - Automated tests (`MakemytripApplicationTests.contextLoads`) fail immediately because `application.properties` specifies placeholder MongoDB credentials (`spring.data.mongodb.uri=your mongodb url`).
   - Frontend dependencies (`node_modules`) have **not yet been installed** in the repository (`npm install` required).
2. **Security & Authentication Posture:**
   - Passwords are encrypted using BCrypt (`BCryptPasswordEncoder`).
   - However, `SecurityAutoConfiguration` is explicitly excluded in `application.properties`. There is **no session management, no JWT verification, and no endpoint authentication**. Any client can access administrative routes (`/admin/**`) and retrieve all users.
   - The login endpoint transmits raw user credentials via **URL Query Parameters** (`/user/login?email=...&password=...`) instead of an encrypted JSON request body.
3. **Database Architecture:**
   - MongoDB database contains three collections: `users`, `flight`, `hotels`.
   - **No independent `bookings` collection exists.** Bookings are stored as an embedded array within each user document.
   - No transactional boundary (`@Transactional`) exists across inventory decrements and booking creation. Concurrency controls (optimistic locking) are absent.
4. **Critical Functional Bugs:**
   - **Frontend Hotel Booking Failure:** In `makemytour/src/api/index.js` (line 199), `handlehotelbooking` incorrectly makes a POST request to `/booking/flight` instead of `/booking/hotel`.
   - **Configuration Placeholders:** Both `application.properties` (`your mongodb url`) and `src/api/index.js` (`const BACKEND_URL = "your backend url"`) contain unconfigured strings preventing out-of-the-box execution.
5. **Internship Gap Analysis:**
   - None of the six internship feature assignments (Cancellation/Refunds, Reviews & Ratings, Live Flight Status, Interactive Seat/Room Picker, Dynamic Pricing, Recommendations) exist in the current backend.
   - Significant refactoring of database schemas, services, and API controllers will be required once baseline approval is granted.

---

## TABLE OF CONTENTS

1. [Project Overview](#1-project-overview)
2. [Technology Stack](#2-technology-stack)
3. [Backend Analysis](#3-backend-analysis)
4. [Frontend Analysis](#4-frontend-analysis)
5. [Database Analysis](#5-database-analysis)
6. [API Documentation](#6-api-documentation)
7. [Existing Feature Analysis](#7-existing-feature-analysis)
8. [End-to-End Workflows](#8-end-to-end-workflows)
9. [Bugs and Technical Limitations](#9-bugs-and-technical-limitations)
10. [Six-Feature Internship Gap Analysis](#10-six-feature-internship-gap-analysis)
11. [Recommended Integration Architecture](#11-recommended-integration-architecture)
12. [Execution and Testing Instructions](#12-execution-and-testing-instructions)
13. [Final Training Project Baseline](#13-final-training-project-baseline)

---

## 1. PROJECT OVERVIEW

### 1.1 Purpose and Domain
**MakeMyTour** is a full-stack online travel booking application (OTA clone of MakeMyTrip) created as a capstone project during the ElevanceSkills Java Spring Boot Training Program. The application models core travel agency services:
- **Flight Search and Seat Reservation**
- **Hotel Search and Room Reservation**
- **User Authentication and Profile Management**
- **Admin Inventory and Catalog Management**

### 1.2 System Architecture Overview

```mermaid
flowchart TD
    subgraph Client ["Client Tier (Next.js 15 / React 19)"]
        UI["Tailwind CSS + Radix UI Views"]
        Store["Redux Toolkit (User Auth State + LocalStorage)"]
        AxiosClient["Axios API Client (src/api/index.js)"]
        UI --> Store
        UI --> AxiosClient
    end

    subgraph Gateway ["Network & Security Layer"]
        CORS["WebMvcConfigurer (CORS: * Allowed)"]
        SecurityEx["SecurityAutoConfiguration (EXCLUDED)"]
    end

    subgraph Server ["Application Tier (Spring Boot 3.4.1)"]
        RootCtrl["RootController (/flight, /hotel)"]
        UserCtrl["UserController (/user/*)"]
        BookCtrl["BookingController (/booking/*)"]
        AdminCtrl["AdminController (/admin/*)"]
        
        UserService["UserServices (BCrypt + Auth)"]
        BookService["BookingService (Inventory & Bookings)"]
        
        UserCtrl --> UserService
        BookCtrl --> BookService
    end

    subgraph DataTier ["Persistence Tier (MongoDB)"]
        UserRepo["UserRepository"]
        FlightRepo["FlightRepository"]
        HotelRepo["HotelRepository"]
        
        MongoUsers[("Collection: users")]
        MongoFlight[("Collection: flight")]
        MongoHotels[("Collection: hotels")]
        
        UserService --> UserRepo
        BookService --> UserRepo
        BookService --> FlightRepo
        BookService --> HotelRepo
        AdminCtrl --> UserRepo
        AdminCtrl --> FlightRepo
        AdminCtrl --> HotelRepo
        RootCtrl --> FlightRepo
        RootCtrl --> HotelRepo
        
        UserRepo --> MongoUsers
        FlightRepo --> MongoFlight
        HotelRepo --> MongoHotels
    end

    AxiosClient -->|HTTP REST| CORS
    CORS --> Server
```

---

## 2. TECHNOLOGY STACK

### 2.1 Backend Stack (Verified from `pom.xml` and Java source)

| Component | Technology | Version | Purpose in Project |
|---|---|---|---|
| Language | Java (JDK) | 17 | Core programming language |
| Framework | Spring Boot | 3.4.1 | Application framework |
| Web Layer | `spring-boot-starter-web` | 3.4.1 | Spring MVC REST controllers & embedded Tomcat |
| Data Layer | `spring-boot-starter-data-mongodb` | 3.4.1 | Spring Data MongoDB repositories & document mapping |
| Security | `spring-boot-starter-security` | 3.4.1 | BCrypt hashing (`BCryptPasswordEncoder`) |
| Validation | `spring-boot-starter-validation` | 3.4.1 | Present in `pom.xml`, but not utilized in code |
| Developer Tools | `spring-boot-devtools` | 3.4.1 | Live reload during local development |
| Boilerplate | `org.projectlombok:lombok` | Latest | Present in `pom.xml` (getters/setters still written manually) |
| Testing | `spring-boot-starter-test` | 3.4.1 | JUnit 5 and Spring Boot Test framework |
| Build Tool | Apache Maven | 3.9.9 (Wrapper) | Project dependency management and lifecycle build |

### 2.2 Frontend Stack (Verified from `makemytour/package.json`)

| Component | Technology | Version | Purpose in Project |
|---|---|---|---|
| Framework | Next.js | 15.1.4 | React SSR & Page Routing (`src/pages`) |
| UI Library | React & React-DOM | 19.0.0 | Component rendering engine |
| Language | TypeScript | 5.x | Static typing across components and pages |
| State Management | Redux Toolkit & React-Redux | 2.5.0 / 9.2.0 | Global client authentication state |
| Styling | Tailwind CSS | 3.4.1 | Utility-first responsive styling |
| UI Primitives | Radix UI (`@radix-ui/*`) | Multiple | Accessible modals, dialogs, dropdowns, tabs |
| Icons | Lucide React | 0.471.1 | Vector icons for airline, hotel, and navigation UI |
| HTTP Client | Axios | 1.7.9 | Asynchronous HTTP requests to backend |

---

## 3. BACKEND ANALYSIS

### 3.1 Main Spring Boot Application
- **File:** `make-my-trip-clone-springboot-main/src/main/java/com/makemytrip/makemytrip/MakemytripApplication.java`
- **Class:** `MakemytripApplication`
- **Annotations:** `@SpringBootApplication`
- **Implementation:** Standard Spring Boot bootstrap with `SpringApplication.run(MakemytripApplication.class, args)`.

### 3.2 Configuration & Security Architecture
- **File:** `make-my-trip-clone-springboot-main/src/main/java/com/makemytrip/makemytrip/config/SecurityConfig.java`
- **Beans Configured:**
  1. `passwordEncoder()`: Returns `new BCryptPasswordEncoder()`. Used by `UserServices` to hash raw passwords upon registration and match passwords upon login.
  2. `corsConfigurer()`: Returns a `WebMvcConfigurer` bean overriding `addCorsMappings`:
     ```java
     registry.addMapping("/**")
             .allowedOrigins("*")
             .allowedMethods("GET", "POST", "PUT", "DELETE", "OPTIONS")
             .allowedHeaders("*")
             .allowCredentials(false);
     ```
- **Security Assessment:**
  - `application.properties` explicitly configures:
    ```properties
    spring.autoconfigure.exclude=org.springframework.boot.autoconfigure.security.servlet.SecurityAutoConfiguration
    ```
  - **Critical Finding:** Default Spring Security filter chain is **completely disabled**. There is **no authentication filter**, no JWT token validation, no session cookie verification, and no role-based route guard (`@PreAuthorize` / `hasRole('ADMIN')`).
  - Anyone on the network can invoke `/admin/users`, `/admin/flight`, or `/admin/hotel` without credentials.

### 3.3 Controllers Analysis

#### 1. `RootController`
- **File:** `src/main/java/com/makemytrip/makemytrip/controllers/RootController.java`
- **Base Route:** `/` (Class-level `@CrossOrigin(origins = "*")`)
- **Dependencies:** `HotelRepository`, `FlightRepository`
- **Endpoints:**
  - `GET /`: Health check endpoint. Returns plain string `"✅ It's running on port 8080!"`.
  - `GET /hotel`: Fetches all hotels from database (`hotelRepository.findAll()`). Returns `ResponseEntity<List<Hotel>>`.
  - `GET /flight`: Fetches all flights from database (`flightRepository.findAll()`). Returns `ResponseEntity<List<Flight>>`.
- **Limitations:** No pagination, sorting, or server-side filtering. Returns the entire database table in a single payload.

#### 2. `UserController`
- **File:** `src/main/java/com/makemytrip/makemytrip/controllers/UserController.java`
- **Base Route:** `/user` (Class-level `@CrossOrigin(origins = "*")`)
- **Dependencies:** `UserServices`
- **Endpoints:**
  - `POST /user/login`:
    - Parameters: `@RequestParam String email, @RequestParam String password`
    - Logic: Calls `userServices.login(email, password)`.
    - Returns: `Users` object on success, or `null` (HTTP 200 with empty body) on failure.
    - **Vulnerability:** Sensitive credentials passed as query string parameters. Response returns the user document containing the BCrypt password hash.
  - `POST /user/signup`:
    - Body: `@RequestBody Users user`
    - Logic: Calls `userServices.signup(user)`.
    - Returns: `ResponseEntity.ok(user)`.
  - `GET /user/email`:
    - Parameters: `@RequestParam String email`
    - Logic: Calls `userServices.getUserByEmail(email)`.
    - Returns: `ResponseEntity.ok(user)` if found, else `404 Not Found`.
  - `POST /user/edit`:
    - Parameters: `@RequestParam String id`
    - Body: `@RequestBody Users updatedUser`
    - Logic: Calls `userServices.editprofile(id, updatedUser)`.
    - Returns: Updated `Users` object or `null`.

#### 3. `BookingController`
- **File:** `src/main/java/com/makemytrip/makemytrip/controllers/BookingController.java`
- **Base Route:** `/booking`
- **Dependencies:** `BookingService`
- **Endpoints:**
  - `POST /booking/flight`:
    - Parameters: `@RequestParam String userId, @RequestParam String flightId, @RequestParam int seats, @RequestParam double price`
    - Logic: Delegates to `bookingService.bookFlight(userId, flightId, seats, price)`.
    - Returns: `Users.Booking` embedded object.
  - `POST /booking/hotel`:
    - Parameters: `@RequestParam String userId, @RequestParam String hotelId, @RequestParam int rooms, @RequestParam double price`
    - Logic: Delegates to `bookingService.bookhotel(userId, hotelId, rooms, price)`.
    - Returns: `Users.Booking` embedded object.

#### 4. `AdminController`
- **File:** `src/main/java/com/makemytrip/makemytrip/controllers/AdminController.java`
- **Base Route:** `/admin` (Class-level `@CrossOrigin(origins = "*")`)
- **Dependencies:** `UserRepository`, `HotelRepository`, `FlightRepository`
- **Endpoints:**
  - `GET /admin/users`: Returns all users in MongoDB (`userRepository.findAll()`). **Exposes hashed passwords of all users.**
  - `POST /admin/flight`: Body `@RequestBody Flight flight`. Saves and returns `Flight`.
  - `POST /admin/hotel`: Body `@RequestBody Hotel hotel`. Saves and returns `Hotel`.
  - `PUT /admin/flight/{id}`: Path variable `id`, Body `@RequestBody Flight updatedFlight`. Replaces flight details and saves. Returns `200 OK` or `404 Not Found`.
  - `PUT /admin/hotel/{id}`: Path variable `id`, Body `@RequestBody Hotel updatedHotel`. Replaces hotel details and saves. Returns `200 OK` or `404 Not Found`.

### 3.4 Services Analysis

#### 1. `UserServices` (`src/.../services/UserServices.java`)
- **Business Logic:**
  - `login(String email, String password)`: Queries `userRepository.findByEmail(email)`. Uses `passwordEncoder.matches(password, user.getPassword())`. Returns user or `null`.
  - `signup(Users user)`: Checks if email already exists via `userRepository.findByEmail`. Throws `RuntimeException("Email is already registered")` on duplicate. Hashes password with `passwordEncoder.encode`. Defaults role to `"USER"` if empty. Saves user document.
  - `getUserByEmail(String email)`: Direct passthrough to `userRepository.findByEmail`.
  - `editprofile(String id, Users updatedUser)`: Retrieves user by `id`. Updates `firstName`, `lastName`, and `phoneNumber`. Saves to repository.

#### 2. `BookingService` (`src/.../services/BookingService.java`)
- **Business Logic:**
  - `bookFlight(String userId, String flightId, int seats, double price)`:
    1. Validates presence of `Users` and `Flight` via `findById`. Throws `RuntimeException("User or flight not found")` if missing.
    2. Validates `flight.getAvailableSeats() >= seats`. Throws `RuntimeException("Not enough seats available")` if insufficient.
    3. Decrements inventory: `flight.setAvailableSeats(flight.getAvailableSeats() - seats)` and saves flight.
    4. Constructs embedded `Users.Booking`:
       - `type = "Flight"`
       - `bookingId = flightId`
       - `date = LocalDate.now().toString()`
       - `quantity = seats`
       - `totalPrice = price`
    5. Appends booking to `user.getBookings().add(booking)` and saves user.
  - `bookhotel(String userId, String hotelId, int rooms, double price)`:
    1. Validates presence of `Users` and `Hotel`. Throws `RuntimeException("User or flight not found")` (copy-paste typo in error message).
    2. Validates `hotel.getAvailableRooms() >= rooms`. Throws `RuntimeException("Not enough rooms available")` if insufficient.
    3. Decrements inventory: `hotel.setAvailableRooms(hotel.getAvailableRooms() - rooms)` and saves hotel.
    4. Constructs embedded `Users.Booking`:
       - `type = "Hotel"`
       - `bookingId = hotelId`
       - `date = LocalDate.now().toString()`
       - `quantity = rooms`
       - `totalPrice = price`
    5. Appends booking to `user.getBookings().add(booking)` and saves user.

### 3.5 Repositories Analysis
- `UserRepository`: Extends `MongoRepository<Users, String>`. Custom query: `findByEmail(String email)`.
- `FlightRepository`: Extends `MongoRepository<Flight, String>`. No custom queries.
- `HotelRepository`: Extends `MongoRepository<Hotel, String>`. No custom queries.

### 3.6 Exception Handling & Validation
- **Exception Handling:** **Completely absent.** There is no `@ControllerAdvice` or `@ExceptionHandler`. Thrown runtime exceptions bubble up into default Spring Boot 500 error responses with raw stack traces.
- **Validation:** **Completely absent.** Although `spring-boot-starter-validation` is in `pom.xml`, no `@Valid`, `@NotNull`, `@NotBlank`, `@Size`, or `@Email` annotations are placed on any model or request parameter.

---

## 4. FRONTEND ANALYSIS

### 4.1 Application Structure & Routing (`makemytour/src/pages`)

```text
makemytour/src/pages/
├── _app.tsx                     # Global App: Redux Provider, user session hydration, Navbar & Footer
├── _document.tsx                 # HTML Document structure with fonts
├── index.tsx                     # Landing page: Search bar, Flight/Hotel toggle, promotional showcases
├── admin/
│   └── index.tsx                # Admin Dashboard: Flights tab, Hotels tab, User lookup tab
├── book-flight/
│   └── [id]/index.tsx           # Flight reservation & checkout page
├── book-hotel/
│   └── [id]/index.tsx           # Hotel reservation & checkout page
├── profile/
│   └── index.tsx                # User Profile & Booking History page
└── api/
    └── hello.ts                 # Default Next.js sample API route
```

### 4.2 State Management: Redux Toolkit (`makemytour/src/store/index.js`)
- Store holds a single slice: `user`.
- Initial State: `{ user: null }`.
- Reducers:
  - `setUser(state, action)`: Sets `state.user = action.payload` and writes user JSON to `localStorage.setItem("user", ...)`.
  - `clearUser(state)`: Sets `state.user = null` and calls `localStorage.removeItem("user")`.
- Hydration: In `_app.tsx`, a `useEffect` runs once on client mount, reading `localStorage.getItem("user")` and dispatching `setUser` to maintain persistent login across page refreshes.

### 4.3 API Client Integration (`makemytour/src/api/index.js`)
All HTTP requests are declared using Axios:
- `login(email, password)`: `POST ${BACKEND_URL}/user/login?email=...&password=...`
- `signup(firstName, lastName, email, phoneNumber, password)`: `POST ${BACKEND_URL}/user/signup`
- `getuserbyemail(email)`: `GET ${BACKEND_URL}/user/email?email=...`
- `editprofile(id, firstName, ...)`: `POST ${BACKEND_URL}/user/edit?id=...`
- `getflight()`: `GET ${BACKEND_URL}/flight`
- `addflight(...)`: `POST ${BACKEND_URL}/admin/flight`
- `editflight(id, ...)`: `PUT ${BACKEND_URL}/admin/flight/${id}`
- `gethotel()`: `GET ${BACKEND_URL}/hotel`
- `addhotel(...)`: `POST ${BACKEND_URL}/admin/hotel`
- `edithotel(id, ...)`: `PUT ${BACKEND_URL}/admin/hotel/${id}`
- `handleflightbooking(userId, flightId, seats, price)`: `POST ${BACKEND_URL}/booking/flight?...`
- `handlehotelbooking(userId, hotelId, rooms, price)`: `POST ${BACKEND_URL}/booking/flight?...` (**BUG: Wrong path**)

### 4.4 Page & Component Implementation Status

| Page / Component | Verified Implementation Status | Functional Audit Details |
|---|---|---|
| `Navbar.tsx` | **Fully Implemented** | Displays logo, Sign Up button (unauthenticated), or Avatar dropdown (authenticated) with links to Profile, Admin (if role === 'ADMIN'), and Logout. |
| `Fotter.tsx` | **UI Only (Static)** | Static marketing text and social links. Note: Filename has a typo (`Fotter.tsx`). |
| `SignupDialog.tsx` | **Fully Implemented** | Modal toggles between Registration and Login. Dispatches `setUser` to Redux store upon successful response. |
| `index.tsx` (Homepage) | **Partially Implemented** | Fetches live flights and hotels from backend. Search filters by city client-side. Navigation tabs for Homestays, Trains, Buses, Cabs, Forex, Insurance are **mock icons only**. Offers and wonder destinations are hardcoded mock arrays. |
| `book-flight/[id]` | **Partially Implemented** | Fetches flight by ID from backend. Calculates base price, dynamic seat quantity selector. Baggage rules, terminals, promo coupons, and airline names are hardcoded mock values. |
| `book-hotel/[id]` | **Partially Implemented (Broken Booking)** | Displays hotel name, location, and price from API. Amenities icons, reviews, rating, and description are hardcoded mock data. **Booking call fails due to incorrect API endpoint (`/booking/flight`).** |
| `profile/index.tsx` | **Partially Implemented** | Displays user details with an inline edit form connecting to `/user/edit`. Displays booking history list; however, component initializes with hardcoded mock bookings that display if the backend bookings array is empty. |
| `admin/index.tsx` | **Partially Implemented** | Allows adding/editing flights and hotels, and searching users by email. Mock fallback data is hardcoded if backend arrays fail to load. |

---

## 5. DATABASE ANALYSIS

### 5.1 MongoDB Collections & Schemas

```mermaid
erDiagram
    users {
        string _id PK
        string firstName
        string lastName
        string email UK
        string password
        string role
        string phoneNumber
        Booking[] bookings "Embedded Document Array"
    }

    Booking {
        string type "Flight | Hotel"
        string bookingId "FK to flight._id or hotels._id"
        string date "ISO String YYYY-MM-DD"
        int quantity
        double totalPrice
    }

    flight {
        string _id PK
        string flightName
        string from
        string to
        string departureTime
        string arrivalTime
        double price
        int availableSeats
    }

    hotels {
        string _id PK
        string hotelName
        string location
        double pricePerNight
        int availableRooms
        string amenities
    }

    users ||--o{ Booking : "embeds"
    Booking }o..|| flight : "references logically"
    Booking }o..|| hotels : "references logically"
```

### 5.2 Field-by-Field Schema Definition

#### Collection 1: `users`
- `_id`: String (MongoDB ID)
- `firstName`: String
- `lastName`: String
- `email`: String (Used as username for authentication)
- `password`: String (BCrypt hash)
- `role`: String (`USER` or `ADMIN`)
- `phoneNumber`: String
- `bookings`: Embedded List of `Booking`:
  - `type`: String (`Flight` or `Hotel`)
  - `bookingId`: String (references `flight._id` or `hotels._id`)
  - `date`: String (Booking creation date `LocalDate.now().toString()`)
  - `quantity`: int (Number of seats or rooms)
  - `totalPrice`: double (Total monetary amount paid)

#### Collection 2: `flight`
- `_id`: String (MongoDB ID)
- `flightName`: String (e.g., "Air India Express")
- `from`: String (Departure city/airport)
- `to`: String (Arrival city/airport)
- `departureTime`: String (e.g., "2025-01-16T17:55:00")
- `arrivalTime`: String (e.g., "2025-01-16T20:55:00")
- `price`: double (Base seat ticket price)
- `availableSeats`: int (Current available seat inventory)

#### Collection 3: `hotels`
- `_id`: String (MongoDB ID)
- `hotelName`: String (e.g., "Luxury Palace")
- `location`: String (e.g., "Mumbai")
- `pricePerNight`: double (Room rate per night)
- `availableRooms`: int (Current available room inventory)
- `amenities`: String (Comma-delimited string, e.g., "Wi-Fi, Pool, Spa")

### 5.3 Database Architecture Limitations
1. **Embedded Bookings Anti-Pattern:**
   - Storing bookings inside `users` prevents independent querying. It is impossible to query "all bookings for Flight X" or "all hotel bookings in date range Y" without full-collection scanning of the entire `users` collection.
   - Document size risk: Under high booking activity, user documents will continuously grow.
2. **Missing Relational Integrity:**
   - `bookingId` is a loose string reference without foreign key constraints. If an admin deletes a flight or hotel, existing booking history points to non-existent entities.
3. **Missing Critical Domain Attributes:**
   - No `status` field (e.g., `CONFIRMED`, `CANCELLED`, `PENDING`).
   - No passenger/guest details (names, passport/ID, gender, age).
   - No payment transaction metadata (gateway reference, transaction ID, payment method, payment status).
4. **Concurrency & Race Conditions:**
   - Inventory decrements (`availableSeats - seats`) are calculated in application memory and written back. Without atomic MongoDB operators (`$inc: { availableSeats: -seats }`) or optimistic locking (`@Version`), concurrent users booking the last seat will cause negative inventory (overbooking).

---

## 6. API DOCUMENTATION

### Summary of Existing Backend REST Endpoints

| Method | Endpoint | Access Level | Query / Path Params | Request Body | Response Type | Status Code |
|---|---|---|---|---|---|---|
| `GET` | `/` | Public | None | None | `String` | `200 OK` |
| `GET` | `/flight` | Public | None | None | `List<Flight>` | `200 OK` |
| `GET` | `/hotel` | Public | None | None | `List<Hotel>` | `200 OK` |
| `POST` | `/user/signup` | Public | None | `Users` (JSON) | `Users` (JSON) | `200 OK` |
| `POST` | `/user/login` | Public | `email`, `password` | None | `Users` (JSON) / `null` | `200 OK` |
| `GET` | `/user/email` | Public | `email` | None | `Users` (JSON) | `200 OK` / `404 Not Found` |
| `POST` | `/user/edit` | Public | `id` | `Users` (JSON) | `Users` (JSON) | `200 OK` |
| `POST` | `/booking/flight` | Public | `userId`, `flightId`, `seats`, `price` | None | `Users.Booking` (JSON) | `200 OK` |
| `POST` | `/booking/hotel` | Public | `userId`, `hotelId`, `rooms`, `price` | None | `Users.Booking` (JSON) | `200 OK` |
| `GET` | `/admin/users` | Unprotected | None | None | `List<Users>` | `200 OK` |
| `POST` | `/admin/flight` | Unprotected | None | `Flight` (JSON) | `Flight` (JSON) | `200 OK` |
| `PUT` | `/admin/flight/{id}` | Unprotected | `id` (Path) | `Flight` (JSON) | `Flight` (JSON) | `200 OK` / `404 Not Found` |
| `POST` | `/admin/hotel` | Unprotected | None | `Hotel` (JSON) | `Hotel` (JSON) | `200 OK` |
| `PUT` | `/admin/hotel/{id}` | Unprotected | `id` (Path) | `Hotel` (JSON) | `Hotel` (JSON) | `200 OK` / `404 Not Found` |

---

## 7. EXISTING FEATURE ANALYSIS

| Feature Area | Category | Audit Findings & Verification |
|---|---|---|
| **User Registration** | Fully Implemented | User enters name, email, phone, password. Validates duplicate email, hashes password with BCrypt, stores default role `USER`. |
| **User Login** | Fully Implemented (Insecure) | Verifies BCrypt hash. Stores session in Redux and localStorage. Security defect: passes raw password in URL query string. |
| **User Profile Editing** | Fully Implemented | User can edit `firstName`, `lastName`, and `phoneNumber` from `/profile`. |
| **Booking History Display** | Partially Implemented | Displays bookings stored in user document. Contains hardcoded mock fallback data if bookings list is empty. |
| **Flight Search** | Partially Implemented | Searches available flights client-side by matching `from` and `to` strings. Date and travelers inputs are non-functional filters. |
| **Flight Reservation** | Fully Implemented | Validates seat availability, decrements available seats in database, adds booking to user document. |
| **Hotel Search** | Partially Implemented | Searches available hotels client-side by matching city location. Date inputs are non-functional. |
| **Hotel Reservation** | Backend Only (Broken in UI) | Backend endpoint `/booking/hotel` works; frontend calls `/booking/flight` with wrong parameters, resulting in failed bookings. |
| **Admin Catalog Management** | Fully Implemented | Admin can create and update flights and hotels via forms and interactive tables. |
| **Admin User Lookup** | Fully Implemented | Admin can search any registered user by email and view contact info. |
| **Cancellation & Refunds** | **Not Implemented** | No models, endpoints, or UI exist. |
| **Reviews & Ratings** | **Not Implemented (UI Mock Only)** | Static star ratings and review counts hardcoded in page views. No backend entity or submission capability. |
| **Live Flight Status** | **Not Implemented** | No real-time status tracking, gate info, or mock simulator. |
| **Seat / Room Selection** | **Not Implemented** | Quantity input only; no interactive cabin map or room selection. |
| **Dynamic Pricing** | **Not Implemented** | Prices are static numbers in database; no dynamic multiplier. |
| **Personalized Recommendations** | **Not Implemented (UI Mock Only)** | Homepage showcases are static Unsplash image cards. |

---

## 8. END-TO-END WORKFLOWS

### Workflow A: User Registration & Login
```mermaid
sequenceDiagram
    autonumber
    actor User
    participant Dialog as SignupDialog.tsx
    participant API as api/index.js
    participant Ctrl as UserController.java
    participant Service as UserServices.java
    participant Repo as UserRepository.java
    participant DB as MongoDB (users)
    participant Store as Redux Toolkit

    User->>Dialog: Enters Name, Email, Password, Phone
    Dialog->>API: signup(firstName, lastName, email, phone, password)
    API->>Ctrl: POST /user/signup (RequestBody: Users)
    Ctrl->>Service: signup(user)
    Service->>Repo: findByEmail(email)
    Repo->>DB: Query by email
    DB-->>Repo: null (not found)
    Service->>Service: BCryptPasswordEncoder.encode(rawPassword)
    Service->>Repo: save(user)
    DB-->>Repo: Saved User Entity
    Repo-->>Service: Users
    Service-->>Ctrl: Users
    Ctrl-->>API: 200 OK (Users JSON)
    API-->>Dialog: Users JSON
    Dialog->>Store: dispatch(setUser(user))
    Store->>Store: localStorage.setItem("user", JSON)
    Dialog-->>User: Authenticated Navbar UI Rendered
```

### Workflow B: Flight Search & Booking
```mermaid
sequenceDiagram
    autonumber
    actor User
    participant Home as pages/index.tsx
    participant FlightPage as pages/book-flight/[id]
    participant API as api/index.js
    participant Ctrl as BookingController.java
    participant Service as BookingService.java
    participant FlightRepo as FlightRepository.java
    participant UserRepo as UserRepository.java
    participant DB as MongoDB

    Home->>API: getflight()
    API->>DB: GET /flight -> FlightRepository.findAll()
    DB-->>Home: List of Flights
    User->>Home: Filter "From" & "To" -> Click "Book Now"
    Home->>FlightPage: Navigate /book-flight/[id]
    User->>FlightPage: Select Quantity -> Click "Proceed to Payment"
    FlightPage->>API: handleflightbooking(userId, flightId, seats, grandTotal)
    API->>Ctrl: POST /booking/flight?userId=...&flightId=...&seats=...&price=...
    Ctrl->>Service: bookFlight(userId, flightId, seats, price)
    Service->>UserRepo: findById(userId)
    Service->>FlightRepo: findById(flightId)
    Service->>Service: Check flight.availableSeats >= seats
    Service->>Service: flight.setAvailableSeats(seats - quantity)
    Service->>FlightRepo: save(flight)
    Service->>Service: Construct Booking subdocument
    Service->>Service: user.getBookings().add(booking)
    Service->>UserRepo: save(user)
    DB-->>Service: Saved User
    Service-->>Ctrl: Booking Entity
    Ctrl-->>API: 200 OK (Booking JSON)
    API-->>FlightPage: Success
    FlightPage->>FlightPage: router.push("/profile")
```

---

## 9. BUGS AND TECHNICAL LIMITATIONS

### 9.1 Verified Functional Bugs

```mermaid
graph LR
    subgraph Bug1 ["Critical Bug: Hotel Booking"]
        H1["book-hotel/[id]/index.tsx"] -->|Calls| H2["api/index.js: handlehotelbooking()"]
        H2 -->|Requests WRONG URL| H3["POST /booking/flight (with hotel params)"]
        H3 -->|Throws 500 Error| H4["Missing flightId/seats param on server"]
    end
```

1. **Incorrect Hotel Booking URL:**
   - **Location:** `makemytour/src/api/index.js` (line 199)
   - **Current Code:**
     ```javascript
     export const handlehotelbooking = async (userId, hotelId, rooms, price) => {
       try {
         const url = `${BACKEND_URL}/booking/flight?userId=${userId}&hotelId=${hotelId}&rooms=${rooms}&price=${price}`;
         const res = await axios.post(url);
     ```
   - **Consequence:** Requests `/booking/flight` instead of `/booking/hotel`. Backend fails with missing required parameters (`flightId`, `seats`).
2. **Plaintext Password in Query Parameters:**
   - **Location:** `makemytour/src/api/index.js` (line 7) and `UserController.java` (line 17)
   - **Current Code:**
     ```javascript
     const url = `${BACKEND_URL}/user/login?email=${email}&password=${password}`;
     const res = await axios.post(url);
     ```
   - **Consequence:** Exposes user passwords in plaintext in web server access logs, browser history, and proxy servers.
3. **Password Hash Leaked in User Responses:**
   - **Location:** `UserController.java` (all endpoints) and `AdminController.java` (`/admin/users`)
   - **Consequence:** Full `Users` entity is returned directly without a Data Transfer Object (DTO), transmitting the BCrypt hashed password over the wire to the frontend.
4. **Copy-Paste Exception Message in `BookingService.java`:**
   - **Location:** `BookingService.java` (line 74)
   - **Current Code:** `throw new RuntimeException("User or flight not found");` inside `bookhotel()`. Should read `"User or hotel not found"`.
5. **Typo in Component Filename:**
   - **Location:** `makemytour/src/components/Fotter.tsx` (spelled `Fotter` instead of `Footer`).
6. **State Setter Variable Typos:**
   - **Location:** `SignupDialog.tsx`, `book-flight/[id]/index.tsx`, `book-hotel/[id]/index.tsx` declare `const [open, setopem] = useState(false);` (spelled `setopem`).

### 9.2 Configuration & Environment Issues
1. **Placeholder MongoDB URI:**
   - `src/main/resources/application.properties` specifies `spring.data.mongodb.uri=your mongodb url`. Causes application failure on startup without configuration.
2. **Placeholder Frontend Backend URL:**
   - `makemytour/src/api/index.js` specifies `const BACKEND_URL = "your backend url";`. All frontend API calls will fail with network errors until updated.
3. **Uninstalled Node Modules:**
   - `makemytour/node_modules` does not exist in the repository; dependencies have never been installed.

### 9.3 Technical Debt & Architecture Deficiencies
1. **No Data Validation:**
   - Neither backend models nor controller endpoints validate incoming data (`@Valid`, `@NotNull`, `@NotBlank`). Empty names, invalid emails, negative prices, and negative quantities can be saved to MongoDB.
2. **Lack of Transaction Management:**
   - `BookingService` does not have `@Transactional`. If saving the user document fails after saving the decremented flight inventory, inventory is permanently lost.
3. **No Database Indexing:**
   - `email` in `Users`, `location` in `Hotel`, and `from`/`to` in `Flight` are not indexed with `@Indexed`, resulting in unindexed table scans in MongoDB.
4. **No Pagination:**
   - All `findAll()` repository queries retrieve the entire collection, which will cause out-of-memory errors as data grows.

---

## 10. SIX-FEATURE INTERNSHIP GAP ANALYSIS

The table below contrasts the **existing training baseline** against the **six upcoming internship assignments**:

| Internship Assignment | Existing Baseline Functionality | What Is Completely New | Classes / Files Reused | Classes / Files Requiring Modification | New Models & Repositories Needed | New Backend APIs Needed | New Frontend UI Needed | Dependencies on Existing Features |
|---|---|---|---|---|---|---|---|---|
| **1. Cancellation and Refund Management** | None. Bookings cannot be updated or cancelled once created. | Cancellation policy rules, refund percentage calculation, inventory restoration, cancellation audit logs. | `BookingService.java`, `profile/index.tsx` | `Users.java` (add status to `Booking`), `BookingService.java`, `BookingController.java`, `profile/index.tsx` | `RefundRecord.java`, `RefundRepository.java` | `POST /booking/cancel`, `GET /admin/refunds`, `POST /admin/refund/process` | Cancellation button & modal on profile page, Refund Status tab on Admin panel. | Strictly depends on existing `Booking` model and inventory restoration. |
| **2. Reviews and Ratings** | None (only static hardcoded stars and counts in hotel UI). | Review submission, star rating input (1-5), user verification (only booked users can review), aggregate rating calculator. | `Hotel.java`, `Flight.java`, `book-hotel/[id]/index.tsx` | `Hotel.java` & `Flight.java` (add average rating fields), `HotelRepository.java`, `FlightRepository.java` | `Review.java`, `ReviewRepository.java` | `POST /reviews`, `GET /reviews/{type}/{id}`, `GET /reviews/summary/{type}/{id}` | Star rating interactive input, review list component, review submission modal. | Depends on user authentication and booking confirmation. |
| **3. Live Flight Status (Mock API)** | None. Departure and arrival are static text strings. | Real-time flight schedule engine, status simulation (On Time, Delayed, Boarding, Landed, Cancelled), terminal & gate tracking. | `Flight.java`, `index.tsx`, `FlightList.tsx` | `Flight.java` (add gate, terminal, status), `RootController.java`, `index.tsx` | `FlightStatusRecord.java` (or embedded in Flight) | `GET /flight/{id}/live-status`, `POST /admin/flight/{id}/status` | Live flight tracker component, status indicator badge (green/yellow/red), flight search status widget. | Extends existing `Flight` model. |
| **4. Interactive Seat & Room Selection** | None. Only a generic numeric input (`quantity`) exists. | Interactive visual aircraft cabin seat map (Economy/Business, window/aisle), hotel room layout selector, seat hold lock mechanism. | `Flight.java`, `Hotel.java`, `book-flight/[id]`, `book-hotel/[id]` | `Flight.java` (seat layout matrix), `Hotel.java` (room number list), `BookingService.java` | `SeatMap.java`, `RoomType.java` | `GET /flight/{id}/seats`, `POST /flight/{id}/select-seat`, `GET /hotel/{id}/rooms` | SVG/Canvas visual aircraft seating grid, interactive hotel room type cards, seat legend (available/selected/taken). | Directly modifies `bookFlight` and `bookhotel` workflows. |
| **5. Dynamic Pricing Engine** | None. Prices are static fixed numbers (`price`, `pricePerNight`). | Demand-based price surge calculation, time-to-departure decay/surge, weekend pricing rules, occupancy threshold surge. | `BookingService.java`, `Flight.java`, `Hotel.java` | `Flight.java` (basePrice, surgeMultiplier), `Hotel.java`, `BookingService.java`, `api/index.js` | `PricingRule.java`, `PricingRuleRepository.java` | `GET /pricing/flight/{id}`, `GET /pricing/hotel/{id}` | Price breakdown badge ("Surge Pricing Applied", "Low Demand Discount"), real-time fare calculator on booking pages. | Modifies price calculation in search and booking pages. |
| **6. Personalized Recommendations** | None (homepage offers and wonders are hardcoded mock image arrays). | User preference profiling, collaborative or content-based recommendation logic based on past bookings, city affinity scoring. | `index.tsx`, `UserServices.java` | `index.tsx` (replace hardcoded arrays with API calls), `UserController.java` | `UserPreference.java` (or inferred from `Users.bookings`) | `GET /recommendations/flights/{userId}`, `GET /recommendations/hotels/{userId}` | "Recommended For You" dynamic carousel on homepage, "Popular in [City]" recommendation widgets. | Depends on user booking history and active session. |

---

## 11. RECOMMENDED INTEGRATION ARCHITECTURE

To support the six internship features cleanly without creating spaghetti code, the following architectural enhancements should be planned:

```mermaid
graph TD
    subgraph ExistingCore ["Existing Core (To Be Preserved)"]
        UserCore["Users & UserServices"]
        FlightCore["Flight & FlightRepository"]
        HotelCore["Hotel & HotelRepository"]
    end

    subgraph IndependentBooking ["Architecture Refactor: Standalone Bookings"]
        BookingEntity["Standalone Booking Document (_id, userId, targetId, type, status, seatNumbers, roomNumbers)"]
        BookingRepo["BookingRepository"]
        BookingEntity --> BookingRepo
    end

    subgraph NewInternshipModules ["New Modular Services"]
        RefundModule["1. Refund & Cancellation Service"]
        ReviewModule["2. Review & Rating Service"]
        StatusModule["3. Live Flight Status Engine"]
        SeatModule["4. Seat & Room Allocation Service"]
        PricingModule["5. Dynamic Pricing Engine"]
        RecommenderModule["6. Recommendation Engine"]
    end

    ExistingCore --> IndependentBooking
    IndependentBooking --> RefundModule
    ExistingCore --> ReviewModule
    ExistingCore --> StatusModule
    IndependentBooking --> SeatModule
    ExistingCore --> PricingModule
    IndependentBooking --> RecommenderModule
```

### Key Architectural Recommendations:
1. **Promote `Booking` to a First-Class MongoDB Collection:**
   - Migrate from embedded `Users.bookings` to a dedicated `bookings` collection (`@Document(collection = "bookings")`). This enables cancellations, refunds, seat assignments, and review validations without bloating the user record.
2. **Implement Global Exception Handling:**
   - Create `@RestControllerAdvice` with structured error responses (`timestamp`, `status`, `error`, `message`, `path`).
3. **DTO (Data Transfer Object) Layer:**
   - Implement DTOs for `UserResponseDTO` (omitting password hash), `FlightRequestDTO`, and `BookingRequestDTO` with Bean Validation (`@Valid`).
4. **Fix API URL Bug & Standardize Base URLs:**
   - Correct `handlehotelbooking` endpoint URL to `/booking/hotel`.
   - Externalize `BACKEND_URL` in frontend using Next.js environment variables (`process.env.NEXT_PUBLIC_BACKEND_URL`).

---

## 12. EXECUTION AND TESTING INSTRUCTIONS

### 12.1 Prerequisites
- **Java:** JDK 17 or higher (Verified: OpenJDK 21 is installed).
- **Node.js:** v18+ (Verified: v24.22.1 and npm 11.19.1 are installed).
- **Database:** MongoDB Community Server running locally on port `27017` or a MongoDB Atlas cloud cluster.

### 12.2 Backend Setup & Execution
1. Open `make-my-trip-clone-springboot-main/src/main/resources/application.properties`.
2. Update the MongoDB URI:
   ```properties
   spring.application.name=makemytrip
   server.port=8080
   spring.data.mongodb.uri=mongodb://localhost:27017/makemytrip
   spring.data.mongodb.database=makemytrip
   spring.autoconfigure.exclude=org.springframework.boot.autoconfigure.security.servlet.SecurityAutoConfiguration
   ```
3. Open terminal in `make-my-trip-clone-springboot-main`:
   ```powershell
   # Compile and package without tests
   .\mvnw.cmd clean package -DskipTests
   
   # Run the Spring Boot application
   .\mvnw.cmd spring-boot:run
   ```
4. Verify backend health by visiting: `http://localhost:8080/` (Expected response: `"✅ It's running on port 8080!"`).

### 12.3 Frontend Setup & Execution
1. Open `make-my-trip-clone-springboot-main/makemytour/src/api/index.js`.
2. Update line 3 with the backend URL:
   ```javascript
   const BACKEND_URL = "http://localhost:8080";
   ```
3. Fix the known hotel booking endpoint bug in line 199:
   ```javascript
   const url = `${BACKEND_URL}/booking/hotel?userId=${userId}&hotelId=${hotelId}&rooms=${rooms}&price=${price}`;
   ```
4. Open terminal in `make-my-trip-clone-springboot-main/makemytour`:
   ```powershell
   # Install dependencies
   npm install
   
   # Run the Next.js development server
   npm run dev
   ```
5. Access the application at: `http://localhost:3000`.

### 12.4 Automated Test Audit Result
- Executed command: `.\mvnw.cmd test`
- **Result:** `BUILD FAILURE`
- **Root Cause:**
  `java.lang.IllegalArgumentException: The connection string is invalid. Connection strings must start with either 'mongodb://' or 'mongodb+srv://'`
- **Diagnosis:** Spring Boot Test (`MakemytripApplicationTests`) attempts to connect to MongoDB upon application context load, which fails due to the placeholder URI `your mongodb url`. Once a valid MongoDB URI is supplied, the application context loads successfully.

---

## 13. FINAL TRAINING PROJECT BASELINE

This audit formally records the **intact, unmodified baseline** of the MakeMyTour training project:

```text
BASELINE SIGN-OFF RECORD
---------------------------------------------------------------------------------
Project Name:          MakeMyTour (ElevanceSkills Spring Boot Training Project)
Source Code Modified:  NO (0 files modified, 0 files deleted, 0 files created in src)
Backend Build State:   COMPILED SUCCESSFULLY (14 classes compiled with release 17)
Frontend Build State:  UNCOMPILED (Requires npm install in makemytour)
Existing Core Models:  Users, Flight, Hotel, embedded Booking
Existing Repositories: UserRepository, FlightRepository, HotelRepository
Existing Services:     UserServices, BookingService
Existing Controllers:  RootController, UserController, BookingController, AdminController
---------------------------------------------------------------------------------
```

The original training codebase has been preserved in its entirety. No internship assignments have been implemented, no refactoring has been executed, and no dependencies have been altered.

---
*Report prepared and submitted for user review and approval.*

