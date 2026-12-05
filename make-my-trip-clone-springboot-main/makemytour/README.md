# MakeMyTour Frontend — Next.js 15 & React 19 Client

The web client for **MakeMyTour**, an enterprise-grade full-stack travel booking application inspired by MakeMyTrip.

Built with **Next.js 15 (Pages Router)**, **React 19**, **TypeScript**, **Redux Toolkit**, and styled with **Tailwind CSS** and **Radix UI** primitives.

---

## 🛠️ Tech Stack

- **Framework:** [Next.js 15](https://nextjs.org/)
- **UI Library:** [React 19](https://react.dev/)
- **Language:** [TypeScript](https://www.typescriptlang.org/)
- **Styling:** [Tailwind CSS 3.4](https://tailwindcss.com/) & [PostCSS](https://postcss.org/)
- **UI Primitives:** Radix UI components (Dialog, Dropdown Menu, Tabs, Avatar, Table, ScrollArea)
- **Icons:** [Lucide React](https://lucide.dev/)
- **State Management:** [Redux Toolkit](https://redux-toolkit.js.org/)
- **HTTP Client:** [Axios](https://axios-http.com/) (configured with `withCredentials: true` and automated `X-CSRF-TOKEN` injection)

---

## 🚀 Getting Started

### Prerequisites

- **Node.js:** v18.x or higher
- **npm:** v9.x or higher
- **MakeMyTour Backend:** Running on `http://localhost:8080`

### Installation

```bash
cd makemytour
npm ci
```

### Development Server

Run the development server on `http://localhost:3000`:

```bash
npm run dev
```

### Production Build

```bash
npm run build
npm start
```

---

## 🧭 Page Routes & Features

| Route | Description |
|---|---|
| `/` | **Landing & Search:** Tabbed search for Flights and Hotels with origin/destination, dates, passenger and room pickers, and live search results. |
| `/book-flight/[id]` | **Flight Checkout:** Dynamic seat selection, passenger detail input, fare summary calculation, and review section. |
| `/book-hotel/[id]` | **Hotel Checkout:** Room booking, guest information input, night calculation, photo gallery, and verified reviews. |
| `/profile` | **User Profile & Bookings:** View active and past bookings, access booking cancellation with live refund preview, and visual refund progress tracking. |
| `/admin` | **Admin Dashboard:** Four management consoles: Flights inventory, Hotels inventory, Registered Users, and Refund request approvals/audit tracking. |

---

## 🧩 Key Components

### 1. Booking Cancellation & Refund
- **`CancellationDialog.tsx`**: Reusable modal dialog presenting cancellation preview, calculation of refundable amounts based on 24h policies, policy terms, and reason selector.
- **`RefundTracker.tsx`**: Interactive multi-stage visual timeline showing refund progression (`PENDING` ➔ `PROCESSED` ➔ `COMPLETED` / `REQUIRES_REVIEW`) with timestamps and policy details.

### 2. Customer Reviews & Ratings
- **`Reviews/ReviewSection.tsx`**: Target-specific reviews container displaying aggregated score cards, rating distribution bar charts, and filtered review listings.
- **`Reviews/ReviewCard.tsx`**: Individual review presentation card featuring star rating, stay date, photo gallery modal, verified booking badge, helpful upvote button, and administrative replies.
- **`Reviews/ReviewFormDialog.tsx`**: Modal for submitting new reviews with star selection, review text, and image attachment (with client-side file size and format validation).
- **`Reviews/ReportDialog.tsx`**: Community reporting modal to flag objectionable reviews with structured violation categories.

### 3. API & Security Layer
- **`src/api/index.js`**: Centralized Axios client configured with:
  - Base URL default: `http://localhost:8080` (or `NEXT_PUBLIC_BACKEND_URL`)
  - `withCredentials: true` ensuring `MK_SESSION` HttpOnly cookies are transmitted.
  - Automatic injection of `X-CSRF-TOKEN` on all state-altering requests (`POST`, `PUT`, `DELETE`).
