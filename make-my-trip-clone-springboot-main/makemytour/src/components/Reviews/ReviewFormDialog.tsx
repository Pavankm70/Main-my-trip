import React, { useState, useRef } from "react";
import { Star, Upload, X, Loader2, Image as ImageIcon } from "lucide-react";
import { createReview, editReview, uploadReviewPhoto } from "@/api";

interface EligibleBooking {
  id: string;
  bookingId: string;
  type: string;
  date?: string;
  totalPrice?: number;
}

interface ReviewFormDialogProps {
  targetType: "HOTEL" | "FLIGHT";
  targetId: string;
  targetName?: string;
  eligibleBookings?: EligibleBooking[];
  initialReview?: {
    id: string;
    rating: number;
    title: string;
    comment: string;
    photos: string[];
    bookingId?: string;
  } | null;
  isOpen: boolean;
  onClose: () => void;
  onSuccess: () => void;
}

export const ReviewFormDialog: React.FC<ReviewFormDialogProps> = ({
  targetType,
  targetId,
  targetName,
  eligibleBookings = [],
  initialReview,
  isOpen,
  onClose,
  onSuccess,
}) => {
  const isEdit = Boolean(initialReview);

  const [rating, setRating] = useState<number>(initialReview?.rating || 5);
  const [hoverRating, setHoverRating] = useState<number>(0);
  const [title, setTitle] = useState<string>(initialReview?.title || "");
  const [comment, setComment] = useState<string>(initialReview?.comment || "");
  const [photos, setPhotos] = useState<string[]>(initialReview?.photos || []);
  const [selectedBookingId, setSelectedBookingId] = useState<string>(
    initialReview?.bookingId || (eligibleBookings[0]?.id || "")
  );

  const [uploading, setUploading] = useState(false);
  const [uploadError, setUploadError] = useState<string | null>(null);
  const [submitting, setSubmitting] = useState(false);
  const [submitError, setSubmitError] = useState<string | null>(null);

  const fileInputRef = useRef<HTMLInputElement>(null);

  if (!isOpen) return null;

  const handlePhotoUpload = async (e: React.ChangeEvent<HTMLInputElement>) => {
    const files = e.target.files;
    if (!files || files.length === 0) return;

    if (photos.length + files.length > 5) {
      setUploadError("Maximum 5 photographs permitted per review.");
      return;
    }

    setUploadError(null);
    setUploading(true);

    try {
      const newPhotoUrls: string[] = [];
      for (let i = 0; i < files.length; i++) {
        const file = files[i];
        if (file.size > 5 * 1024 * 1024) {
          throw new Error(`File ${file.name} exceeds the 5MB size limit.`);
        }
        const url = await uploadReviewPhoto(file);
        newPhotoUrls.push(url);
      }
      setPhotos((prev) => [...prev, ...newPhotoUrls]);
    } catch (err: any) {
      const msg =
        err?.response?.data?.message ||
        err?.message ||
        "Failed to upload photo. Ensure it is a valid JPEG, PNG, or WebP under 5MB.";
      setUploadError(msg);
    } finally {
      setUploading(false);
      if (fileInputRef.current) fileInputRef.current.value = "";
    }
  };

  const handleRemovePhoto = (index: number) => {
    setPhotos((prev) => prev.filter((_, i) => i !== index));
  };

  const handleSubmit = async (e: React.FormEvent) => {
    e.preventDefault();
    if (rating < 1 || rating > 5) {
      setSubmitError("Please choose a rating between 1 and 5 stars.");
      return;
    }
    if (!comment || comment.trim().length < 5) {
      setSubmitError("Review comment must contain at least 5 characters.");
      return;
    }

    setSubmitting(true);
    setSubmitError(null);

    try {
      if (isEdit && initialReview) {
        await editReview(initialReview.id, {
          rating,
          title,
          comment,
          photos,
        });
      } else {
        await createReview({
          targetType,
          targetId,
          bookingId: selectedBookingId || eligibleBookings[0]?.id,
          rating,
          title,
          comment,
          photos,
        });
      }
      onSuccess();
      onClose();
    } catch (err: any) {
      const msg =
        err?.response?.data?.message ||
        err?.response?.data?.error ||
        "Failed to submit review. Ensure you have an eligible confirmed booking.";
      setSubmitError(msg);
    } finally {
      setSubmitting(false);
    }
  };

  return (
    <div className="fixed inset-0 z-50 flex items-center justify-center bg-black/60 backdrop-blur-sm p-4 overflow-y-auto">
      <div className="bg-white rounded-2xl max-w-xl w-full p-6 sm:p-8 shadow-2xl relative border border-gray-100 my-8">
        <button
          onClick={onClose}
          className="absolute top-5 right-5 text-gray-400 hover:text-gray-600 transition"
        >
          <X className="w-5 h-5" />
        </button>

        <h3 className="text-xl font-bold text-gray-900 mb-1">
          {isEdit ? "Edit Your Review" : "Write a Verified Review"}
        </h3>
        <p className="text-sm text-gray-500 mb-6">
          {targetName ? `For ${targetName}` : `Share your travel experience`}
        </p>

        {submitError && (
          <div className="mb-4 p-3 bg-red-50 border border-red-200 text-red-700 rounded-lg text-sm">
            {submitError}
          </div>
        )}

        <form onSubmit={handleSubmit} className="space-y-5">
          {/* Star Rating Picker */}
          <div>
            <label className="block text-sm font-semibold text-gray-700 mb-2">
              Your Rating
            </label>
            <div className="flex items-center space-x-2">
              {[1, 2, 3, 4, 5].map((star) => (
                <button
                  key={star}
                  type="button"
                  onClick={() => setRating(star)}
                  onMouseEnter={() => setHoverRating(star)}
                  onMouseLeave={() => setHoverRating(0)}
                  className="p-1 focus:outline-none transition transform hover:scale-110"
                >
                  <Star
                    className={`w-8 h-8 ${
                      star <= (hoverRating || rating)
                        ? "text-yellow-400 fill-yellow-400"
                        : "text-gray-300"
                    }`}
                  />
                </button>
              ))}
              <span className="text-sm font-medium text-gray-600 ml-2">
                {rating === 5 && "Excellent"}
                {rating === 4 && "Very Good"}
                {rating === 3 && "Average"}
                {rating === 2 && "Poor"}
                {rating === 1 && "Terrible"}
              </span>
            </div>
          </div>

          {/* Booking selector if not editing and multiple exist */}
          {!isEdit && eligibleBookings.length > 1 && (
            <div>
              <label className="block text-sm font-semibold text-gray-700 mb-1">
                Select Your Booking
              </label>
              <select
                value={selectedBookingId}
                onChange={(e) => setSelectedBookingId(e.target.value)}
                className="w-full px-3 py-2 border border-gray-300 rounded-lg focus:ring-2 focus:ring-blue-500 focus:outline-none text-sm text-gray-800"
              >
                {eligibleBookings.map((b) => (
                  <option key={b.id} value={b.id}>
                    Reservation #{b.id.substring(0, 8)} ({b.date || "Confirmed"})
                  </option>
                ))}
              </select>
            </div>
          )}

          {/* Title */}
          <div>
            <label className="block text-sm font-semibold text-gray-700 mb-1">
              Headline / Title (optional)
            </label>
            <input
              type="text"
              value={title}
              onChange={(e) => setTitle(e.target.value)}
              placeholder="e.g. Memorable weekend getaway!"
              maxLength={120}
              className="w-full px-3 py-2 border border-gray-300 rounded-lg focus:ring-2 focus:ring-blue-500 focus:outline-none text-sm text-gray-800"
            />
          </div>

          {/* Comment */}
          <div>
            <label className="block text-sm font-semibold text-gray-700 mb-1">
              Detailed Review *
            </label>
            <textarea
              value={comment}
              onChange={(e) => setComment(e.target.value)}
              placeholder="Tell other travelers about the amenities, service, cleanliness, comfort, etc..."
              rows={4}
              required
              minLength={5}
              maxLength={2000}
              className="w-full px-3 py-2 border border-gray-300 rounded-lg focus:ring-2 focus:ring-blue-500 focus:outline-none text-sm text-gray-800"
            />
            <p className="text-xs text-gray-400 mt-1">Minimum 5 characters</p>
          </div>

          {/* Photographs Section */}
          <div>
            <div className="flex items-center justify-between mb-2">
              <label className="block text-sm font-semibold text-gray-700">
                Photographs ({photos.length}/5)
              </label>
              <span className="text-xs text-gray-500">
                JPEG, PNG, WebP up to 5MB
              </span>
            </div>

            {uploadError && (
              <p className="text-xs text-red-600 mb-2">{uploadError}</p>
            )}

            {/* Photo thumbnails */}
            <div className="grid grid-cols-5 gap-3 mb-3">
              {photos.map((url, idx) => {
                const fullUrl = url.startsWith("http")
                  ? url
                  : `${process.env.NEXT_PUBLIC_BACKEND_URL || "http://localhost:8080"}${url}`;
                return (
                  <div
                    key={idx}
                    className="relative aspect-square rounded-lg overflow-hidden border border-gray-200 group bg-gray-50"
                  >
                    {/* eslint-disable-next-line @next/next/no-img-element */}
                    <img
                      src={fullUrl}
                      alt="Thumbnail"
                      className="w-full h-full object-cover"
                    />
                    <button
                      type="button"
                      onClick={() => handleRemovePhoto(idx)}
                      className="absolute top-1 right-1 bg-red-600/80 hover:bg-red-700 text-white rounded-full p-1 opacity-0 group-hover:opacity-100 transition"
                    >
                      <X className="w-3 h-3" />
                    </button>
                  </div>
                );
              })}

              {photos.length < 5 && (
                <button
                  type="button"
                  disabled={uploading}
                  onClick={() => fileInputRef.current?.click()}
                  className="aspect-square rounded-lg border-2 border-dashed border-gray-300 hover:border-blue-500 flex flex-col items-center justify-center text-gray-400 hover:text-blue-500 transition p-2 bg-gray-50/50"
                >
                  {uploading ? (
                    <Loader2 className="w-5 h-5 animate-spin" />
                  ) : (
                    <>
                      <Upload className="w-5 h-5 mb-1" />
                      <span className="text-[10px] font-medium">Add Photo</span>
                    </>
                  )}
                </button>
              )}
            </div>

            <input
              type="file"
              ref={fileInputRef}
              onChange={handlePhotoUpload}
              accept="image/jpeg,image/png,image/webp"
              multiple
              className="hidden"
            />
          </div>

          {/* Action buttons */}
          <div className="flex items-center justify-end space-x-3 pt-3 border-t border-gray-100">
            <button
              type="button"
              onClick={onClose}
              disabled={submitting || uploading}
              className="px-4 py-2 text-sm font-medium text-gray-600 hover:text-gray-800 transition"
            >
              Cancel
            </button>
            <button
              type="submit"
              disabled={submitting || uploading}
              className="px-6 py-2 text-sm font-semibold text-white bg-blue-600 hover:bg-blue-700 rounded-lg shadow-md hover:shadow-lg transition disabled:opacity-50 flex items-center space-x-2"
            >
              {submitting && <Loader2 className="w-4 h-4 animate-spin" />}
              <span>{isEdit ? "Update Review" : "Publish Review"}</span>
            </button>
          </div>
        </form>
      </div>
    </div>
  );
};

