import React from "react";
import { Facebook, Twitter, Linkedin, Instagram, Plane } from "lucide-react";

const Footer = () => {
  return (
    <footer className="bg-slate-950 text-slate-300 pt-14 pb-8 border-t border-slate-800">
      <div className="max-w-7xl mx-auto px-4">
        {/* Brand & Value Props Section */}
        <div className="grid grid-cols-1 md:grid-cols-3 gap-8 mb-12">
          <div>
            <div className="flex items-center space-x-2 mb-4">
              <div className="p-1.5 rounded-lg bg-blue-600 text-white">
                <Plane className="w-4 h-4" />
              </div>
              <h3 className="text-lg font-bold text-white">Why MakeMyTour?</h3>
            </div>
            <p className="text-sm leading-relaxed text-slate-400">
              MakeMyTour provides competitive airfares, curated hotel stays,
              transparent cancellation policies, and a seamless online booking
              experience backed by verified traveler reviews.
            </p>
          </div>
          <div>
            <h3 className="text-lg font-bold text-white mb-4">
              Booking Flights &amp; Hotels
            </h3>
            <p className="text-sm leading-relaxed text-slate-400">
              Search flights and hotels across top destinations with real-time
              seat and room availability, instant confirmation, and live refund
              tracking from your profile dashboard.
            </p>
          </div>
          <div>
            <h3 className="text-lg font-bold text-white mb-4">
              Flexible Cancellations
            </h3>
            <p className="text-sm leading-relaxed text-slate-400">
              Plans changed? Preview your exact refund breakdown upfront and
              cancel in seconds with atomic seat restoration and transparent
              payout timelines.
            </p>
          </div>
        </div>

        {/* Quick Links */}
        <div className="grid grid-cols-2 md:grid-cols-4 gap-8 mb-12">
          <div>
            <h4 className="text-xs font-semibold tracking-wider uppercase text-slate-200 mb-3">
              About The Site
            </h4>
            <ul className="text-sm space-y-2 text-slate-400">
              <li>
                <a href="#" className="hover:text-white transition-colors">
                  About Us
                </a>
              </li>
              <li>
                <a href="#" className="hover:text-white transition-colors">
                  Investor Relations
                </a>
              </li>
              <li>
                <a href="#" className="hover:text-white transition-colors">
                  Careers
                </a>
              </li>
            </ul>
          </div>
          <div>
            <h4 className="text-xs font-semibold tracking-wider uppercase text-slate-200 mb-3">
              Popular Hotels
            </h4>
            <ul className="text-sm space-y-2 text-slate-400">
              <li>
                <a href="#" className="hover:text-white transition-colors">
                  Hotels in Delhi
                </a>
              </li>
              <li>
                <a href="#" className="hover:text-white transition-colors">
                  Hotels in Mumbai
                </a>
              </li>
              <li>
                <a href="#" className="hover:text-white transition-colors">
                  Hotels in Goa
                </a>
              </li>
            </ul>
          </div>
          <div>
            <h4 className="text-xs font-semibold tracking-wider uppercase text-slate-200 mb-3">
              Quick Links
            </h4>
            <ul className="text-sm space-y-2 text-slate-400">
              <li>
                <a href="#" className="hover:text-white transition-colors">
                  Travel Advisory
                </a>
              </li>
              <li>
                <a href="#" className="hover:text-white transition-colors">
                  Flight Schedule
                </a>
              </li>
              <li>
                <a href="#" className="hover:text-white transition-colors">
                  Refund Policy
                </a>
              </li>
            </ul>
          </div>
          <div>
            <h4 className="text-xs font-semibold tracking-wider uppercase text-slate-200 mb-3">
              Important Links
            </h4>
            <ul className="text-sm space-y-2 text-slate-400">
              <li>
                <a href="#" className="hover:text-white transition-colors">
                  Privacy Policy
                </a>
              </li>
              <li>
                <a href="#" className="hover:text-white transition-colors">
                  Terms &amp; Conditions
                </a>
              </li>
              <li>
                <a href="#" className="hover:text-white transition-colors">
                  User Agreement
                </a>
              </li>
            </ul>
          </div>
        </div>

        {/* Social Links & Copyright */}
        <div className="border-t border-slate-800 pt-8">
          <div className="flex flex-col md:flex-row justify-between items-center gap-4">
            <div className="flex space-x-5 text-slate-400">
              <a
                href="#"
                aria-label="Instagram"
                className="hover:text-white transition-colors"
              >
                <Instagram className="w-5 h-5" />
              </a>
              <a
                href="#"
                aria-label="Twitter"
                className="hover:text-white transition-colors"
              >
                <Twitter className="w-5 h-5" />
              </a>
              <a
                href="#"
                aria-label="LinkedIn"
                className="hover:text-white transition-colors"
              >
                <Linkedin className="w-5 h-5" />
              </a>
              <a
                href="#"
                aria-label="Facebook"
                className="hover:text-white transition-colors"
              >
                <Facebook className="w-5 h-5" />
              </a>
            </div>
            <p className="text-sm text-slate-400">
              © {new Date().getFullYear()} MakeMyTour PVT. LTD. All rights reserved.
            </p>
          </div>
        </div>
      </div>
    </footer>
  );
};

export default Footer;
