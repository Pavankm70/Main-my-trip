import React, { useState, useEffect } from "react";
import { X, AlertTriangle, CheckCircle, Clock, ShieldAlert } from "lucide-react";
import { previewcancellation, cancelbooking, getuserbyemail } from "@/api";
import { useDispatch } from "react-redux";
import { setUser } from "@/store";

interface CancellationDialogProps {
  isOpen: boolean;
  onClose: () => void;
  booking: any;
  user: any;
  onSuccess?: () => void;
}

const PREDEFINED_REASONS = [
  "Change in travel plans",
  "Found a better alternative",
  "Flight or hotel schedule change",
  "Personal reasons",
  "Medical emergency",
  "Duplicate booking",
  "Incorrect booking details",
  "Other",
];

export default function CancellationDialog({
  isOpen,
  onClose,
  booking,
  user,
  onSuccess,
}: CancellationDialogProps) {
  const dispatch = useDispatch();
  const [reason, setReason] = useState("");
  const [note, setNote] = useState("");
  const [loading, setLoading] = useState(false);
  const [previewLoading, setPreviewLoading] = useState(false);
  const [previewError, setPreviewError] = useState("");
  const [submitError, setSubmitError] = useState("");
  const [refundPreview, setRefundPreview] = useState<any>(null);

  const bookingIdentifier = booking?.id || booking?.bookingId;
  const resolvedUserId = user?.id || user?._id;

  useEffect(() => {
    if (isOpen && booking && resolvedUserId) {
      setReason("");
      setNote("");
      setSubmitError("");
      setPreviewError("");
      fetchPreview();
    }
  }, [isOpen, booking, resolvedUserId]);

  const fetchPreview = async () => {
    try {
      setPreviewLoading(true);
      setPreviewError("");
      const preview = await previewcancellation(resolvedUserId, bookingIdentifier);
      setRefundPreview(preview);
    } catch (err: any) {
      if (err.response?.status === 401) {
        setPreviewError("Your session has expired or requires authentication. Please log out and log in again.");
      } else {
        const msg = err.response?.data?.message || err.message || "Failed to calculate refund preview.";
        setPreviewError(msg);
      }
    } finally {
      setPreviewLoading(false);
    }
  };

  const handleConfirmCancellation = async () => {
    if (!reason) {
      setSubmitError("Please select a cancellation reason.");
      return;
    }

    try {
      setLoading(true);
      setSubmitError("");
      await cancelbooking(resolvedUserId, bookingIdentifier, reason, note);
      
      // Refresh user profile in Redux store while preserving active session token
      if (user?.email) {
        const updatedUser = await getuserbyemail(user.email);
        if (updatedUser) {
          if (!updatedUser.token && user?.token) {
            updatedUser.token = user.token;
          }
          dispatch(setUser(updatedUser));
        }
      }

      if (onSuccess) {
        onSuccess();
      }
      onClose();
    } catch (err: any) {
      if (err.response?.status === 401) {
        setSubmitError("Authentication required or session expired. Please log in again.");
      } else {
        const msg = err.response?.data?.message || err.message || "Cancellation failed. Please try again.";
        setSubmitError(msg);
      }
    } finally {
      setLoading(false);
    }
  };

  if (!isOpen || !booking) return null;

  return (
    <div className="fixed inset-0 z-50 flex items-center justify-center bg-black bg-opacity-50 p-4">
      <div className="bg-white rounded-2xl shadow-2xl max-w-lg w-full overflow-hidden animate-in fade-in zoom-in-95 duration-200">
        {/* Header */}
        <div className="bg-red-50 p-5 border-b border-red-100 flex items-center justify-between">
          <div className="flex items-center space-x-2 text-red-700">
            <AlertTriangle className="w-6 h-6 text-red-600" />
            <h3 className="text-xl font-bold">Cancel {booking.type} Booking</h3>
          </div>
          <button
            onClick={onClose}
            className="text-gray-400 hover:text-gray-600 rounded-lg p-1 transition-colors"
          >
            <X className="w-5 h-5" />
          </button>
        </div>

        <div className="p-6 space-y-5 max-h-[80vh] overflow-y-auto">
          {/* Booking Summary */}
          <div className="bg-gray-50 rounded-xl p-4 border border-gray-200 text-sm space-y-1">
            <div className="flex justify-between">
              <span className="text-gray-500">Booking Reference:</span>
              <span className="font-semibold text-gray-800">{bookingIdentifier}</span>
            </div>
            <div className="flex justify-between">
              <span className="text-gray-500">Booking Type:</span>
              <span className="font-medium text-gray-800">{booking.type}</span>
            </div>
            <div className="flex justify-between">
              <span className="text-gray-500">Quantity:</span>
              <span className="font-medium text-gray-800">
                {booking.quantity} {booking.type === "Flight" ? "Seats" : "Rooms"}
              </span>
            </div>
            <div className="flex justify-between border-t pt-2 mt-2 font-semibold">
              <span className="text-gray-700">Original Total Paid:</span>
              <span className="text-gray-900">₹ {(booking.originalAmount || booking.totalPrice || 0).toLocaleString("en-IN")}</span>
            </div>
          </div>

          {/* Refund Calculation Preview Card */}
          <div className="border rounded-xl p-4 bg-blue-50 border-blue-200 space-y-3">
            <div className="flex items-center justify-between">
              <h4 className="font-semibold text-blue-900 flex items-center space-x-1">
                <Clock className="w-4 h-4 text-blue-600" />
                <span>Refund Policy Calculation Preview</span>
              </h4>
              {previewLoading && <span className="text-xs text-blue-600 animate-pulse">Calculating...</span>}
            </div>

            {previewError ? (
              <div className="p-3 bg-red-100 border border-red-200 rounded-lg text-xs text-red-700">
                {previewError}
              </div>
            ) : refundPreview ? (
              <div className="space-y-2 text-sm">
                <div className="flex justify-between text-gray-700">
                  <span>Policy Applied:</span>
                  <span className="font-medium text-blue-800">{refundPreview.policyId}</span>
                </div>
                <div className="flex justify-between text-gray-700">
                  <span>Refund Percentage:</span>
                  <span className="font-bold text-green-700">{refundPreview.refundPercentage}%</span>
                </div>
                <div className="flex justify-between text-gray-700">
                  <span>Estimated Refund Amount:</span>
                  <span className="font-bold text-green-800 text-base">
                    ₹ {refundPreview.refundAmount.toLocaleString("en-IN")}
                  </span>
                </div>
                <div className="flex justify-between text-gray-700">
                  <span>Non-Refundable Amount:</span>
                  <span className="font-medium text-red-700">
                    ₹ {refundPreview.nonRefundableAmount.toLocaleString("en-IN")}
                  </span>
                </div>
                <div className="text-xs text-blue-700 bg-blue-100 p-2 rounded-lg">
                  ℹ️ {refundPreview.policyDescription}
                </div>
                <div className="text-xs text-gray-500">
                  Expected Timeline: {refundPreview.expectedTimeline}
                </div>
              </div>
            ) : null}
          </div>

          {/* Reason Selection */}
          <div className="space-y-2">
            <label className="block text-sm font-semibold text-gray-700">
              Reason for Cancellation <span className="text-red-500">*</span>
            </label>
            <select
              value={reason}
              onChange={(e) => setReason(e.target.value)}
              className="w-full px-3 py-2.5 border border-gray-300 rounded-lg focus:ring-2 focus:ring-red-500 focus:border-red-500 text-sm bg-white"
            >
              <option value="">-- Select a reason --</option>
              {PREDEFINED_REASONS.map((r) => (
                <option key={r} value={r}>
                  {r}
                </option>
              ))}
            </select>
          </div>

          {/* Optional Note for 'Other' or extra details */}
          {reason === "Other" && (
            <div className="space-y-1">
              <label className="block text-sm font-medium text-gray-700">
                Additional Note / Explanation (Optional)
              </label>
              <textarea
                value={note}
                onChange={(e) => setNote(e.target.value)}
                placeholder="Please describe why you are cancelling..."
                rows={3}
                className="w-full px-3 py-2 border border-gray-300 rounded-lg focus:ring-2 focus:ring-red-500 focus:border-red-500 text-sm"
              />
            </div>
          )}

          {/* Error Message */}
          {submitError && (
            <div className="p-3 bg-red-50 border border-red-200 rounded-lg text-sm text-red-700 flex items-start space-x-2">
              <ShieldAlert className="w-5 h-5 flex-shrink-0 text-red-600 mt-0.5" />
              <span>{submitError}</span>
            </div>
          )}

          <div className="text-xs text-gray-500 bg-gray-50 p-3 rounded-lg border border-gray-200">
            ⚠️ <strong>Inventory & Policy Notice:</strong> Once confirmed, this booking will be permanently cancelled, seats/rooms will be released back to public inventory, and a refund request will be initiated.
          </div>
        </div>

        {/* Footer Actions */}
        <div className="p-5 bg-gray-50 border-t border-gray-200 flex space-x-3 justify-end">
          <button
            onClick={onClose}
            disabled={loading}
            className="px-5 py-2.5 text-sm font-medium text-gray-700 bg-white border border-gray-300 rounded-lg hover:bg-gray-100 transition-colors"
          >
            Keep Booking
          </button>
          <button
            onClick={handleConfirmCancellation}
            disabled={loading || !reason}
            className={`px-5 py-2.5 text-sm font-semibold text-white rounded-lg transition-colors flex items-center space-x-2 ${
              loading || !reason
                ? "bg-red-300 cursor-not-allowed"
                : "bg-red-600 hover:bg-red-700"
            }`}
          >
            {loading ? (
              <span>Processing...</span>
            ) : (
              <>
                <CheckCircle className="w-4 h-4" />
                <span>Confirm Cancellation</span>
              </>
            )}
          </button>
        </div>
      </div>
    </div>
  );
}

