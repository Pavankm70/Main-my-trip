import React from "react";
import { X } from "lucide-react";

interface PhotoModalProps {
  photoUrl: string | null;
  onClose: () => void;
}

export const PhotoModal: React.FC<PhotoModalProps> = ({ photoUrl, onClose }) => {
  if (!photoUrl) return null;

  const resolvedUrl = photoUrl.startsWith("http")
    ? photoUrl
    : `${process.env.NEXT_PUBLIC_BACKEND_URL || "http://localhost:8080"}${photoUrl}`;

  return (
    <div className="fixed inset-0 z-50 flex items-center justify-center bg-black/80 backdrop-blur-sm p-4">
      <div className="relative max-w-4xl max-h-[90vh] bg-neutral-900 rounded-xl overflow-hidden shadow-2xl flex flex-col items-center">
        <button
          onClick={onClose}
          className="absolute top-4 right-4 z-10 bg-black/60 hover:bg-black/90 text-white rounded-full p-2 transition"
          aria-label="Close photo preview"
        >
          <X className="w-6 h-6" />
        </button>
        {/* eslint-disable-next-line @next/next/no-img-element */}
        <img
          src={resolvedUrl}
          alt="Review photograph"
          className="max-h-[85vh] w-auto object-contain rounded-lg"
        />
      </div>
    </div>
  );
};

