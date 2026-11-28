import axios from "axios";

const BACKEND_URL = process.env.NEXT_PUBLIC_BACKEND_URL || "http://localhost:8080";

// Enable credentials for HttpOnly cookie session support
axios.defaults.withCredentials = true;

// Helper to extract cookie by name
export const getCookie = (name) => {
  if (typeof document === "undefined") return null;
  const match = document.cookie.match(new RegExp("(^|;\\s*)(" + name + ")=([^;]*)"));
  return match ? decodeURIComponent(match[3]) : null;
};

export const getAuthToken = () => {
  if (typeof window !== "undefined" && window.localStorage) {
    try {
      const directToken = localStorage.getItem("token") || localStorage.getItem("authToken");
      if (directToken && directToken !== "null" && directToken !== "undefined") {
        return directToken;
      }
      const stored = localStorage.getItem("user");
      if (stored) {
        const parsed = JSON.parse(stored);
        const token = parsed.token || parsed.id || parsed._id;
        if (token && token !== "null" && token !== "undefined") {
          return token;
        }
      }
    } catch (e) {}
  }
  return null;
};

export const getAuthHeaders = () => {
  const headers = {};
  const csrf = getCookie("XSRF-TOKEN");
  if (csrf) {
    headers["X-CSRF-TOKEN"] = csrf;
  }
  const token = getAuthToken();
  if (token) {
    headers["Authorization"] = `Bearer ${token}`;
  }
  return headers;
};

// Global Axios Request Interceptor: automatically attaches CSRF header & fallback Bearer token
axios.interceptors.request.use((config) => {
  config.headers = config.headers || {};

  // Auto-attach CSRF token for mutating requests
  const csrf = getCookie("XSRF-TOKEN");
  if (csrf && ["post", "put", "delete", "patch"].includes(config.method?.toLowerCase())) {
    config.headers["X-CSRF-TOKEN"] = csrf;
  }

  // Fallback Bearer token for non-cookie environments
  const token = getAuthToken();
  if (token && !config.headers.Authorization) {
    config.headers.Authorization = `Bearer ${token}`;
  }

  return config;
});

export const getCsrfToken = async () => {
  try {
    const res = await axios.get(`${BACKEND_URL}/auth/csrf`);
    return res.data;
  } catch (error) {
    console.error("Failed to fetch CSRF token", error);
  }
};

export const login = async (email, password) => {
  try {
    const res = await axios.post(`${BACKEND_URL}/user/login`, {
      email,
      password,
    });
    return res.data;
  } catch (error) {
    throw error;
  }
};

export const signup = async (
  firstName,
  lastName,
  email,
  phoneNumber,
  password
) => {
  try {
    const res = await axios.post(`${BACKEND_URL}/user/signup`, {
      firstName,
      lastName,
      email,
      phoneNumber,
      password,
    });
    return res.data;
  } catch (error) {
    throw error;
  }
};

export const logoutUser = async () => {
  try {
    const res = await axios.post(`${BACKEND_URL}/user/logout`);
    if (typeof window !== "undefined" && window.localStorage) {
      localStorage.removeItem("user");
      localStorage.removeItem("token");
      localStorage.removeItem("authToken");
    }
    return res.data;
  } catch (error) {
    console.error("Logout error", error);
  }
};

export const getuserbyemail = async (email) => {
  try {
    const res = await axios.get(`${BACKEND_URL}/user/email?email=${email}`);
    return res.data;
  } catch (error) {
    throw error;
  }
};

export const editprofile = async (
  id,
  firstName,
  lastName,
  email,
  phoneNumber
) => {
  try {
    const res = await axios.post(`${BACKEND_URL}/user/edit?id=${id}`, {
      firstName,
      lastName,
      email,
      phoneNumber,
    });
    return res.data;
  } catch (error) {
    throw error;
  }
};

export const getflight = async () => {
  try {
    const res = await axios.get(`${BACKEND_URL}/flight`);
    return res.data;
  } catch (error) {
    console.log(error);
  }
};

export const addflight = async (
  flightName,
  from,
  to,
  departureTime,
  arrivalTime,
  price,
  availableSeats
) => {
  try {
    const res = await axios.post(`${BACKEND_URL}/admin/flight`, {
      flightName,
      from,
      to,
      departureTime,
      arrivalTime,
      price,
      availableSeats,
    });
    return res.data;
  } catch (error) {
    console.log(error);
  }
};

export const editflight = async (
  id,
  flightName,
  from,
  to,
  departureTime,
  arrivalTime,
  price,
  availableSeats
) => {
  try {
    const res = await axios.put(`${BACKEND_URL}/admin/flight/${id}`, {
      flightName,
      from,
      to,
      departureTime,
      arrivalTime,
      price,
      availableSeats,
    });
    return res.data;
  } catch (error) {
    console.log(error);
  }
};

export const gethotel = async () => {
  try {
    const res = await axios.get(`${BACKEND_URL}/hotel`);
    return res.data;
  } catch (error) {
    console.log(error);
  }
};

export const addhotel = async (
  hotelName,
  location,
  pricePerNight,
  availableRooms,
  amenities
) => {
  try {
    const res = await axios.post(`${BACKEND_URL}/admin/hotel`, {
      hotelName,
      location,
      pricePerNight,
      availableRooms,
      amenities,
    });
    return res.data;
  } catch (error) {
    console.log(error);
  }
};

export const edithotel = async (
  id,
  hotelName,
  location,
  pricePerNight,
  availableRooms,
  amenities
) => {
  try {
    const res = await axios.put(`${BACKEND_URL}/admin/hotel/${id}`, {
      hotelName,
      location,
      pricePerNight,
      availableRooms,
      amenities,
    });
    return res.data;
  } catch (error) {
    console.log(error);
  }
};

export const handleflightbooking = async (userId, flightId, seats, price) => {
  try {
    const url = `${BACKEND_URL}/booking/flight?userId=${userId}&flightId=${flightId}&seats=${seats}&price=${price}`;
    const res = await axios.post(url);
    return res.data;
  } catch (error) {
    console.log(error);
  }
};

export const handlehotelbooking = async (userId, hotelId, rooms, price) => {
  try {
    const url = `${BACKEND_URL}/booking/hotel?userId=${userId}&hotelId=${hotelId}&rooms=${rooms}&price=${price}`;
    const res = await axios.post(url);
    return res.data;
  } catch (error) {
    console.log(error);
  }
};

export const previewcancellation = async (userId, bookingId) => {
  try {
    const url = `${BACKEND_URL}/booking/cancel/preview?userId=${userId}&bookingId=${bookingId}`;
    const res = await axios.get(url, { headers: getAuthHeaders() });
    return res.data;
  } catch (error) {
    throw error;
  }
};

export const cancelbooking = async (userId, bookingId, reason, cancellationNote = "") => {
  try {
    const url = `${BACKEND_URL}/booking/cancel`;
    const res = await axios.post(
      url,
      {
        userId,
        bookingId,
        reason,
        cancellationNote,
      },
      { headers: getAuthHeaders() }
    );
    return res.data;
  } catch (error) {
    throw error;
  }
};

export const getuserrefunds = async (userId) => {
  try {
    const url = `${BACKEND_URL}/booking/refunds?userId=${userId}`;
    const res = await axios.get(url, { headers: getAuthHeaders() });
    return res.data;
  } catch (error) {
    throw error;
  }
};

export const getrefunddetails = async (userId, refundId) => {
  try {
    const url = `${BACKEND_URL}/booking/refunds/${refundId}?userId=${userId}`;
    const res = await axios.get(url, { headers: getAuthHeaders() });
    return res.data;
  } catch (error) {
    throw error;
  }
};

export const getadminrefunds = async (adminUserId, status = "") => {
  try {
    const statusParam = status ? `&status=${encodeURIComponent(status)}` : "";
    const url = `${BACKEND_URL}/admin/refunds?adminUserId=${adminUserId}${statusParam}`;
    const res = await axios.get(url, { headers: getAuthHeaders() });
    return res.data;
  } catch (error) {
    throw error;
  }
};

export const updateadminrefundstatus = async (adminUserId, refundId, status, note = "") => {
  try {
    const url = `${BACKEND_URL}/admin/refunds/${refundId}/status`;
    const res = await axios.put(
      url,
      {
        adminUserId,
        status,
        note,
      },
      { headers: getAuthHeaders() }
    );
    return res.data;
  } catch (error) {
    throw error;
  }
};

/* ============================================================
   INTERNSHIP TASK 2: REVIEWS, RATINGS & MODERATION API
   ============================================================ */

export const fetchReviewStats = async (targetType, targetId) => {
  try {
    const res = await axios.get(`${BACKEND_URL}/reviews/stats`, {
      params: { targetType, targetId },
    });
    return res.data;
  } catch (error) {
    console.error("Error fetching review stats", error);
    return null;
  }
};

export const fetchReviews = async ({ targetType, targetId, rating, hasPhotos, sort = "NEWEST", page = 0, size = 10 }) => {
  try {
    const params = { targetType, targetId, sort, page, size };
    if (rating) params.rating = rating;
    if (hasPhotos) params.hasPhotos = true;
    const res = await axios.get(`${BACKEND_URL}/reviews`, { params });
    return res.data;
  } catch (error) {
    console.error("Error fetching reviews", error);
    return { content: [], totalElements: 0, totalPages: 0 };
  }
};

export const checkReviewEligibility = async (targetType, targetId) => {
  try {
    const res = await axios.get(`${BACKEND_URL}/reviews/eligibility`, {
      params: { targetType, targetId },
    });
    return res.data;
  } catch (error) {
    return { eligible: false, eligibleBookings: [] };
  }
};

export const uploadReviewPhoto = async (file) => {
  const formData = new FormData();
  formData.append("file", file);
  const res = await axios.post(`${BACKEND_URL}/reviews/upload-photo`, formData, {
    headers: { "Content-Type": "multipart/form-data" },
  });
  return res.data.photoUrl;
};

export const createReview = async (reviewData) => {
  const res = await axios.post(`${BACKEND_URL}/reviews`, reviewData);
  return res.data;
};

export const editReview = async (reviewId, reviewData) => {
  const res = await axios.put(`${BACKEND_URL}/reviews/${reviewId}`, reviewData);
  return res.data;
};

export const deleteReview = async (reviewId) => {
  const res = await axios.delete(`${BACKEND_URL}/reviews/${reviewId}`);
  return res.data;
};

export const toggleHelpfulVote = async (reviewId) => {
  const res = await axios.post(`${BACKEND_URL}/reviews/${reviewId}/vote`);
  return res.data;
};

export const reportReview = async (reviewId, reason, details = "") => {
  const res = await axios.post(`${BACKEND_URL}/reviews/${reviewId}/report`, {
    reason,
    details,
  });
  return res.data;
};

export const addReviewReply = async (reviewId, comment) => {
  const res = await axios.post(`${BACKEND_URL}/reviews/${reviewId}/replies`, {
    comment,
  });
  return res.data;
};

export const deleteReviewReply = async (replyId) => {
  const res = await axios.delete(`${BACKEND_URL}/reviews/replies/${replyId}`);
  return res.data;
};

export const reportReviewReply = async (replyId, reason, details = "") => {
  const res = await axios.post(`${BACKEND_URL}/reviews/replies/${replyId}/report`, {
    reason,
    details,
  });
  return res.data;
};

export const fetchAdminReportedReviews = async (status = "PENDING") => {
  const res = await axios.get(`${BACKEND_URL}/admin/reviews/reports`, {
    params: { status },
  });
  return res.data;
};

export const moderateReview = async (reviewId, action, notes = "") => {
  const res = await axios.put(`${BACKEND_URL}/admin/reviews/${reviewId}/moderate`, {
    action,
    notes,
  });
  return res.data;
};

export const moderateReviewReply = async (replyId, action, notes = "") => {
  const res = await axios.put(`${BACKEND_URL}/admin/reviews/replies/${replyId}/moderate`, {
    action,
    notes,
  });
  return res.data;
};
