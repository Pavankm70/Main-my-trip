import { Loader2, Plane } from "lucide-react";
import React from "react";

const Loader = () => {
  return (
    <div className="flex flex-col items-center justify-center min-h-[70vh] space-y-4">
      <div className="relative flex items-center justify-center">
        <Loader2 className="animate-spin w-14 h-14 text-blue-600" />
        <Plane className="w-5 h-5 text-blue-600 absolute" />
      </div>
      <p className="text-sm font-medium text-slate-500 animate-pulse">
        Loading your travel experience...
      </p>
    </div>
  );
};

export default Loader;
