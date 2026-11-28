import React, { useState, useEffect, useCallback } from "react";
import { useSelector } from "react-redux";
import {
  Star,
  ThumbsUp,
  Flag,
  Trash2,
  Edit2,
  MessageSquare,
  ShieldCheck,
  Camera,
  Filter,
  ChevronLeft,
  ChevronRight,
  Send,
  Loader2,
} from "lucide-react";
import {
  fetchReviews,
  fetchReviewStats,
  checkReviewEligibility,
  deleteReview,
  toggleHelpfulVote,
  addReviewReply,
  deleteReviewReply,
} from "@/api";
import { ReviewFormDialog } from "./ReviewFormDialog";
import { ReportDialog } from "./ReportDialog";
import { PhotoModal } from "./PhotoModal";

interface ReviewSectionProps {
  targetType: "HOTEL" | "FLIGHT";
  targetId: string;
  targetName?: string;
}

export const ReviewSection: React.FC<ReviewSectionProps> = ({
  targetType,
  targetId,
  targetName,
}) => {
  const currentUser = useSelector((state: any) => state.user?.user);
  const currentUserId = currentUser?.id || currentUser?._id;
  const isAdmin = currentUser?.role?.toUpperCase() === "ADMIN";

  // Data states
  const [stats, setStats] = useState<any>(null);
  const [reviews, setReviews] = useState<any[]>([]);
  const [totalElements, setTotalElements] = useState<number>(0);
  const [totalPages, setTotalPages] = useState<number>(1);
  const [loading, setLoading] = useState<boolean>(true);

  // Filters & sorting
  const [selectedRating, setSelectedRating] = useState<number | null>(null);
  const [hasPhotosOnly, setHasPhotosOnly] = useState<boolean>(false);
  const [sortBy, setSortBy] = useState<string>("NEWEST");
  const [page, setPage] = useState<number>(0);

  // Eligibility
  const [isEligible, setIsEligible] = useState<boolean>(false);
  const [eligibleBookings, setEligibleBookings] = useState<any[]>([]);

  // Dialog & Modal states
  const [isFormOpen, setIsFormOpen] = useState<boolean>(false);
  const [editingReview, setEditingReview] = useState<any>(null);
  const [previewPhotoUrl, setPreviewPhotoUrl] = useState<string | null>(null);

  // Report dialog
  const [reportTarget, setReportTarget] = useState<{
    id: string;
    type: "REVIEW" | "REPLY";
  } | null>(null);

  // Reply inline input state: map reviewId -> replyText
  const [replyInputs, setReplyInputs] = useState<{ [key: string]: string }>({});
  const [replySubmitting, setReplySubmitting] = useState<{ [key: string]: boolean }>({});
  const [activeReplyBox, setActiveReplyBox] = useState<string | null>(null);

  const loadStats = useCallback(async () => {
    if (!targetId) return;
    const data = await fetchReviewStats(targetType, targetId);
    if (data) setStats(data);
  }, [targetType, targetId]);

  const loadEligibility = useCallback(async () => {
    if (!currentUser || !targetId) {
      setIsEligible(false);
      setEligibleBookings([]);
      return;
    }
    const res = await checkReviewEligibility(targetType, targetId);
    if (res && res.eligible) {
      setIsEligible(true);
      setEligibleBookings(res.eligibleBookings || []);
    } else {
      setIsEligible(false);
      setEligibleBookings([]);
    }
  }, [currentUser, targetType, targetId]);

  const loadReviews = useCallback(async () => {
    if (!targetId) return;
    setLoading(true);
    const data = await fetchReviews({
      targetType,
      targetId,
      rating: selectedRating || undefined,
      hasPhotos: hasPhotosOnly || undefined,
      sort: sortBy,
      page,
      size: 6,
    });
    if (data) {
      setReviews(data.content || []);
      setTotalElements(data.totalElements || 0);
      setTotalPages(data.totalPages || 1);
    }
    setLoading(false);
  }, [targetType, targetId, selectedRating, hasPhotosOnly, sortBy, page]);

  useEffect(() => {
    loadStats();
    loadEligibility();
  }, [loadStats, loadEligibility]);

  useEffect(() => {
    loadReviews();
  }, [loadReviews]);

  const handleVote = async (reviewId: string) => {
    if (!currentUser) {
      alert("Please log in to vote on reviews.");
      return;
    }
    try {
      const res = await toggleHelpfulVote(reviewId);
      setReviews((prev) =>
        prev.map((r) =>
          r.id === reviewId
            ? {
                ...r,
                votedHelpfulByCurrentUser: res.votedHelpful,
                helpfulCount: res.helpfulCount,
              }
            : r
        )
      );
    } catch (err: any) {
      alert(err?.response?.data?.message || "Error voting on review");
    }
  };

  const handleDelete = async (reviewId: string) => {
    if (!window.confirm("Are you sure you want to delete this review?")) return;
    try {
      await deleteReview(reviewId);
      loadReviews();
      loadStats();
      loadEligibility();
    } catch (err: any) {
      alert(err?.response?.data?.message || "Failed to delete review");
    }
  };

  const handleAddReply = async (reviewId: string) => {
    const text = replyInputs[reviewId]?.trim();
    if (!text || text.length < 2) return;

    setReplySubmitting((prev) => ({ ...prev, [reviewId]: true }));
    try {
      await addReviewReply(reviewId, text);
      setReplyInputs((prev) => ({ ...prev, [reviewId]: "" }));
      setActiveReplyBox(null);
      loadReviews();
    } catch (err: any) {
      alert(err?.response?.data?.message || "Failed to post reply");
    } finally {
      setReplySubmitting((prev) => ({ ...prev, [reviewId]: false }));
    }
  };

  const handleDeleteReply = async (replyId: string) => {
    if (!window.confirm("Delete this reply?")) return;
    try {
      await deleteReviewReply(replyId);
      loadReviews();
    } catch (err: any) {
      alert(err?.response?.data?.message || "Failed to delete reply");
    }
  };

  const renderStars = (rating: number, size = "w-4 h-4") => {
    return (
      <div className="flex items-center space-x-1">
        {[1, 2, 3, 4, 5].map((s) => (
          <Star
            key={s}
            className={`${size} ${
              s <= rating
                ? "text-yellow-400 fill-yellow-400"
                : "text-gray-200"
            }`}
          />
        ))}
      </div>
    );
  };

  return (
    <section className="bg-white rounded-2xl p-6 sm:p-8 shadow-sm border border-gray-100 my-8">
      {/* Header */}
      <div className="flex flex-col sm:flex-row sm:items-center justify-between pb-6 border-b border-gray-100 gap-4">
        <div>
          <h2 className="text-2xl font-bold text-gray-900">Guest Ratings & Reviews</h2>
          <p className="text-sm text-gray-500">
            Real feedback from verified travelers who completed bookings
          </p>
        </div>

        {/* Write Review Button / CTA */}
        <div>
          {currentUser ? (
            isEligible ? (
              <button
                onClick={() => {
                  setEditingReview(null);
                  setIsFormOpen(true);
                }}
                className="px-5 py-2.5 bg-blue-600 hover:bg-blue-700 text-white font-semibold text-sm rounded-xl shadow-md hover:shadow-lg transition flex items-center space-x-2"
              >
                <Edit2 className="w-4 h-4" />
                <span>Write a Review</span>
              </button>
            ) : (
              <div className="text-xs text-amber-700 bg-amber-50 border border-amber-200 px-3 py-2 rounded-lg max-w-xs text-right sm:text-left">
                Verified review available after confirmed booking.
              </div>
            )
          ) : (
            <div className="text-xs text-gray-500 bg-gray-50 border border-gray-200 px-3 py-2 rounded-lg">
              Log in to submit a verified review.
            </div>
          )}
        </div>
      </div>

      {/* Aggregate Rating Breakdown */}
      {stats && stats.totalReviews > 0 ? (
        <div className="grid grid-cols-1 md:grid-cols-12 gap-6 py-6 border-b border-gray-100 items-center">
          {/* Big Score */}
          <div className="md:col-span-4 flex flex-col items-center justify-center p-6 bg-gradient-to-br from-blue-50 to-indigo-50/50 rounded-2xl border border-blue-100">
            <span className="text-5xl font-extrabold text-blue-700">
              {stats.averageRating.toFixed(1)}
            </span>
            <div className="my-2">{renderStars(Math.round(stats.averageRating), "w-5 h-5")}</div>
            <span className="text-xs font-medium text-gray-500">
              Based on {stats.totalReviews} verified {stats.totalReviews === 1 ? "review" : "reviews"}
            </span>
          </div>

          {/* Star Distribution Bars */}
          <div className="md:col-span-8 space-y-2">
            {[5, 4, 3, 2, 1].map((star) => {
              const count = stats.ratingDistribution?.[star] || 0;
              const pct = stats.ratingPercentages?.[star] || 0;
              return (
                <div key={star} className="flex items-center space-x-3 text-xs">
                  <span className="w-12 font-medium text-gray-600">{star} Stars</span>
                  <div className="flex-1 h-3 bg-gray-100 rounded-full overflow-hidden">
                    <div
                      className="h-full bg-yellow-400 rounded-full transition-all duration-500"
                      style={{ width: `${pct}%` }}
                    />
                  </div>
                  <span className="w-12 text-right text-gray-500 font-mono">
                    {pct.toFixed(0)}%
                  </span>
                  <span className="w-8 text-right text-gray-400 font-mono text-[11px]">
                    ({count})
                  </span>
                </div>
              );
            })}
          </div>
        </div>
      ) : (
        <div className="py-8 text-center text-gray-500 text-sm border-b border-gray-100">
          No reviews yet. Be the first verified traveler to share your experience!
        </div>
      )}

      {/* Filter and Sorting Toolbar */}
      <div className="flex flex-wrap items-center justify-between gap-4 py-4 border-b border-gray-100 text-sm">
        {/* Star Rating Pills */}
        <div className="flex flex-wrap items-center gap-2">
          <button
            onClick={() => {
              setSelectedRating(null);
              setPage(0);
            }}
            className={`px-3 py-1.5 rounded-full text-xs font-semibold transition ${
              selectedRating === null
                ? "bg-blue-600 text-white"
                : "bg-gray-100 text-gray-600 hover:bg-gray-200"
            }`}
          >
            All Stars
          </button>
          {[5, 4, 3, 2, 1].map((star) => (
            <button
              key={star}
              onClick={() => {
                setSelectedRating(selectedRating === star ? null : star);
                setPage(0);
              }}
              className={`px-3 py-1.5 rounded-full text-xs font-semibold flex items-center space-x-1 transition ${
                selectedRating === star
                  ? "bg-blue-600 text-white"
                  : "bg-gray-100 text-gray-600 hover:bg-gray-200"
              }`}
            >
              <span>{star}</span>
              <Star className="w-3 h-3 fill-current" />
            </button>
          ))}
        </div>

        {/* Photo filter & Sort dropdown */}
        <div className="flex items-center space-x-4">
          <label className="flex items-center space-x-2 text-xs font-medium text-gray-700 cursor-pointer select-none">
            <input
              type="checkbox"
              checked={hasPhotosOnly}
              onChange={(e) => {
                setHasPhotosOnly(e.target.checked);
                setPage(0);
              }}
              className="rounded text-blue-600 focus:ring-blue-500 w-4 h-4"
            />
            <Camera className="w-3.5 h-3.5 text-gray-500" />
            <span>With photos only</span>
          </label>

          <div className="flex items-center space-x-2">
            <Filter className="w-3.5 h-3.5 text-gray-400" />
            <select
              value={sortBy}
              onChange={(e) => {
                setSortBy(e.target.value);
                setPage(0);
              }}
              className="px-2.5 py-1.5 border border-gray-200 rounded-lg text-xs font-medium text-gray-700 bg-white focus:outline-none focus:ring-2 focus:ring-blue-500"
            >
              <option value="NEWEST">Newest First</option>
              <option value="MOST_HELPFUL">Most Helpful</option>
              <option value="HIGHEST_RATED">Highest Rated</option>
              <option value="LOWEST_RATED">Lowest Rated</option>
            </select>
          </div>
        </div>
      </div>

      {/* Review Cards List */}
      <div className="divide-y divide-gray-100">
        {loading ? (
          <div className="py-12 flex items-center justify-center text-gray-400">
            <Loader2 className="w-6 h-6 animate-spin mr-2" />
            <span>Loading reviews...</span>
          </div>
        ) : reviews.length === 0 ? (
          <div className="py-12 text-center text-gray-400 text-sm">
            No reviews match the selected filter criteria.
          </div>
        ) : (
          reviews.map((rev) => {
            const isAuthor = currentUserId && rev.userId === currentUserId;
            const canManage = isAuthor || isAdmin;

            return (
              <article key={rev.id} className="py-6 space-y-3">
                {/* Review Header: User info, verified badge, rating */}
                <div className="flex items-start justify-between">
                  <div>
                    <div className="flex items-center space-x-2">
                      <span className="font-semibold text-gray-900 text-sm">
                        {rev.userFullName || "Traveler"}
                      </span>
                      <span className="inline-flex items-center space-x-1 px-2 py-0.5 rounded-full text-[10px] font-semibold bg-emerald-50 text-emerald-700 border border-emerald-200">
                        <ShieldCheck className="w-3 h-3" />
                        <span>Verified Traveler</span>
                      </span>
                    </div>
                    <div className="flex items-center space-x-2 mt-1">
                      {renderStars(rev.rating)}
                      <span className="text-xs text-gray-400">
                        {rev.createdAt
                          ? new Date(rev.createdAt).toLocaleDateString(undefined, {
                              year: "numeric",
                              month: "short",
                              day: "numeric",
                            })
                          : ""}
                      </span>
                    </div>
                  </div>

                  {/* Actions: Edit / Delete if author or admin */}
                  {canManage && (
                    <div className="flex items-center space-x-2 text-xs">
                      {isAuthor && (
                        <button
                          onClick={() => {
                            setEditingReview(rev);
                            setIsFormOpen(true);
                          }}
                          className="text-gray-500 hover:text-blue-600 p-1 transition"
                          title="Edit Review"
                        >
                          <Edit2 className="w-3.5 h-3.5" />
                        </button>
                      )}
                      <button
                        onClick={() => handleDelete(rev.id)}
                        className="text-gray-500 hover:text-red-600 p-1 transition"
                        title="Delete Review"
                      >
                        <Trash2 className="w-3.5 h-3.5" />
                      </button>
                    </div>
                  )}
                </div>

                {/* Title & Comment */}
                {rev.title && (
                  <h4 className="font-bold text-gray-900 text-sm">{rev.title}</h4>
                )}
                <p className="text-gray-700 text-sm leading-relaxed whitespace-pre-line">
                  {rev.comment}
                </p>

                {/* Attached Photographs Gallery */}
                {rev.photos && rev.photos.length > 0 && (
                  <div className="flex flex-wrap gap-2 pt-1">
                    {rev.photos.map((photo: string, pIdx: number) => {
                      const fullPhoto = photo.startsWith("http")
                        ? photo
                        : `${process.env.NEXT_PUBLIC_BACKEND_URL || "http://localhost:8080"}${photo}`;
                      return (
                        <button
                          key={pIdx}
                          type="button"
                          onClick={() => setPreviewPhotoUrl(photo)}
                          className="relative w-20 h-20 rounded-lg overflow-hidden border border-gray-200 hover:opacity-90 transition group cursor-pointer"
                        >
                          {/* eslint-disable-next-line @next/next/no-img-element */}
                          <img
                            src={fullPhoto}
                            alt="Travel photo"
                            className="w-full h-full object-cover group-hover:scale-105 transition duration-300"
                          />
                        </button>
                      );
                    })}
                  </div>
                )}

                {/* Footer Controls: Helpful Vote, Reply, Report */}
                <div className="flex items-center justify-between pt-2 text-xs text-gray-500">
                  <div className="flex items-center space-x-4">
                    {/* Helpful Vote */}
                    <button
                      onClick={() => handleVote(rev.id)}
                      disabled={isAuthor}
                      className={`flex items-center space-x-1.5 px-3 py-1 rounded-full border transition ${
                        rev.votedHelpfulByCurrentUser
                          ? "bg-blue-50 border-blue-300 text-blue-700 font-semibold"
                          : "border-gray-200 text-gray-600 hover:bg-gray-50"
                      } ${isAuthor ? "opacity-60 cursor-not-allowed" : ""}`}
                      title={
                        isAuthor
                          ? "You cannot vote on your own review"
                          : "Mark as helpful"
                      }
                    >
                      <ThumbsUp className="w-3.5 h-3.5" />
                      <span>Helpful ({rev.helpfulCount || 0})</span>
                    </button>

                    {/* Reply Toggle */}
                    {currentUser && (
                      <button
                        onClick={() =>
                          setActiveReplyBox(
                            activeReplyBox === rev.id ? null : rev.id
                          )
                        }
                        className="flex items-center space-x-1 text-gray-600 hover:text-blue-600 transition"
                      >
                        <MessageSquare className="w-3.5 h-3.5" />
                        <span>Reply</span>
                      </button>
                    )}
                  </div>

                  {/* Report Flag */}
                  <button
                    onClick={() =>
                      setReportTarget({ id: rev.id, type: "REVIEW" })
                    }
                    className="flex items-center space-x-1 text-gray-400 hover:text-red-500 transition"
                    title="Report inappropriate review"
                  >
                    <Flag className="w-3.5 h-3.5" />
                    <span>Report</span>
                  </button>
                </div>

                {/* Reply Section */}
                <div className="pl-6 pt-2 border-l-2 border-gray-100 space-y-3">
                  {/* Existing Replies */}
                  {rev.replies && rev.replies.length > 0 && (
                    <div className="space-y-2">
                      {rev.replies.map((rep: any) => {
                        const canDeleteReply =
                          (currentUserId && rep.userId === currentUserId) ||
                          isAdmin;
                        return (
                          <div
                            key={rep.id}
                            className="bg-gray-50/80 rounded-xl p-3 text-xs space-y-1 border border-gray-100"
                          >
                            <div className="flex items-center justify-between text-gray-600">
                              <div className="flex items-center space-x-1.5">
                                <span className="font-semibold text-gray-900">
                                  {rep.userFullName || "Host / Traveler"}
                                </span>
                                <span className="text-gray-400">·</span>
                                <span className="text-gray-400">
                                  {rep.createdAt
                                    ? new Date(rep.createdAt).toLocaleDateString()
                                    : ""}
                                </span>
                              </div>
                              <div className="flex items-center space-x-2">
                                {canDeleteReply && (
                                  <button
                                    onClick={() => handleDeleteReply(rep.id)}
                                    className="text-gray-400 hover:text-red-600 transition"
                                    title="Delete reply"
                                  >
                                    <Trash2 className="w-3 h-3" />
                                  </button>
                                )}
                                <button
                                  onClick={() =>
                                    setReportTarget({
                                      id: rep.id,
                                      type: "REPLY",
                                    })
                                  }
                                  className="text-gray-400 hover:text-red-500 transition"
                                  title="Report reply"
                                >
                                  <Flag className="w-3 h-3" />
                                </button>
                              </div>
                            </div>
                            <p className="text-gray-800">{rep.replyText}</p>
                          </div>
                        );
                      })}
                    </div>
                  )}

                  {/* Inline Reply Input Box */}
                  {activeReplyBox === rev.id && (
                    <div className="flex items-center space-x-2 pt-2">
                      <input
                        type="text"
                        value={replyInputs[rev.id] || ""}
                        onChange={(e) =>
                          setReplyInputs((prev) => ({
                            ...prev,
                            [rev.id]: e.target.value,
                          }))
                        }
                        placeholder="Write a respectful reply..."
                        className="flex-1 px-3 py-1.5 border border-gray-200 rounded-lg text-xs focus:ring-2 focus:ring-blue-500 focus:outline-none"
                      />
                      <button
                        onClick={() => handleAddReply(rev.id)}
                        disabled={replySubmitting[rev.id]}
                        className="px-3 py-1.5 bg-blue-600 hover:bg-blue-700 text-white font-medium text-xs rounded-lg transition disabled:opacity-50 flex items-center space-x-1"
                      >
                        {replySubmitting[rev.id] ? (
                          <Loader2 className="w-3 h-3 animate-spin" />
                        ) : (
                          <Send className="w-3 h-3" />
                        )}
                        <span>Send</span>
                      </button>
                    </div>
                  )}
                </div>
              </article>
            );
          })
        )}
      </div>

      {/* Pagination */}
      {totalPages > 1 && (
        <div className="flex items-center justify-between pt-6 border-t border-gray-100 text-xs">
          <span className="text-gray-500">
            Showing Page {page + 1} of {totalPages} ({totalElements} total reviews)
          </span>
          <div className="flex items-center space-x-2">
            <button
              onClick={() => setPage((p) => Math.max(0, p - 1))}
              disabled={page === 0}
              className="p-1.5 border border-gray-200 rounded-lg hover:bg-gray-50 disabled:opacity-40 transition"
            >
              <ChevronLeft className="w-4 h-4" />
            </button>
            <span className="font-semibold px-2">{page + 1}</span>
            <button
              onClick={() => setPage((p) => Math.min(totalPages - 1, p + 1))}
              disabled={page >= totalPages - 1}
              className="p-1.5 border border-gray-200 rounded-lg hover:bg-gray-50 disabled:opacity-40 transition"
            >
              <ChevronRight className="w-4 h-4" />
            </button>
          </div>
        </div>
      )}

      {/* Review Form Dialog (Create / Edit) */}
      <ReviewFormDialog
        isOpen={isFormOpen}
        onClose={() => setIsFormOpen(false)}
        targetType={targetType}
        targetId={targetId}
        targetName={targetName}
        eligibleBookings={eligibleBookings}
        initialReview={editingReview}
        onSuccess={() => {
          loadReviews();
          loadStats();
          loadEligibility();
        }}
      />

      {/* Report Dialog */}
      {reportTarget && (
        <ReportDialog
          isOpen={Boolean(reportTarget)}
          contentId={reportTarget.id}
          contentType={reportTarget.type}
          onClose={() => setReportTarget(null)}
          onSuccess={() => {
            alert("Report submitted for review. Thank you for keeping MakeMyTour safe.");
          }}
        />
      )}

      {/* Fullscreen Photo Modal */}
      <PhotoModal
        photoUrl={previewPhotoUrl}
        onClose={() => setPreviewPhotoUrl(null)}
      />
    </section>
  );
};

