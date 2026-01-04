package com.ds.HotelBooking.exceptions;

public class InvalidBookingStateAndDateException extends RuntimeException{

    public InvalidBookingStateAndDateException(String message){
        super(message);
    }
}
