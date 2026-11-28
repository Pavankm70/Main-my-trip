"use client";
import { Button } from "@/components/ui/button";
import { Input } from "@/components/ui/input";
import { Label } from "@/components/ui/label";
import { useEffect, useState } from "react";
import { Tabs, TabsContent, TabsList, TabsTrigger } from "@/components/ui/tabs";
import {
  Card,
  CardContent,
  CardDescription,
  CardHeader,
  CardTitle,
} from "@/components/ui/card";
import {
  Table,
  TableBody,
  TableCell,
  TableHead,
  TableHeader,
  TableRow,
} from "@/components/ui/table";

import { Textarea } from "@/components/ui/textarea";
import FlightList from "@/components/Flights/Flightlist";
import {
  addflight,
  addhotel,
  editflight,
  edithotel,
  getuserbyemail,
  getadminrefunds,
  updateadminrefundstatus,
  fetchAdminReportedReviews,
  moderateReview,
  moderateReviewReply,
} from "@/api";
import { ShieldAlert, EyeOff, CheckCircle, Trash2, XCircle, Star, Image as ImageIcon } from "lucide-react";
import { useSelector } from "react-redux";
import HotelList from "@/components/Hotel/Hotel";
const mockFlights = [
  {
    _id: "1",
    flightName: "AirOne 101",
    from: "New York",
    to: "London",
    departureTime: "2023-07-01T08:00",
    arrivalTime: "2023-07-01T20:00",
    price: 500,
    availableSeats: 150,
  },
  {
    _id: "2",
    flightName: "SkyHigh 202",
    from: "Paris",
    to: "Tokyo",
    departureTime: "2023-07-02T10:00",
    arrivalTime: "2023-07-03T06:00",
    price: 800,
    availableSeats: 200,
  },
  {
    _id: "3",
    flightName: "EagleWings 303",
    from: "Los Angeles",
    to: "Sydney",
    departureTime: "2023-07-03T22:00",
    arrivalTime: "2023-07-05T06:00",
    price: 1200,
    availableSeats: 180,
  },
];

const mockHotels = [
  {
    _id: "1",
    hotelName: "Luxury Palace",
    location: "Paris, France",
    pricePerNight: 300,
    availableRooms: 50,
    amenities: "Wi-Fi, Pool, Spa, Restaurant",
  },
  {
    _id: "2",
    hotelName: "Seaside Resort",
    location: "Bali, Indonesia",
    pricePerNight: 200,
    availableRooms: 100,
    amenities: "Beach Access, Wi-Fi, Restaurant, Water Sports",
  },
  {
    _id: "3",
    hotelName: "Mountain Lodge",
    location: "Aspen, Colorado",
    pricePerNight: 250,
    availableRooms: 30,
    amenities: "Ski-in/Ski-out, Fireplace, Hot Tub, Restaurant",
  },
];
interface User {
  _id: string;
  firstName: string;
  lastName: string;
  email: string;
  role: string;
  phoneNumber: string;
}

function UserSearch() {
  const [email, setEmail] = useState("");
  const [user, setUser] = useState<User | null>(null);

  const handleSearch = async (e: React.FormEvent) => {
    e.preventDefault();
    const data = await getuserbyemail(email);
    const mockUser: User = data;
    setUser(mockUser);
  };

  return (
    <div className="space-y-4">
      <form onSubmit={handleSearch} className="flex gap-2">
        <div className="flex-1">
          <Label htmlFor="email" className="sr-only">
            Email
          </Label>
          <Input
            id="email"
            type="email"
            placeholder="Search user by email"
            value={email}
            onChange={(e) => setEmail(e.target.value)}
            required
          />
        </div>
        <Button type="submit">Search</Button>
      </form>
      {user && (
        <div className="border p-4 rounded-md">
          <h3 className="font-bold mb-2">User Details</h3>
          <p>
            <strong>Name:</strong> {user.firstName} {user.lastName}
          </p>
          <p>
            <strong>Email:</strong> {user.email}
          </p>
          <p>
            <strong>Role:</strong> {user.role}
          </p>
          <p>
            <strong>Phone:</strong> {user.phoneNumber}
          </p>
        </div>
      )}
    </div>
  );
}

interface Hotel {
  id?: string;
  hotelName: string;
  location: string;
  pricePerNight: number;
  availableRooms: number;
  amenities: string;
}

function AddEditHotel({ hotel }: { hotel: Hotel | null }) {
  const [formData, setFormData] = useState<Hotel>({
    hotelName: "",
    location: "",
    pricePerNight: 0,
    availableRooms: 0,
    amenities: "",
  });

  useEffect(() => {
    if (hotel) {
      setFormData(hotel);
    } else {
      setFormData({
        hotelName: "",
        location: "",
        pricePerNight: 0,
        availableRooms: 0,
        amenities: "",
      });
    }
  }, [hotel]);

  const handleChange = (
    e: React.ChangeEvent<HTMLInputElement | HTMLTextAreaElement>
  ) => {
    const { name, value } = e.target;
    setFormData((prev) => ({ ...prev, [name]: value }));
  };

  const handleSubmit = async (e: React.FormEvent) => {
    e.preventDefault();
    if (hotel) {
      await edithotel(
        hotel.id,
        formData.hotelName,
        formData.location,
        formData.pricePerNight,
        formData.availableRooms,
        formData.amenities
      );
      return;
    }
    await addhotel(
      formData.hotelName,
      formData.location,
      formData.pricePerNight,
      formData.availableRooms,
      formData.amenities
    );
    if (!hotel) {
      setFormData({
        hotelName: "",
        location: "",
        pricePerNight: 0,
        availableRooms: 0,
        amenities: "",
      });
    }
  };

  return (
    <form onSubmit={handleSubmit} className="space-y-4">
      <h3 className="text-lg font-semibold mb-2">
        {hotel ? "Edit Hotel" : "Add New Hotel"}
      </h3>
      <div>
        <Label htmlFor="hotelName">Hotel Name</Label>
        <Input
          id="hotelName"
          name="hotelName"
          value={formData.hotelName}
          onChange={handleChange}
          required
        />
      </div>
      <div>
        <Label htmlFor="location">Location</Label>
        <Input
          id="location"
          name="location"
          value={formData.location}
          onChange={handleChange}
          required
        />
      </div>
      <div>
        <Label htmlFor="pricePerNight">Price Per Night</Label>
        <Input
          id="pricePerNight"
          name="pricePerNight"
          type="number"
          value={formData.pricePerNight}
          onChange={handleChange}
          required
        />
      </div>
      <div>
        <Label htmlFor="availableRooms">Available Rooms</Label>
        <Input
          id="availableRooms"
          name="availableRooms"
          type="number"
          value={formData.availableRooms}
          onChange={handleChange}
          required
        />
      </div>
      <div>
        <Label htmlFor="amenities">Amenities</Label>
        <Textarea
          id="amenities"
          name="amenities"
          value={formData.amenities}
          onChange={handleChange}
          required
        />
      </div>
      <Button type="submit">{hotel ? "Update Hotel" : "Add Hotel"}</Button>
    </form>
  );
}

interface Flight {
  id?: string;
  flightName: string;
  from: string;
  to: string;
  departureTime: string;
  arrivalTime: string;
  price: number;
  availableSeats: number;
}

function AddEditFlight({ flight }: { flight: Flight | null }) {
  const [formData, setFormData] = useState<Flight>({
    flightName: "",
    from: "",
    to: "",
    departureTime: "",
    arrivalTime: "",
    price: 0,
    availableSeats: 0,
  });

  useEffect(() => {
    if (flight) {
      setFormData(flight);
    } else {
      setFormData({
        flightName: "",
        from: "",
        to: "",
        departureTime: "",
        arrivalTime: "",
        price: 0,
        availableSeats: 0,
      });
    }
  }, [flight]);

  const handleChange = (e: React.ChangeEvent<HTMLInputElement>) => {
    const { name, value } = e.target;
    setFormData((prev) => ({ ...prev, [name]: value }));
  };

  const handleSubmit = async (e: React.FormEvent) => {
    e.preventDefault();
    // Here you would typically send this data to your backend
    console.log("Submitting flight data:", formData);
    if (flight) {
      await editflight(
        flight?.id,
        formData.flightName,
        formData.from,
        formData.to,
        formData.departureTime,
        formData.arrivalTime,
        formData.price,
        formData.availableSeats
      );
      return;
    }
    await addflight(
      formData.flightName,
      formData.from,
      formData.to,
      formData.departureTime,
      formData.arrivalTime,
      formData.price,
      formData.availableSeats
    );
    if (!flight) {
      setFormData({
        flightName: "",
        from: "",
        to: "",
        departureTime: "",
        arrivalTime: "",
        price: 0,
        availableSeats: 0,
      });
    }
  };

  return (
    <form onSubmit={handleSubmit} className="space-y-4">
      <h3 className="text-lg font-semibold mb-2">
        {flight ? "Edit Flight" : "Add New Flight"}
      </h3>
      <div>
        <Label htmlFor="flightName">Flight Name</Label>
        <Input
          id="flightName"
          name="flightName"
          value={formData.flightName}
          onChange={handleChange}
          required
        />
      </div>
      <div>
        <Label htmlFor="from">From</Label>
        <Input
          id="from"
          name="from"
          value={formData.from}
          onChange={handleChange}
          required
        />
      </div>
      <div>
        <Label htmlFor="to">To</Label>
        <Input
          id="to"
          name="to"
          value={formData.to}
          onChange={handleChange}
          required
        />
      </div>
      <div>
        <Label htmlFor="departureTime">Departure Time</Label>
        <Input
          id="departureTime"
          name="departureTime"
          type="datetime-local"
          value={formData.departureTime}
          onChange={handleChange}
          required
        />
      </div>
      <div>
        <Label htmlFor="arrivalTime">Arrival Time</Label>
        <Input
          id="arrivalTime"
          name="arrivalTime"
          type="datetime-local"
          value={formData.arrivalTime}
          onChange={handleChange}
          required
        />
      </div>
      <div>
        <Label htmlFor="price">Price</Label>
        <Input
          id="price"
          name="price"
          type="number"
          value={formData.price}
          onChange={handleChange}
          required
        />
      </div>
      <div>
        <Label htmlFor="availableSeats">Available Seats</Label>
        <Input
          id="availableSeats"
          name="availableSeats"
          type="number"
          value={formData.availableSeats}
          onChange={handleChange}
          required
        />
      </div>
      <Button type="submit">{flight ? "Update Flight" : "Add Flight"}</Button>
    </form>
  );
}

function AdminRefundManagement() {
  const currentUser = useSelector((state: any) => state.user?.user);
  const [refunds, setRefunds] = useState<any[]>([]);
  const [loading, setLoading] = useState(false);
  const [statusFilter, setStatusFilter] = useState("ALL");
  const [selectedRefund, setSelectedRefund] = useState<any>(null);
  const [newStatus, setNewStatus] = useState("");
  const [adminNote, setAdminNote] = useState("");
  const [updating, setUpdating] = useState(false);
  const [errorMsg, setErrorMsg] = useState("");
  const [successMsg, setSuccessMsg] = useState("");

  const fetchRefunds = async () => {
    if (!currentUser?.id) return;
    try {
      setLoading(true);
      setErrorMsg("");
      const data = await getadminrefunds(currentUser.id);
      setRefunds(data || []);
    } catch (err: any) {
      setErrorMsg(err.response?.data?.message || err.message || "Failed to load refund requests.");
    } finally {
      setLoading(false);
    }
  };

  useEffect(() => {
    fetchRefunds();
  }, [currentUser]);

  const handleUpdateStatus = async (e: React.FormEvent) => {
    e.preventDefault();
    if (!selectedRefund || !newStatus || !currentUser?.id) return;
    try {
      setUpdating(true);
      setErrorMsg("");
      setSuccessMsg("");
      await updateadminrefundstatus(currentUser.id, selectedRefund.refundId, newStatus, adminNote);
      setSuccessMsg(`Refund ${selectedRefund.refundId} updated to ${newStatus}`);
      setSelectedRefund(null);
      setNewStatus("");
      setAdminNote("");
      await fetchRefunds();
    } catch (err: any) {
      setErrorMsg(err.response?.data?.message || err.message || "Failed to update refund status.");
    } finally {
      setUpdating(false);
    }
  };

  const filteredRefunds = statusFilter === "ALL"
    ? refunds
    : refunds.filter((r) => r.refundStatus === statusFilter);

  const getStatusBadge = (status: string) => {
    switch (status) {
      case "COMPLETED":
        return <span className="bg-green-100 text-green-800 text-xs px-2.5 py-1 rounded font-semibold">COMPLETED</span>;
      case "PROCESSED":
        return <span className="bg-blue-100 text-blue-800 text-xs px-2.5 py-1 rounded font-semibold">PROCESSED</span>;
      case "REQUIRES_REVIEW":
        return <span className="bg-purple-100 text-purple-800 text-xs px-2.5 py-1 rounded font-semibold">REQUIRES REVIEW</span>;
      case "FAILED":
        return <span className="bg-red-100 text-red-800 text-xs px-2.5 py-1 rounded font-semibold">FAILED</span>;
      case "PENDING":
      default:
        return <span className="bg-amber-100 text-amber-800 text-xs px-2.5 py-1 rounded font-semibold">PENDING</span>;
    }
  };

  return (
    <div className="space-y-4">
      <div className="flex flex-wrap items-center justify-between gap-4">
        <div className="flex items-center space-x-2">
          <Label htmlFor="statusFilter">Filter Status:</Label>
          <select
            id="statusFilter"
            value={statusFilter}
            onChange={(e) => setStatusFilter(e.target.value)}
            className="border rounded-md px-3 py-1.5 text-sm bg-white"
          >
            <option value="ALL">All Statuses ({refunds.length})</option>
            <option value="PENDING">PENDING</option>
            <option value="PROCESSED">PROCESSED</option>
            <option value="COMPLETED">COMPLETED</option>
            <option value="REQUIRES_REVIEW">REQUIRES_REVIEW</option>
            <option value="FAILED">FAILED</option>
          </select>
        </div>
        <Button onClick={fetchRefunds} variant="outline" size="sm">
          {loading ? "Refreshing..." : "Refresh Refunds"}
        </Button>
      </div>

      {errorMsg && (
        <div className="p-3 bg-red-50 border border-red-200 text-red-700 text-sm rounded-md">
          {errorMsg}
        </div>
      )}
      {successMsg && (
        <div className="p-3 bg-green-50 border border-green-200 text-green-700 text-sm rounded-md">
          {successMsg}
        </div>
      )}

      {loading ? (
        <div className="py-8 text-center text-gray-500">Loading refund records...</div>
      ) : filteredRefunds.length === 0 ? (
        <div className="py-8 text-center text-gray-500 border rounded-md">
          No refund requests found.
        </div>
      ) : (
        <div className="border rounded-md overflow-x-auto">
          <Table>
            <TableHeader>
              <TableRow>
                <TableHead>Refund ID</TableHead>
                <TableHead>User</TableHead>
                <TableHead>Type</TableHead>
                <TableHead>Original Amount</TableHead>
                <TableHead>Refund Amount</TableHead>
                <TableHead>Reason</TableHead>
                <TableHead>Status</TableHead>
                <TableHead>Action</TableHead>
              </TableRow>
            </TableHeader>
            <TableBody>
              {filteredRefunds.map((r, i) => (
                <TableRow key={i}>
                  <TableCell className="font-mono text-xs font-semibold text-blue-700">
                    {r.refundId || "N/A"}
                  </TableCell>
                  <TableCell>
                    <div className="text-xs">
                      <p className="font-medium text-gray-900">{r.userName}</p>
                      <p className="text-gray-500">{r.userEmail}</p>
                    </div>
                  </TableCell>
                  <TableCell>
                    <span className="text-xs font-semibold uppercase">{r.bookingType}</span>
                  </TableCell>
                  <TableCell className="text-xs">
                    ₹ {Number(r.originalAmount || 0).toLocaleString("en-IN")}
                  </TableCell>
                  <TableCell className="text-xs font-bold text-green-700">
                    ₹ {Number(r.refundAmount || 0).toLocaleString("en-IN")} ({r.refundPercentage}%)
                  </TableCell>
                  <TableCell className="text-xs max-w-xs truncate" title={r.cancellationReason}>
                    {r.cancellationReason}
                  </TableCell>
                  <TableCell>{getStatusBadge(r.refundStatus)}</TableCell>
                  <TableCell>
                    <Button
                      size="sm"
                      variant="outline"
                      onClick={() => {
                        setSelectedRefund(r);
                        setNewStatus(r.refundStatus || "PROCESSED");
                        setAdminNote("");
                      }}
                      className="text-xs"
                    >
                      Update Status
                    </Button>
                  </TableCell>
                </TableRow>
              ))}
            </TableBody>
          </Table>
        </div>
      )}

      {/* Admin Status Update Modal */}
      {selectedRefund && (
        <div className="fixed inset-0 z-50 flex items-center justify-center bg-black bg-opacity-50 p-4">
          <div className="bg-white rounded-xl shadow-2xl max-w-md w-full p-6 space-y-4">
            <h3 className="text-lg font-bold text-gray-900">
              Update Refund Status: {selectedRefund.refundId}
            </h3>
            <p className="text-xs text-gray-500">
              User: {selectedRefund.userName} ({selectedRefund.userEmail}) | Amount: ₹ {selectedRefund.refundAmount}
            </p>

            <form onSubmit={handleUpdateStatus} className="space-y-4">
              <div>
                <Label htmlFor="newStatus">New Status</Label>
                <select
                  id="newStatus"
                  value={newStatus}
                  onChange={(e) => setNewStatus(e.target.value)}
                  className="w-full border rounded-md px-3 py-2 text-sm bg-white mt-1"
                  required
                >
                  <option value="PENDING">PENDING</option>
                  <option value="PROCESSED">PROCESSED (Approved / Processing)</option>
                  <option value="COMPLETED">COMPLETED (Confirmed)</option>
                  <option value="REQUIRES_REVIEW">REQUIRES_REVIEW (Manual Check)</option>
                  <option value="FAILED">FAILED (Rejected / Error)</option>
                </select>
              </div>

              <div>
                <Label htmlFor="adminNote">Administrative Note (Optional)</Label>
                <Textarea
                  id="adminNote"
                  value={adminNote}
                  onChange={(e) => setAdminNote(e.target.value)}
                  placeholder="e.g., Bank transaction simulated / verified"
                  rows={2}
                  className="mt-1 text-sm"
                />
              </div>

              <div className="flex justify-end space-x-2 pt-2 border-t">
                <Button
                  type="button"
                  variant="outline"
                  onClick={() => setSelectedRefund(null)}
                  disabled={updating}
                >
                  Cancel
                </Button>
                <Button type="submit" disabled={updating}>
                  {updating ? "Saving..." : "Save Status"}
                </Button>
              </div>
            </form>
          </div>
        </div>
      )}
    </div>
  );
}

function AdminReviewModeration() {
  const [reports, setReports] = useState<any[]>([]);
  const [loading, setLoading] = useState(false);
  const [statusFilter, setStatusFilter] = useState("PENDING");
  const [actionModal, setActionModal] = useState<{
    contentId: string;
    contentType: "REVIEW" | "REPLY";
    action: "APPROVE" | "HIDE" | "DELETE" | "DISMISS";
    targetTitle?: string;
  } | null>(null);
  const [actionNotes, setActionNotes] = useState("");
  const [submitting, setSubmitting] = useState(false);
  const [message, setMessage] = useState<{ type: "success" | "error"; text: string } | null>(null);

  const loadReports = async () => {
    setLoading(true);
    try {
      const data = await fetchAdminReportedReviews(statusFilter === "ALL" ? "" : statusFilter);
      setReports(data || []);
    } catch (err: any) {
      console.error("Error loading moderation reports", err);
    } finally {
      setLoading(false);
    }
  };

  useEffect(() => {
    loadReports();
  }, [statusFilter]);

  const handleExecuteAction = async () => {
    if (!actionModal) return;
    setSubmitting(true);
    setMessage(null);
    try {
      if (actionModal.contentType === "REVIEW") {
        await moderateReview(actionModal.contentId, actionModal.action, actionNotes);
      } else {
        await moderateReviewReply(actionModal.contentId, actionModal.action, actionNotes);
      }
      setMessage({ type: "success", text: `Action "${actionModal.action}" executed successfully.` });
      setActionModal(null);
      setActionNotes("");
      loadReports();
    } catch (err: any) {
      setMessage({
        type: "error",
        text: err?.response?.data?.message || err?.message || "Failed to execute moderation action.",
      });
    } finally {
      setSubmitting(false);
    }
  };

  return (
    <div className="space-y-6">
      {/* Top Filter Bar */}
      <div className="flex flex-col sm:flex-row sm:items-center justify-between gap-4 p-4 bg-gray-50 rounded-xl border border-gray-100">
        <div className="flex items-center space-x-2">
          <ShieldAlert className="w-5 h-5 text-red-600" />
          <span className="font-bold text-gray-800 text-sm">Reported Content Feed</span>
          <span className="text-xs bg-red-100 text-red-700 px-2 py-0.5 rounded-full font-semibold">
            {reports.length}
          </span>
        </div>

        <div className="flex items-center space-x-2">
          <span className="text-xs font-semibold text-gray-600">Status:</span>
          {["PENDING", "RESOLVED", "DISMISSED", "ALL"].map((st) => (
            <button
              key={st}
              onClick={() => setStatusFilter(st)}
              className={`px-3 py-1 rounded-lg text-xs font-semibold transition ${
                statusFilter === st
                  ? "bg-blue-600 text-white"
                  : "bg-white text-gray-600 border border-gray-200 hover:bg-gray-100"
              }`}
            >
              {st}
            </button>
          ))}
        </div>
      </div>

      {message && (
        <div
          className={`p-3 rounded-lg text-xs font-semibold ${
            message.type === "success"
              ? "bg-green-50 text-green-700 border border-green-200"
              : "bg-red-50 text-red-700 border border-red-200"
          }`}
        >
          {message.text}
        </div>
      )}

      {/* Reports Table */}
      {loading ? (
        <div className="py-12 text-center text-gray-400 text-sm">Loading reported content...</div>
      ) : reports.length === 0 ? (
        <div className="py-12 text-center text-gray-400 text-sm bg-gray-50 rounded-xl border border-dashed border-gray-200">
          No reports found for status: {statusFilter}
        </div>
      ) : (
        <div className="space-y-4">
          {reports.map((item, idx) => {
            const rep = item.report;
            const content = item.content;
            const isReview = rep.contentType === "REVIEW";

            return (
              <div
                key={rep.id || idx}
                className="p-5 bg-white rounded-xl border border-gray-200 shadow-sm space-y-3"
              >
                <div className="flex flex-col sm:flex-row sm:items-center justify-between pb-3 border-b border-gray-100 gap-2">
                  <div className="flex items-center space-x-3 text-xs">
                    <span
                      className={`px-2.5 py-0.5 rounded-full font-bold ${
                        isReview ? "bg-purple-100 text-purple-700" : "bg-cyan-100 text-cyan-700"
                      }`}
                    >
                      {rep.contentType}
                    </span>
                    <span className="font-semibold text-red-600">
                      Reason: {rep.reason}
                    </span>
                    <span className="text-gray-400">·</span>
                    <span className="text-gray-500">
                      Reported by: {rep.reporterEmail || rep.reporterUserId}
                    </span>
                    <span className="text-gray-400">·</span>
                    <span className="text-gray-400">
                      {rep.createdAt ? new Date(rep.createdAt).toLocaleString() : ""}
                    </span>
                  </div>

                  <span
                    className={`text-xs px-2 py-0.5 rounded font-semibold self-start sm:self-auto ${
                      rep.status === "PENDING"
                        ? "bg-amber-100 text-amber-800"
                        : rep.status === "RESOLVED"
                        ? "bg-green-100 text-green-800"
                        : "bg-gray-100 text-gray-800"
                    }`}
                  >
                    {rep.status}
                  </span>
                </div>

                {/* Details provided by reporter */}
                {rep.details && (
                  <div className="bg-red-50/60 p-2.5 rounded-lg text-xs text-red-800 border border-red-100">
                    <span className="font-bold">Reporter Note: </span>
                    {rep.details}
                  </div>
                )}

                {/* The reported content */}
                {content ? (
                  <div className="bg-gray-50 p-4 rounded-xl text-xs space-y-2 border border-gray-100">
                    <div className="flex items-center justify-between text-gray-600">
                      <div className="flex items-center space-x-2">
                        <span className="font-bold text-gray-900">
                          {content.userFullName || content.userEmail || "User"}
                        </span>
                        {isReview && content.rating && (
                          <span className="flex items-center space-x-1 text-yellow-500 font-semibold">
                            <span>{content.rating}</span>
                            <Star className="w-3 h-3 fill-current" />
                          </span>
                        )}
                        {content.targetName && (
                          <span className="text-gray-500">for {content.targetName}</span>
                        )}
                      </div>
                      <span className="text-gray-400">
                        Status: <strong className="text-gray-700">{content.status}</strong>
                      </span>
                    </div>

                    {isReview && content.title && (
                      <div className="font-bold text-gray-900">{content.title}</div>
                    )}
                    <p className="text-gray-800 whitespace-pre-line">
                      {isReview ? content.comment : content.replyText}
                    </p>

                    {/* Photos if any */}
                    {isReview && content.photos && content.photos.length > 0 && (
                      <div className="flex flex-wrap gap-2 pt-2">
                        {content.photos.map((ph: string, pIdx: number) => {
                          const fullUrl = ph.startsWith("http")
                            ? ph
                            : `${process.env.NEXT_PUBLIC_BACKEND_URL || "http://localhost:8080"}${ph}`;
                          return (
                            // eslint-disable-next-line @next/next/no-img-element
                            <img
                              key={pIdx}
                              src={fullUrl}
                              alt="Review image"
                              className="w-16 h-16 object-cover rounded-lg border border-gray-200"
                            />
                          );
                        })}
                      </div>
                    )}
                  </div>
                ) : (
                  <div className="text-xs text-gray-400 italic">
                    Reported content has been permanently deleted or is unavailable.
                  </div>
                )}

                {/* Moderation Action Buttons */}
                {rep.status === "PENDING" && content && (
                  <div className="flex flex-wrap items-center justify-end gap-2 pt-2 text-xs">
                    <button
                      onClick={() =>
                        setActionModal({
                          contentId: rep.contentId,
                          contentType: rep.contentType,
                          action: "APPROVE",
                          targetTitle: content.title || "Content",
                        })
                      }
                      className="px-3 py-1.5 bg-green-600 hover:bg-green-700 text-white rounded-lg font-semibold transition flex items-center space-x-1"
                    >
                      <CheckCircle className="w-3.5 h-3.5" />
                      <span>Approve (Keep)</span>
                    </button>

                    <button
                      onClick={() =>
                        setActionModal({
                          contentId: rep.contentId,
                          contentType: rep.contentType,
                          action: "HIDE",
                          targetTitle: content.title || "Content",
                        })
                      }
                      className="px-3 py-1.5 bg-amber-600 hover:bg-amber-700 text-white rounded-lg font-semibold transition flex items-center space-x-1"
                    >
                      <EyeOff className="w-3.5 h-3.5" />
                      <span>Hide Content</span>
                    </button>

                    <button
                      onClick={() =>
                        setActionModal({
                          contentId: rep.contentId,
                          contentType: rep.contentType,
                          action: "DELETE",
                          targetTitle: content.title || "Content",
                        })
                      }
                      className="px-3 py-1.5 bg-red-600 hover:bg-red-700 text-white rounded-lg font-semibold transition flex items-center space-x-1"
                    >
                      <Trash2 className="w-3.5 h-3.5" />
                      <span>Delete Content</span>
                    </button>

                    <button
                      onClick={() =>
                        setActionModal({
                          contentId: rep.contentId,
                          contentType: rep.contentType,
                          action: "DISMISS",
                          targetTitle: content.title || "Content",
                        })
                      }
                      className="px-3 py-1.5 bg-gray-500 hover:bg-gray-600 text-white rounded-lg font-semibold transition flex items-center space-x-1"
                    >
                      <XCircle className="w-3.5 h-3.5" />
                      <span>Dismiss Report</span>
                    </button>
                  </div>
                )}
              </div>
            );
          })}
        </div>
      )}

      {/* Moderation Action Modal */}
      {actionModal && (
        <div className="fixed inset-0 z-50 flex items-center justify-center bg-black/60 backdrop-blur-sm p-4">
          <div className="bg-white rounded-2xl max-w-md w-full p-6 shadow-2xl space-y-4">
            <h3 className="text-lg font-bold text-gray-900">
              Confirm Moderation: {actionModal.action}
            </h3>
            <p className="text-xs text-gray-600">
              Are you sure you want to execute <strong>{actionModal.action}</strong> on this {actionModal.contentType.toLowerCase()}?
            </p>

            <div>
              <label className="block text-xs font-semibold text-gray-700 mb-1">
                Admin Notes (optional)
              </label>
              <textarea
                value={actionNotes}
                onChange={(e) => setActionNotes(e.target.value)}
                placeholder="Audit explanation for this moderation action..."
                rows={3}
                className="w-full px-3 py-2 border border-gray-300 rounded-lg text-xs focus:ring-2 focus:ring-blue-500 focus:outline-none"
              />
            </div>

            <div className="flex items-center justify-end space-x-3 pt-2">
              <button
                type="button"
                onClick={() => setActionModal(null)}
                disabled={submitting}
                className="px-4 py-2 text-xs font-semibold text-gray-600 hover:text-gray-800 transition"
              >
                Cancel
              </button>
              <button
                type="button"
                onClick={handleExecuteAction}
                disabled={submitting}
                className="px-5 py-2 text-xs font-semibold text-white bg-blue-600 hover:bg-blue-700 rounded-lg transition disabled:opacity-50"
              >
                {submitting ? "Executing..." : "Confirm Action"}
              </button>
            </div>
          </div>
        </div>
      )}
    </div>
  );
}

export default function AdminDashboard() {
  const [activeTab, setActiveTab] = useState("flights");
  const [selectedFlight, setSelectedFlight] = useState(null);
  const [selectedHotel, setSelectedHotel] = useState(null);

  return (
    <div className="container mx-auto p-4 bg-white max-w-full">
      <h1 className="text-3xl font-bold mb-6 ">Admin Dashboard</h1>
      <Tabs value={activeTab} onValueChange={setActiveTab}>
        <TabsList className="grid w-full grid-cols-5 text-black">
          <TabsTrigger value="flights">Flights</TabsTrigger>
          <TabsTrigger value="hotels">Hotels</TabsTrigger>
          <TabsTrigger value="users">Users</TabsTrigger>
          <TabsTrigger value="refunds">Refunds</TabsTrigger>
          <TabsTrigger value="reviews">Review Moderation</TabsTrigger>
        </TabsList>
        <TabsContent value="flights">
          <Card>
            <CardHeader>
              <CardTitle>Manage Flights</CardTitle>
              <CardDescription>
                Add, edit, or remove flights from the system.
              </CardDescription>
            </CardHeader>
            <CardContent>
              <div className="grid grid-cols-2 gap-4">
                <FlightList onSelect={setSelectedFlight} />
                <AddEditFlight flight={selectedFlight} />
              </div>
            </CardContent>
          </Card>
        </TabsContent>
        <TabsContent value="hotels">
          <Card>
            <CardHeader>
              <CardTitle>Manage Hotels</CardTitle>
              <CardDescription>
                Add, edit, or remove hotels from the system.
              </CardDescription>
            </CardHeader>
            <CardContent>
              <div className="grid grid-cols-2 gap-4">
                <HotelList onSelect={setSelectedHotel} />
                <AddEditHotel hotel={selectedHotel} />
              </div>
            </CardContent>
          </Card>
        </TabsContent>
        <TabsContent value="users">
          <Card>
            <CardHeader>
              <CardTitle>User Management</CardTitle>
              <CardDescription>Search for users by email.</CardDescription>
            </CardHeader>
            <CardContent>
              <UserSearch />
            </CardContent>
          </Card>
        </TabsContent>
        <TabsContent value="refunds">
          <Card>
            <CardHeader>
              <CardTitle>Refund & Cancellation Management</CardTitle>
              <CardDescription>
                Review booking cancellations, inspect refund policy calculations, and update status.
              </CardDescription>
            </CardHeader>
            <CardContent>
              <AdminRefundManagement />
            </CardContent>
          </Card>
        </TabsContent>
        <TabsContent value="reviews">
          <Card>
            <CardHeader>
              <CardTitle>Review & Rating Moderation</CardTitle>
              <CardDescription>
                Inspect reported reviews and replies, audit content violations, and execute moderation actions.
              </CardDescription>
            </CardHeader>
            <CardContent>
              <AdminReviewModeration />
            </CardContent>
          </Card>
        </TabsContent>
      </Tabs>
    </div>
  );
}
