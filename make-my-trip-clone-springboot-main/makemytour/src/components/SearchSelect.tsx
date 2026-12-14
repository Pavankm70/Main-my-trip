import React, { useState, useEffect, useRef } from "react";
import { Input } from "@/components/ui/input";
import { Button } from "@/components/ui/button";
import { ScrollArea } from "@/components/ui/scroll-area";
import { ChevronDown } from "lucide-react";

export function SearchSelect({
  options,
  placeholder,
  value,
  onChange,
  icon,
  subtitle,
}: any) {
  const [isOpen, setIsOpen] = useState(false);
  const [searchTerm, setSearchTerm] = useState("");
  const wrapperRef = useRef<HTMLDivElement>(null);

  useEffect(() => {
    function handleClickOutside(event: MouseEvent) {
      if (
        wrapperRef.current &&
        !wrapperRef.current.contains(event.target as Node)
      ) {
        setIsOpen(false);
      }
    }
    document.addEventListener("mousedown", handleClickOutside);
    return () => {
      document.removeEventListener("mousedown", handleClickOutside);
    };
  }, []);

  const filteredOptions = options.filter((option: any) =>
    option.label.toLowerCase().includes(searchTerm.toLowerCase())
  );

  return (
    <div ref={wrapperRef} className="relative h-full">
      <div
        className={`border rounded-xl p-3 bg-slate-50/60 hover:bg-white hover:border-blue-500 transition-colors cursor-pointer h-full flex items-center ${
          isOpen ? "border-blue-500 ring-2 ring-blue-100 bg-white" : "border-slate-200"
        }`}
        onClick={() => setIsOpen(true)}
      >
        <div className="flex items-center space-x-2.5 w-full">
          {icon}
          <div className="flex-1 min-w-0">
            <div className="text-xs font-medium uppercase tracking-wide text-slate-500 truncate">
              {placeholder}
            </div>
            <Input
              type="text"
              value={value || searchTerm}
              onFocus={() => setIsOpen(true)}
              onChange={(e) => {
                setSearchTerm(e.target.value);
                onChange("");
                setIsOpen(true);
              }}
              className="font-semibold text-base text-slate-900 w-full bg-transparent border-none p-0 h-auto focus-visible:ring-0 focus-visible:ring-offset-0"
              placeholder={`Select ${placeholder}`}
            />
            <div className="text-xs text-slate-400 truncate">{subtitle}</div>
          </div>
          <ChevronDown
            className={`w-4 h-4 text-slate-400 shrink-0 transition-transform ${
              isOpen ? "rotate-180 text-blue-600" : ""
            }`}
          />
        </div>
      </div>
      {isOpen && (
        <div className="absolute z-20 w-full mt-1.5 bg-white border border-slate-200 rounded-xl shadow-xl overflow-hidden">
          <ScrollArea className="max-h-60">
            {filteredOptions.length > 0 ? (
              <div className="p-1">
                {filteredOptions.map((option: any) => (
                  <Button
                    key={option.value}
                    type="button"
                    className={`w-full justify-start font-medium text-sm rounded-lg ${
                      value === option.value
                        ? "bg-blue-50 text-blue-700"
                        : "text-slate-700 hover:bg-slate-100"
                    }`}
                    variant="ghost"
                    onClick={() => {
                      onChange(option.value);
                      setSearchTerm("");
                      setIsOpen(false);
                    }}
                  >
                    {option.label}
                  </Button>
                ))}
              </div>
            ) : (
              <div className="px-3 py-4 text-sm text-center text-slate-500">
                No matching cities found
              </div>
            )}
          </ScrollArea>
        </div>
      )}
    </div>
  );
}
