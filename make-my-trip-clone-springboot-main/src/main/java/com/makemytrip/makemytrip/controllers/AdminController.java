package com.makemytrip.makemytrip.controllers;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import com.makemytrip.makemytrip.models.Users;
import com.makemytrip.makemytrip.models.Flight;
import com.makemytrip.makemytrip.models.Hotel;
import com.makemytrip.makemytrip.repositories.UserRepository;
import com.makemytrip.makemytrip.repositories.FlightRepository;
import com.makemytrip.makemytrip.repositories.HotelRepository;
import com.makemytrip.makemytrip.models.RefundStatusUpdateRequest;
import com.makemytrip.makemytrip.models.RefundSummaryDTO;
import com.makemytrip.makemytrip.services.AuthSessionService;
import com.makemytrip.makemytrip.services.BookingService;
import java.util.List;
import java.util.Optional;
@RestController
@RequestMapping("/admin")
@CrossOrigin(origins = {"http://localhost:3000", "http://127.0.0.1:3000"}, allowCredentials = "true")
public class AdminController {
    @Autowired
    private UserRepository userRepository;

    @Autowired
    private HotelRepository hotelRepository;

    @Autowired
    private FlightRepository flightRepository;

    @Autowired
    private BookingService bookingService;

    @Autowired
    private AuthSessionService authSessionService;

    @GetMapping("/users")
    public ResponseEntity<List<Users>> getallusers(){
        List<Users> users=userRepository.findAll();
        return ResponseEntity.ok(users);
    }
    @PostMapping("/flight")
    public Flight addflight(@RequestBody Flight flight){
        return flightRepository.save(flight);
    }

    @PostMapping("/hotel")
    public Hotel addhotel(@RequestBody Hotel hotel){
        return hotelRepository.save(hotel);
    }
    @PutMapping("flight/{id}")
    public ResponseEntity<Flight> editflight(@PathVariable String id, @RequestBody Flight updatedFlight){
        Optional<Flight> flightOptional=flightRepository.findById(id);
        if(flightOptional.isPresent()){
            Flight flight = flightOptional.get();
            flight.setFlightName(updatedFlight.getFlightName());
            flight.setFrom(updatedFlight.getFrom());
            flight.setTo(updatedFlight.getTo());
            flight.setDepartureTime(updatedFlight.getDepartureTime());
            flight.setArrivalTime(updatedFlight.getArrivalTime());
            flight.setPrice(updatedFlight.getPrice());
            flight.setAvailableSeats(updatedFlight.getAvailableSeats());
            flightRepository.save(flight);
            return  ResponseEntity.ok(flight);
        }
        return ResponseEntity.notFound().build();
    }
    @PutMapping("hotel/{id}")
    public ResponseEntity<Hotel> editHotel (@PathVariable String id, @RequestBody Hotel updatedHotel){
        Optional<Hotel> hotelOptional=hotelRepository.findById(id);
        if(hotelOptional.isPresent()){
            Hotel hotel = hotelOptional.get();
            hotel.sethotelName(updatedHotel.gethotelName());
            hotel.setLocation(updatedHotel.getLocation());
            hotel.setAvailableRooms(updatedHotel.getAvailableRooms());
            hotel.setPricePerNight(updatedHotel.getPricePerNight());
            hotel.setamenities((updatedHotel.getamenities()));
            hotelRepository.save(hotel);
            return ResponseEntity.ok(hotel);
            }
        return ResponseEntity.notFound().build();
    }

    @GetMapping("/refunds")
    public ResponseEntity<List<RefundSummaryDTO>> getallrefunds(
            @RequestHeader(value = "Authorization", required = false) String authHeader,
            @RequestParam(required = false) String status) {
        Users adminUser = authSessionService.authenticateAdmin(authHeader);
        List<RefundSummaryDTO> refunds = bookingService.getAllRefundsForAdmin(adminUser.getId());
        if (status != null && !status.trim().isEmpty()) {
            refunds = refunds.stream()
                    .filter(r -> status.trim().equalsIgnoreCase(r.getRefundStatus()))
                    .toList();
        }
        return ResponseEntity.ok(refunds);
    }

    @PutMapping("/refunds/{refundId}/status")
    public ResponseEntity<Users.Booking> updaterefundstatus(
            @PathVariable String refundId,
            @RequestHeader(value = "Authorization", required = false) String authHeader,
            @RequestBody RefundStatusUpdateRequest request) {
        Users adminUser = authSessionService.authenticateAdmin(authHeader);
        String status = request != null ? request.getStatus() : null;
        String note = request != null ? request.getNote() : null;
        Users.Booking updated = bookingService.updateRefundStatus(adminUser.getId(), refundId, status, note);
        return ResponseEntity.ok(updated);
    }

}