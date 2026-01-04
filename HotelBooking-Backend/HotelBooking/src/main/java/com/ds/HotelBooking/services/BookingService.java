package com.ds.HotelBooking.services;

import com.ds.HotelBooking.dtos.BookingDTO;
import com.ds.HotelBooking.dtos.Response;

public interface BookingService {
    Response getAllBookings();
    Response createBooking(BookingDTO bookingDTO);
    Response bookingByReferenceNo(String bookingReferenceNo);
    Response updateBooking(BookingDTO bookingDTO);
}
