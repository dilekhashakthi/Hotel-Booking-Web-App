package com.ds.HotelBooking.services;

import com.ds.HotelBooking.dtos.LoginRequest;
import com.ds.HotelBooking.dtos.RegistationRequest;
import com.ds.HotelBooking.dtos.Response;
import com.ds.HotelBooking.dtos.UserDTO;
import com.ds.HotelBooking.entities.User;

public interface UserService {

    Response registerUser(RegistationRequest registationRequest);
    Response loginUser(LoginRequest loginRequest);
    Response getAllUser();
    Response getOwnAccountDetails();
    User getCurrentLoggedInUser();
    Response updateOwnAccount(UserDTO userDTO);
    Response deleteOwnAccount();
    Response getMyBookingHistory();
}
