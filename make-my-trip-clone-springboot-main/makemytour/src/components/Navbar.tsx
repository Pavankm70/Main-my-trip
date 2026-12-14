import React from "react";
import SignupDialog from "./SignupDialog";
import { Briefcase, LogOut, Plane, ShieldCheck, User } from "lucide-react";
import { useDispatch, useSelector } from "react-redux";
import {
  DropdownMenu,
  DropdownMenuContent,
  DropdownMenuItem,
  DropdownMenuLabel,
  DropdownMenuSeparator,
  DropdownMenuTrigger,
} from "@/components/ui/dropdown-menu";
import { Button } from "./ui/button";
import { Avatar, AvatarFallback } from "./ui/avatar";
import { clearUser } from "@/store";
import { logoutUser } from "@/api";
import { useRouter } from "next/navigation";

const Navbar = () => {
  const dispatch = useDispatch();
  const user = useSelector((state: any) => state.user.user);
  const router = useRouter();

  const logout = async () => {
    try {
      await logoutUser();
    } finally {
      dispatch(clearUser());
    }
  };

  return (
    <header className="bg-white/95 backdrop-blur-md border-b border-slate-200/80 shadow-sm py-3.5 sticky top-0 z-50">
      <div className="container mx-auto px-4 flex items-center justify-between">
        <div
          onClick={() => router.push("/")}
          className="flex items-center space-x-2.5 cursor-pointer group"
          role="button"
          tabIndex={0}
          onKeyDown={(e) => {
            if (e.key === "Enter" || e.key === " ") {
              router.push("/");
            }
          }}
        >
          <div className="p-2 rounded-xl bg-gradient-to-br from-blue-600 to-indigo-600 text-white shadow-sm group-hover:scale-105 transition-transform">
            <Plane className="w-5 h-5" />
          </div>
          <div className="flex flex-col">
            <span className="text-xl font-extrabold tracking-tight text-slate-900 leading-none">
              MakeMy<span className="text-blue-600">Tour</span>
            </span>
            <span className="text-[10px] font-medium tracking-wider uppercase text-slate-400">
              Flights &bull; Hotels
            </span>
          </div>
        </div>

        <div className="flex items-center space-x-3">
          {user ? (
            <>
              <Button
                variant="ghost"
                size="sm"
                className="hidden sm:inline-flex text-slate-600 hover:text-blue-600"
                onClick={() => router.push("/profile")}
              >
                <Briefcase className="w-4 h-4 mr-1.5" />
                My Trips
              </Button>

              {user.role === "ADMIN" && (
                <Button
                  variant="default"
                  size="sm"
                  className="bg-slate-900 hover:bg-slate-800 text-white"
                  onClick={() => router.push("/admin")}
                >
                  <ShieldCheck className="w-4 h-4 mr-1.5" />
                  Admin
                </Button>
              )}

              <DropdownMenu>
                <DropdownMenuTrigger asChild>
                  <Button
                    variant="ghost"
                    className="relative h-9 pl-2 pr-3 rounded-full border border-slate-200 hover:bg-slate-100 flex items-center space-x-2"
                  >
                    <Avatar className="h-7 w-7">
                      <AvatarFallback className="bg-blue-600 text-white text-xs font-semibold">
                        {user?.firstName?.charAt(0)?.toUpperCase() || "U"}
                      </AvatarFallback>
                    </Avatar>
                    <span className="hidden sm:inline text-sm font-medium text-slate-700 max-w-[110px] truncate">
                      {user?.firstName}
                    </span>
                  </Button>
                </DropdownMenuTrigger>
                <DropdownMenuContent className="w-56" align="end" forceMount>
                  <DropdownMenuLabel className="font-normal">
                    <div className="flex flex-col space-y-1">
                      <p className="text-sm font-semibold leading-none text-slate-900">
                        {user?.firstName} {user?.lastName}
                      </p>
                      <p className="text-xs leading-none text-muted-foreground truncate">
                        {user?.email}
                      </p>
                    </div>
                  </DropdownMenuLabel>
                  <DropdownMenuSeparator />
                  <DropdownMenuItem
                    className="cursor-pointer"
                    onClick={() => router.push("/profile")}
                  >
                    <User className="mr-2 h-4 w-4" />
                    <span>Profile &amp; Bookings</span>
                  </DropdownMenuItem>
                  <DropdownMenuItem
                    className="cursor-pointer text-red-600 focus:text-red-600"
                    onClick={() => logout()}
                  >
                    <LogOut className="mr-2 h-4 w-4" />
                    <span>Log out</span>
                  </DropdownMenuItem>
                </DropdownMenuContent>
              </DropdownMenu>
            </>
          ) : (
            <SignupDialog
              trigger={
                <Button className="bg-blue-600 text-white hover:bg-blue-700 shadow-sm px-5">
                  Sign In / Sign Up
                </Button>
              }
            />
          )}
        </div>
      </div>
    </header>
  );
};

export default Navbar;
