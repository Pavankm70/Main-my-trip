import { getflight, gethotel } from "@/api";
import Loader from "@/components/Loader";
import { SearchSelect } from "@/components/SearchSelect";
import { Button } from "@/components/ui/button";
import {
  ArrowLeftRight,
  ArrowRight,
  Bus,
  Calendar,
  Car,
  CreditCard,
  HomeIcon,
  Hotel,
  MapPin,
  Plane,
  QrCode,
  Search,
  Shield,
  Sparkles,
  Train,
  Umbrella,
  Users,
} from "lucide-react";
import { useRouter } from "next/router";
import { useEffect, useMemo, useRef, useState } from "react";
import { useSelector } from "react-redux";

export default function Home() {
  const [bookingtype, setbookingtype] = useState("flights");
  const [from, setfrom] = useState("");
  const [to, setto] = useState("");
  const [date, setdate] = useState("");
  const [travelers, settravelers] = useState(1);
  const [searchresults, setsearchresult] = useState<any[]>([]);
  const [hasSearched, setHasSearched] = useState(false);
  const [hotel, sethotel] = useState<any[]>([]);
  const [loading, setloading] = useState(true);
  const [flight, setflight] = useState<any[]>([]);
  const user = useSelector((state: any) => state.user.user);
  const router = useRouter();
  const searchSectionRef = useRef<HTMLDivElement>(null);

  const offers = [
    {
      title: "Domestic Flights",
      description: "Get up to 20% off on domestic flights across India",
      type: "flights",
      badge: "SAVE 20%",
      imageUrl:
        "https://images.unsplash.com/photo-1436491865332-7a61a109cc05?auto=format&fit=crop&w=800",
    },
    {
      title: "International & Luxury Hotels",
      description: "Book top-rated hotels with flexible cancellations",
      type: "hotels",
      badge: "FLEXIBLE",
      imageUrl:
        "https://images.unsplash.com/photo-1566073771259-6a8506099945?auto=format&fit=crop&w=800",
    },
    {
      title: "Holiday Packages",
      description: "Exclusive curated deals on beach & mountain getaways",
      type: "hotels",
      badge: "CURATED",
      imageUrl:
        "https://images.unsplash.com/photo-1507525428034-b723cf961d3e?auto=format&fit=crop&w=800",
    },
  ];

  const collections = [
    {
      title: "Stays in & Around Delhi",
      imageUrl:
        "https://images.unsplash.com/photo-1582719478250-c89cae4dc85b?auto=format&fit=crop&w=800",
      tag: "TOP 8",
    },
    {
      title: "Stays in & Around Mumbai",
      imageUrl:
        "https://images.unsplash.com/photo-1566665797739-1674de7a421a?auto=format&fit=crop&w=800",
      tag: "TOP 8",
    },
    {
      title: "Stays in & Around Bangalore",
      imageUrl:
        "https://images.unsplash.com/photo-1587474260584-136574528ed5?auto=format&fit=crop&w=800",
      tag: "TOP 9",
    },
    {
      title: "Beach Destinations",
      imageUrl:
        "https://images.unsplash.com/photo-1520454974749-611b7248ffdb?auto=format&fit=crop&w=800",
      tag: "TOP 11",
    },
  ];

  const wonders = [
    {
      title: "Shimla's Best Kept Secret",
      imageUrl:
        "https://images.unsplash.com/photo-1626621341517-bbf3d9990a23?auto=format&fit=crop&w=800",
    },
    {
      title: "Tamil Nadu's Charming Hill Town",
      imageUrl:
        "https://images.unsplash.com/photo-1544735716-392fe2489ffa?auto=format&fit=crop&w=800",
    },
    {
      title: "Quaint Little Hill Station in Gujarat",
      imageUrl:
        "https://images.unsplash.com/photo-1506905925346-21bda4d32df4?auto=format&fit=crop&w=800",
    },
    {
      title: "A Pleasant Summer Retreat",
      imageUrl:
        "https://images.unsplash.com/photo-1593181629936-11c609b8db9b?auto=format&fit=crop&w=800",
    },
  ];

  useEffect(() => {
    const fetchdata = async () => {
      try {
        const data = await gethotel();
        sethotel(Array.isArray(data) ? data : []);
        const flightdata = await getflight();
        setflight(Array.isArray(flightdata) ? flightdata : []);
      } catch (error) {
        console.error(error);
      } finally {
        setloading(false);
      }
    };

    fetchdata();
  }, [user]);

  const cityOptions = useMemo(() => {
    const cities = new Set<string>();
    flight.forEach((f) => {
      if (f.from) cities.add(f.from);
      if (f.to) cities.add(f.to);
    });
    hotel.forEach((h) => {
      if (h.location) cities.add(h.location);
    });
    return Array.from(cities)
      .sort()
      .map((city) => ({ value: city, label: city }));
  }, [flight, hotel]);

  if (loading) {
    return <Loader />;
  }

  const handleTabSwitch = (tab: "flights" | "hotels") => {
    setbookingtype(tab);
    setsearchresult([]);
    setHasSearched(false);
  };

  const handleSwapCities = () => {
    const prevFrom = from;
    setfrom(to);
    setto(prevFrom);
  };

  const handlesearch = () => {
    setHasSearched(true);
    if (bookingtype === "flights") {
      const results = flight.filter((FLIGHT) => {
        const matchesFrom =
          !from || FLIGHT.from?.toLowerCase() === from.toLowerCase();
        const matchesTo =
          !to || FLIGHT.to?.toLowerCase() === to.toLowerCase();
        return matchesFrom && matchesTo;
      });
      setsearchresult(results);
    } else if (bookingtype === "hotels") {
      const results = hotel.filter(
        (h) => !to || h.location?.toLowerCase() === to.toLowerCase()
      );
      setsearchresult(results);
    }
  };

  const handleClearSearch = () => {
    setfrom("");
    setto("");
    setdate("");
    settravelers(1);
    setsearchresult([]);
    setHasSearched(false);
  };

  const formatDate = (dateString: string): string => {
    if (!dateString) return "N/A";
    const options: Intl.DateTimeFormatOptions = {
      month: "short",
      day: "numeric",
      year: "numeric",
      hour: "2-digit",
      minute: "2-digit",
    };
    const parsedDate = new Date(dateString);
    return isNaN(parsedDate.getTime())
      ? dateString
      : parsedDate.toLocaleString("en-US", options);
  };

  const handlebooknow = (id: any) => {
    if (bookingtype === "flights") {
      router.push(`/book-flight/${id}`);
    } else {
      router.push(`/book-hotel/${id}`);
    }
  };

  const scrollToSearch = (targetType: "flights" | "hotels") => {
    handleTabSwitch(targetType);
    searchSectionRef.current?.scrollIntoView({ behavior: "smooth" });
  };

  const displayedItems = hasSearched
    ? searchresults
    : (bookingtype === "flights" ? flight : hotel).slice(0, 6);

  return (
    <div
      className="min-h-screen bg-cover bg-center bg-fixed bg-no-repeat relative"
      style={{
        backgroundImage:
          'url("https://images.unsplash.com/photo-1464037866556-6812c9d1c72e?ixlib=rb-4.0.3&ixid=M3wxMjA3fDB8MHxwaG90by1wYWdlfHx8fGVufDB8fHx8fA%3D%3D&auto=format&fit=crop&w=2940&q=80")',
      }}
    >
      {/* Gradient scrim for high text contrast */}
      <div className="min-h-screen bg-gradient-to-b from-slate-950/65 via-slate-900/50 to-slate-950/85">
        <main className="container mx-auto px-4 py-8">
          {/* Hero Heading */}
          <div
            ref={searchSectionRef}
            className="text-center max-w-3xl mx-auto mb-8 pt-2"
          >
            <div className="inline-flex items-center space-x-2 bg-white/15 backdrop-blur-md border border-white/20 text-white text-xs font-medium px-3.5 py-1.5 rounded-full mb-3">
              <Sparkles className="w-3.5 h-3.5 text-amber-300" />
              <span>Instant Bookings &bull; Transparent 24h Refunds</span>
            </div>
            <h1 className="text-3xl sm:text-4xl lg:text-5xl font-extrabold text-white tracking-tight">
              Plan Your Next Great Escape
            </h1>
            <p className="text-slate-200 mt-2 text-sm sm:text-base">
              Compare flights, discover handpicked hotels, and travel with peace
              of mind.
            </p>
          </div>

          {/* Booking Mode Tabs */}
          <nav className="bg-white/95 backdrop-blur-md rounded-2xl shadow-xl mx-auto max-w-5xl mb-4 p-3 overflow-x-auto border border-white/50">
            <div className="flex justify-between items-center min-w-max space-x-4 px-2">
              <NavItem
                icon={<Plane className="w-5 h-5" />}
                text="Flights"
                active={bookingtype === "flights"}
                onClick={() => handleTabSwitch("flights")}
              />
              <NavItem
                icon={<Hotel className="w-5 h-5" />}
                text="Hotels"
                active={bookingtype === "hotels"}
                onClick={() => handleTabSwitch("hotels")}
              />
              <NavItem icon={<HomeIcon className="w-5 h-5" />} text="Homestays" soon />
              <NavItem icon={<Umbrella className="w-5 h-5" />} text="Holiday" soon />
              <NavItem icon={<Train className="w-5 h-5" />} text="Trains" soon />
              <NavItem icon={<Bus className="w-5 h-5" />} text="Buses" soon />
              <NavItem icon={<Car className="w-5 h-5" />} text="Cabs" soon />
              <NavItem icon={<CreditCard className="w-5 h-5" />} text="Forex" soon />
              <NavItem icon={<Shield className="w-5 h-5" />} text="Insurance" soon />
            </div>
          </nav>

          {/* Search Card */}
          <div className="bg-white rounded-2xl shadow-2xl mx-auto max-w-5xl p-6 border border-slate-100">
            <div className="grid grid-cols-1 md:grid-cols-2 lg:grid-cols-12 gap-3 items-stretch">
              {bookingtype === "flights" && (
                <>
                  <div className="lg:col-span-3">
                    <SearchSelect
                      options={cityOptions}
                      placeholder="From"
                      value={from}
                      onChange={setfrom}
                      icon={<MapPin className="w-5 h-5 text-blue-500 shrink-0" />}
                      subtitle="Origin city or airport"
                    />
                  </div>
                  <div className="hidden lg:flex lg:col-span-1 items-center justify-center">
                    <Button
                      type="button"
                      variant="outline"
                      size="icon"
                      onClick={handleSwapCities}
                      title="Swap origin and destination"
                      className="rounded-full border-slate-200 hover:border-blue-500 hover:bg-blue-50 text-slate-600 hover:text-blue-600"
                    >
                      <ArrowLeftRight className="w-4 h-4" />
                    </Button>
                  </div>
                </>
              )}

              <div className={bookingtype === "flights" ? "lg:col-span-3" : "lg:col-span-4"}>
                <SearchSelect
                  options={cityOptions}
                  placeholder={bookingtype === "flights" ? "To" : "City"}
                  value={to}
                  onChange={setto}
                  icon={<MapPin className="w-5 h-5 text-blue-500 shrink-0" />}
                  subtitle={
                    bookingtype === "flights"
                      ? "Destination city or airport"
                      : "Select destination city"
                  }
                />
              </div>

              <div className={bookingtype === "flights" ? "lg:col-span-2" : "lg:col-span-3"}>
                <SearchInput
                  icon={<Calendar className="w-5 h-5 text-blue-500 shrink-0" />}
                  placeholder="Departure"
                  value={date}
                  onChange={(e: React.ChangeEvent<HTMLInputElement>) =>
                    setdate(e.target.value)
                  }
                  subtitle="Select travel date"
                  type="date"
                />
              </div>

              <div className={bookingtype === "flights" ? "lg:col-span-1" : "lg:col-span-2"}>
                <SearchInput
                  icon={<Users className="w-5 h-5 text-blue-500 shrink-0" />}
                  placeholder={bookingtype === "flights" ? "Guests" : "Guests"}
                  value={travelers.toString()}
                  onChange={(e: React.ChangeEvent<HTMLInputElement>) =>
                    settravelers(Math.max(1, parseInt(e.target.value) || 1))
                  }
                  subtitle="Travelers"
                  type="number"
                  min={1}
                />
              </div>

              <div className={bookingtype === "flights" ? "lg:col-span-2" : "lg:col-span-3"}>
                <Button
                  className="w-full h-full min-h-[60px] rounded-xl bg-gradient-to-r from-blue-600 to-indigo-600 hover:from-blue-700 hover:to-indigo-700 text-white font-bold tracking-wide shadow-md hover:shadow-lg transition-all"
                  onClick={handlesearch}
                >
                  <Search className="w-4 h-4 mr-2" />
                  SEARCH
                </Button>
              </div>
            </div>

            {/* Results Area */}
            <div className="mt-8 pt-6 border-t border-slate-100">
              <div className="flex flex-wrap items-center justify-between gap-2 mb-4">
                <div className="flex items-center space-x-2.5">
                  <h2 className="text-xl font-bold text-slate-900">
                    {hasSearched
                      ? `Search Results`
                      : bookingtype === "flights"
                      ? "Available Flights"
                      : "Available Hotels"}
                  </h2>
                  <span className="text-xs font-semibold px-2.5 py-0.5 rounded-full bg-blue-50 text-blue-700 border border-blue-100">
                    {displayedItems.length}
                  </span>
                </div>
                {hasSearched && (
                  <Button
                    type="button"
                    variant="ghost"
                    size="sm"
                    onClick={handleClearSearch}
                    className="text-slate-500 hover:text-slate-900"
                  >
                    Reset filters
                  </Button>
                )}
              </div>

              {displayedItems.length > 0 ? (
                <div className="grid grid-cols-1 md:grid-cols-2 lg:grid-cols-3 gap-4">
                  {displayedItems.map((result) => (
                    <div
                      key={result.id}
                      className="bg-white rounded-xl p-5 border border-slate-200 hover:border-blue-300 hover:shadow-lg transition-all flex flex-col justify-between"
                    >
                      {bookingtype === "flights" ? (
                        <>
                          <div>
                            <div className="flex items-center justify-between gap-2 mb-3">
                              <span className="inline-flex items-center text-xs font-semibold px-2.5 py-1 rounded-md bg-blue-50 text-blue-700">
                                <Plane className="w-3.5 h-3.5 mr-1.5" />
                                {result.flightName}
                              </span>
                              {typeof result.availableSeats === "number" && (
                                <span className="text-xs font-medium text-emerald-700 bg-emerald-50 px-2 py-0.5 rounded-full">
                                  {result.availableSeats} seats left
                                </span>
                              )}
                            </div>

                            <h3 className="font-bold text-lg text-slate-900 flex items-center gap-2 mb-3">
                              <span>{result.from}</span>
                              <ArrowRight className="w-4 h-4 text-slate-400 shrink-0" />
                              <span>{result.to}</span>
                            </h3>

                            <div className="space-y-1 text-xs text-slate-500 bg-slate-50 rounded-lg p-3">
                              <div className="flex justify-between">
                                <span className="font-medium text-slate-600">
                                  Departure:
                                </span>
                                <span>{formatDate(result.departureTime)}</span>
                              </div>
                              <div className="flex justify-between">
                                <span className="font-medium text-slate-600">
                                  Arrival:
                                </span>
                                <span>{formatDate(result.arrivalTime)}</span>
                              </div>
                            </div>
                          </div>

                          <div className="mt-4 pt-3 border-t border-slate-100 flex items-center justify-between">
                            <div>
                              <span className="text-xs text-slate-400 block">
                                Per traveler
                              </span>
                              <span className="text-xl font-extrabold text-slate-900">
                                ₹{Number(result.price || 0).toLocaleString("en-IN")}
                              </span>
                            </div>
                            <Button
                              className="bg-blue-600 hover:bg-blue-700 text-white px-5"
                              onClick={() => handlebooknow(result.id)}
                            >
                              Book Now
                            </Button>
                          </div>
                        </>
                      ) : (
                        <>
                          <div>
                            <div className="flex items-center justify-between gap-2 mb-3">
                              <span className="inline-flex items-center text-xs font-semibold px-2.5 py-1 rounded-md bg-indigo-50 text-indigo-700">
                                <Hotel className="w-3.5 h-3.5 mr-1.5" />
                                Hotel Stay
                              </span>
                              {typeof result.availableRooms === "number" && (
                                <span className="text-xs font-medium text-emerald-700 bg-emerald-50 px-2 py-0.5 rounded-full">
                                  {result.availableRooms} rooms left
                                </span>
                              )}
                            </div>

                            <h3 className="font-bold text-lg text-slate-900 mb-1">
                              {result.hotelName}
                            </h3>
                            <p className="text-sm text-slate-500 flex items-center gap-1.5 mb-3">
                              <MapPin className="w-3.5 h-3.5 text-slate-400" />
                              {result.location}
                            </p>
                            {result.amenities && (
                              <p className="text-xs text-slate-500 bg-slate-50 rounded-lg p-2.5 line-clamp-2">
                                {result.amenities}
                              </p>
                            )}
                          </div>

                          <div className="mt-4 pt-3 border-t border-slate-100 flex items-center justify-between">
                            <div>
                              <span className="text-xs text-slate-400 block">
                                Per night
                              </span>
                              <span className="text-xl font-extrabold text-slate-900">
                                ₹{Number(result.pricePerNight || 0).toLocaleString("en-IN")}
                              </span>
                            </div>
                            <Button
                              className="bg-blue-600 hover:bg-blue-700 text-white px-5"
                              onClick={() => handlebooknow(result.id)}
                            >
                              Book Now
                            </Button>
                          </div>
                        </>
                      )}
                    </div>
                  ))}
                </div>
              ) : (
                <div className="text-center py-10 px-4 bg-slate-50 rounded-xl border border-dashed border-slate-200">
                  <p className="text-slate-600 font-medium">
                    No {bookingtype} found matching your selected route.
                  </p>
                  <p className="text-xs text-slate-400 mt-1">
                    Try adjusting your cities or reset filters to browse all
                    available {bookingtype}.
                  </p>
                  {hasSearched && (
                    <Button
                      variant="outline"
                      size="sm"
                      className="mt-4"
                      onClick={handleClearSearch}
                    >
                      Show all {bookingtype}
                    </Button>
                  )}
                </div>
              )}
            </div>
          </div>

          <div className="max-w-7xl mx-auto px-4">
            {/* Offers Section */}
            <section className="my-16">
              <div className="flex items-center justify-between mb-8">
                <h2 className="text-2xl sm:text-3xl font-bold text-white">
                  Best Offers
                </h2>
                <span className="text-xs font-medium uppercase tracking-wider text-slate-300">
                  Curated Deals
                </span>
              </div>
              <div className="grid grid-cols-1 md:grid-cols-2 lg:grid-cols-3 gap-6">
                {offers.map((offer, index) => (
                  <OfferCard
                    key={index}
                    {...offer}
                    onExplore={() =>
                      scrollToSearch(offer.type as "flights" | "hotels")
                    }
                  />
                ))}
              </div>
            </section>

            {/* Collections Section */}
            <section className="my-16">
              <div className="flex justify-between items-center mb-8">
                <h2 className="text-2xl sm:text-3xl font-bold text-white">
                  Handpicked Collections for You
                </h2>
              </div>
              <div className="grid grid-cols-1 md:grid-cols-2 lg:grid-cols-3 xl:grid-cols-4 gap-6">
                {collections.map((collection, index) => (
                  <CollectionCard key={index} {...collection} />
                ))}
              </div>
            </section>

            {/* Wonders Section */}
            <section className="my-16">
              <div className="flex justify-between items-center mb-8">
                <h2 className="text-2xl sm:text-3xl font-bold text-white">
                  Unlock Lesser-Known Wonders of India
                </h2>
              </div>
              <div className="grid grid-cols-1 md:grid-cols-2 lg:grid-cols-3 xl:grid-cols-4 gap-6">
                {wonders.map((wonder, index) => (
                  <WonderCard key={index} {...wonder} />
                ))}
              </div>
            </section>

            {/* Download App Section */}
            <DownloadApp />
          </div>
        </main>
      </div>
    </div>
  );
}

const OfferCard = ({
  title,
  description,
  imageUrl,
  badge,
  onExplore,
}: any) => {
  return (
    <div className="bg-white rounded-2xl shadow-lg overflow-hidden group hover:-translate-y-1 transition-all duration-300 flex flex-col">
      <div className="relative overflow-hidden">
        <img
          src={imageUrl}
          alt={title}
          className="w-full h-48 object-cover group-hover:scale-105 transition-transform duration-300"
        />
        {badge && (
          <span className="absolute top-3 left-3 bg-slate-900/85 backdrop-blur-sm text-white text-[11px] font-bold tracking-wider px-2.5 py-1 rounded-full">
            {badge}
          </span>
        )}
      </div>
      <div className="p-5 flex-1 flex flex-col justify-between">
        <div>
          <h3 className="font-bold text-lg text-slate-900 mb-1.5">{title}</h3>
          <p className="text-slate-600 text-sm leading-relaxed">{description}</p>
        </div>
        <button
          onClick={onExplore}
          className="mt-4 w-full px-5 py-2.5 bg-blue-600 text-white text-sm font-semibold rounded-xl hover:bg-blue-700 transition-colors"
        >
          Explore Deals
        </button>
      </div>
    </div>
  );
};

const CollectionCard = ({ title, imageUrl, tag }: any) => {
  return (
    <div className="relative group cursor-pointer overflow-hidden rounded-2xl shadow-lg">
      <img
        src={imageUrl}
        alt={title}
        className="w-full h-64 object-cover transition-transform duration-300 group-hover:scale-110"
      />
      <div className="absolute inset-0 bg-gradient-to-b from-transparent via-black/20 to-black/80">
        <div className="absolute top-4 left-4">
          <span className="bg-white/95 text-slate-900 text-xs font-bold px-2.5 py-1 rounded-full shadow-sm">
            {tag}
          </span>
        </div>
        <div className="absolute bottom-4 left-4 right-4">
          <h3 className="text-white text-lg font-bold leading-snug">{title}</h3>
        </div>
      </div>
    </div>
  );
};

const DownloadApp = () => {
  return (
    <div className="bg-white/95 backdrop-blur-md p-8 rounded-2xl shadow-xl max-w-7xl mx-auto my-12 border border-white/50">
      <div className="flex flex-col md:flex-row items-center justify-between gap-6">
        <div>
          <h3 className="text-2xl font-bold text-slate-900 mb-2">
            Download the MakeMyTour App
          </h3>
          <p className="text-slate-600 mb-5">
            Get instant flight alerts, mobile-only hotel deals, and live refund
            updates on the go.
          </p>
          <div className="flex flex-wrap gap-4">
            <img
              src="https://upload.wikimedia.org/wikipedia/commons/3/3c/Download_on_the_App_Store_Badge.svg"
              alt="App Store"
              className="h-10 cursor-pointer hover:opacity-90 transition-opacity"
            />
            <img
              src="https://upload.wikimedia.org/wikipedia/commons/7/78/Google_Play_Store_badge_EN.svg"
              alt="Play Store"
              className="h-10 cursor-pointer hover:opacity-90 transition-opacity"
            />
          </div>
        </div>
        <div className="flex items-center space-x-4 bg-slate-50 p-4 rounded-xl border border-slate-200">
          <QrCode className="w-20 h-20 text-slate-800 shrink-0" />
          <p className="text-sm font-medium text-slate-600 max-w-[140px]">
            Scan QR code to download the app
          </p>
        </div>
      </div>
    </div>
  );
};

const WonderCard = ({ title, imageUrl }: any) => {
  return (
    <div className="relative group cursor-pointer overflow-hidden rounded-2xl shadow-lg">
      <img
        src={imageUrl}
        alt={title}
        className="w-full h-64 object-cover transition-transform duration-300 group-hover:scale-110"
      />
      <div className="absolute inset-0 bg-gradient-to-b from-transparent via-black/20 to-black/80">
        <div className="absolute bottom-4 left-4 right-4">
          <h3 className="text-white text-lg font-bold leading-snug">{title}</h3>
        </div>
      </div>
    </div>
  );
};

function NavItem({ icon, text, active = false, soon = false, onClick }: any) {
  return (
    <button
      type="button"
      disabled={soon}
      className={`relative flex flex-col items-center px-3 py-2 rounded-xl transition-all ${
        active
          ? "text-blue-600 bg-blue-50 font-semibold ring-1 ring-blue-200"
          : soon
          ? "text-slate-400 cursor-not-allowed"
          : "text-slate-600 hover:text-blue-600 hover:bg-slate-50"
      }`}
      onClick={onClick}
    >
      {soon && (
        <span className="text-[9px] font-semibold uppercase tracking-wider bg-slate-100 text-slate-500 px-1.5 py-0.5 rounded-full mb-0.5">
          Soon
        </span>
      )}
      {icon}
      <span className="text-xs sm:text-sm mt-1 whitespace-nowrap">{text}</span>
    </button>
  );
}

function SearchInput({
  icon,
  placeholder,
  value,
  onChange,
  subtitle,
  type = "text",
  min,
}: any) {
  return (
    <div className="border border-slate-200 rounded-xl p-3 bg-slate-50/60 hover:bg-white hover:border-blue-500 transition-colors cursor-pointer h-full flex items-center">
      <div className="flex items-center space-x-2.5 w-full">
        {icon}
        <div className="flex-1 min-w-0">
          <div className="text-xs font-medium uppercase tracking-wide text-slate-500 truncate">
            {placeholder}
          </div>
          <input
            type={type}
            min={min}
            value={value}
            onChange={onChange}
            className="font-semibold text-base text-slate-900 w-full bg-transparent outline-none"
            placeholder={placeholder}
          />
          <div className="text-xs text-slate-400 truncate">{subtitle}</div>
        </div>
      </div>
    </div>
  );
}
