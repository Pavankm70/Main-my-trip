import React from "react";
import { CheckCircle2, Clock, AlertCircle, XCircle, ArrowRight, RefreshCw, FileText } from "lucide-react";

interface RefundTrackerProps {
  booking: any;
}

export default function RefundTracker({ booking }: RefundTrackerProps) {
  if (!booking || booking.bookingStatus !== "CANCELLED") {
    return null;
  }

  const status = booking.refundStatus || "PENDING";

  const getStatusBadge = () => {
    switch (status) {
      case "COMPLETED":
        return <span className="bg-green-100 text-green-800 text-xs px-2.5 py-1 rounded-full font-semibold border border-green-200 flex items-center gap-1"><CheckCircle2 className="w-3.5 h-3.5" /> COMPLETED</span>;
      case "PROCESSED":
        return <span className="bg-blue-100 text-blue-800 text-xs px-2.5 py-1 rounded-full font-semibold border border-blue-200 flex items-center gap-1"><RefreshCw className="w-3.5 h-3.5" /> PROCESSED</span>;
      case "REQUIRES_REVIEW":
        return <span className="bg-purple-100 text-purple-800 text-xs px-2.5 py-1 rounded-full font-semibold border border-purple-200 flex items-center gap-1"><AlertCircle className="w-3.5 h-3.5" /> REQUIRES REVIEW</span>;
      case "FAILED":
        return <span className="bg-red-100 text-red-800 text-xs px-2.5 py-1 rounded-full font-semibold border border-red-200 flex items-center gap-1"><XCircle className="w-3.5 h-3.5" /> FAILED</span>;
      case "PENDING":
      default:
        return <span className="bg-amber-100 text-amber-800 text-xs px-2.5 py-1 rounded-full font-semibold border border-amber-200 flex items-center gap-1"><Clock className="w-3.5 h-3.5" /> PENDING</span>;
    }
  };

  const formatDate = (isoString?: string) => {
    if (!isoString) return "N/A";
    try {
      return new Date(isoString).toLocaleDateString("en-IN", {
        day: "numeric",
        month: "short",
        year: "numeric",
        hour: "2-digit",
        minute: "2-digit",
      });
    } catch {
      return isoString;
    }
  };

  // Timeline Step States
  const isStep1Done = true; // Cancellation requested
  const isStep2Done = status === "PROCESSED" || status === "COMPLETED";
  const isStep3Done = status === "COMPLETED";

  return (
    <div className="mt-4 border-t pt-4 bg-slate-50 p-4 rounded-xl border border-slate-200 text-sm space-y-4">
      {/* Tracker Header */}
      <div className="flex flex-wrap items-center justify-between gap-2 border-b pb-3">
        <div>
          <span className="text-xs font-bold text-gray-500 uppercase tracking-wider">Refund Tracker</span>
          <div className="font-semibold text-gray-800 flex items-center gap-2 mt-0.5">
            <span>ID: {booking.refundId || "REF-PROCESSING"}</span>
            {getStatusBadge()}
          </div>
        </div>
        <div className="text-right">
          <span className="text-xs text-gray-500">Refund Amount</span>
          <p className="text-lg font-bold text-green-700">
            ₹ {(booking.refundAmount || 0).toLocaleString("en-IN")}
          </p>
        </div>
      </div>

      {/* Progress Timeline */}
      {status === "REQUIRES_REVIEW" ? (
        <div className="p-3 bg-purple-50 border border-purple-200 rounded-lg text-purple-900 text-xs flex items-center gap-2">
          <AlertCircle className="w-4 h-4 flex-shrink-0 text-purple-600" />
          <span>
            <strong>Policy Exception:</strong> This cancellation occurred outside the standard 24-hour window. It is currently under manual administrative review.
          </span>
        </div>
      ) : status === "FAILED" ? (
        <div className="p-3 bg-red-50 border border-red-200 rounded-lg text-red-900 text-xs flex items-center gap-2">
          <XCircle className="w-4 h-4 flex-shrink-0 text-red-600" />
          <span>
            <strong>Refund Processing Failed:</strong> The refund attempt could not be completed. Please contact support.
          </span>
        </div>
      ) : (
        <div className="py-2">
          <div className="flex items-center justify-between relative">
            <div className="w-full absolute top-1/2 left-0 -translate-y-1/2 h-1 bg-gray-200 z-0">
              <div
                className={`h-full bg-green-500 transition-all duration-300 ${
                  isStep3Done ? "w-full" : isStep2Done ? "w-1/2" : "w-1/12"
                }`}
              />
            </div>

            {/* Step 1 */}
            <div className="relative z-10 flex flex-col items-center">
              <div className="w-7 h-7 rounded-full bg-green-500 text-white flex items-center justify-center text-xs font-bold shadow">
                ✓
              </div>
              <span className="text-xs font-medium text-gray-700 mt-1">Requested</span>
            </div>

            {/* Step 2 */}
            <div className="relative z-10 flex flex-col items-center">
              <div
                className={`w-7 h-7 rounded-full flex items-center justify-center text-xs font-bold shadow ${
                  isStep2Done
                    ? "bg-green-500 text-white"
                    : status === "PENDING"
                    ? "bg-amber-400 text-white animate-pulse"
                    : "bg-gray-200 text-gray-500"
                }`}
              >
                {isStep2Done ? "✓" : "2"}
              </div>
              <span className="text-xs font-medium text-gray-700 mt-1">Processing</span>
            </div>

            {/* Step 3 */}
            <div className="relative z-10 flex flex-col items-center">
              <div
                className={`w-7 h-7 rounded-full flex items-center justify-center text-xs font-bold shadow ${
                  isStep3Done ? "bg-green-600 text-white" : "bg-gray-200 text-gray-500"
                }`}
              >
                {isStep3Done ? "✓" : "3"}
              </div>
              <span className="text-xs font-medium text-gray-700 mt-1">Completed</span>
            </div>
          </div>
        </div>
      )}

      {/* Financial Breakdown Grid */}
      <div className="grid grid-cols-2 sm:grid-cols-4 gap-3 bg-white p-3 rounded-lg border border-gray-100 text-xs">
        <div>
          <span className="text-gray-500">Original Amount:</span>
          <p className="font-semibold text-gray-800">
            ₹ {(booking.originalAmount || booking.totalPrice || 0).toLocaleString("en-IN")}
          </p>
        </div>
        <div>
          <span className="text-gray-500">Refund Percentage:</span>
          <p className="font-semibold text-green-700">{booking.refundPercentage || 0}%</p>
        </div>
        <div>
          <span className="text-gray-500">Non-Refundable:</span>
          <p className="font-semibold text-red-600">
            ₹ {(booking.nonRefundableAmount || 0).toLocaleString("en-IN")}
          </p>
        </div>
        <div>
          <span className="text-gray-500">Policy Identifier:</span>
          <p className="font-semibold text-blue-700 truncate">{booking.refundPolicyId || "STANDARD"}</p>
        </div>
      </div>

      {/* Reason & Timestamps */}
      <div className="text-xs text-gray-600 space-y-1">
        <div className="flex items-start gap-1">
          <FileText className="w-3.5 h-3.5 text-gray-400 mt-0.5 flex-shrink-0" />
          <span>
            <strong>Cancellation Reason:</strong> {booking.cancellationReason || "Not specified"}
            {booking.cancellationNote && <span className="text-gray-500 italic"> ({booking.cancellationNote})</span>}
          </span>
        </div>
        <div className="flex justify-between flex-wrap gap-2 pt-1 border-t border-gray-100 text-gray-500">
          <span>Cancelled On: {formatDate(booking.cancelledAt)}</span>
          <span>Timeline: {booking.expectedRefundAt || "5-7 business days"}</span>
        </div>
      </div>
    </div>
  );
}

