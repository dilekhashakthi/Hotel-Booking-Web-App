package com.ds.HotelBooking.controllers;

import com.ds.HotelBooking.dtos.BookingDTO;
import com.ds.HotelBooking.dtos.Response;
import com.ds.HotelBooking.services.BookingService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/bookings")
@RequiredArgsConstructor
public class BookingController {

    private final BookingService bookingService;

    @GetMapping("/all")
    @PreAuthorize(("hasAuthority('ADMIN')")) // ADMIN ALONE HAVE ACCESS TO THIS API
    public ResponseEntity<Response> getAllBookings(){
        return ResponseEntity.ok(bookingService.getAllBookings());
    }

    @PostMapping("/create")
    @PreAuthorize(("hasAuthority('ADMIN') or hasAuthority('CUSTOMER')")) // ADMIN AND CUSTOMER HAVE ACCESS TO THIS API
    public ResponseEntity<Response> createBooking(@RequestBody BookingDTO bookingDTO){
        return ResponseEntity.ok(bookingService.createBooking(bookingDTO));
    }

    @GetMapping("/{reference}")
    public ResponseEntity<Response> bookingByReferenceNo(@PathVariable String reference){
        return ResponseEntity.ok(bookingService.bookingByReferenceNo(reference));
    }

        @PutMapping("/update")
    @PreAuthorize(("hasAuthority('ADMIN')")) // ADMIN ALONE HAVE ACCESS TO THIS API
    public ResponseEntity<Response> updateBooking(@RequestBody BookingDTO bookingDTO){
        return ResponseEntity.ok(bookingService.updateBooking(bookingDTO));
    }
}
