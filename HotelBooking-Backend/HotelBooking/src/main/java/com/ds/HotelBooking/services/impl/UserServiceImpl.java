package com.ds.HotelBooking.services.impl;

import com.ds.HotelBooking.dtos.*;
import com.ds.HotelBooking.entities.Booking;
import com.ds.HotelBooking.entities.User;
import com.ds.HotelBooking.enums.UserRole;
import com.ds.HotelBooking.exceptions.InvalidCredentialException;
import com.ds.HotelBooking.exceptions.NotFoundException;
import com.ds.HotelBooking.repositories.BookingRepository;
import com.ds.HotelBooking.repositories.UserRepository;
import com.ds.HotelBooking.security.JwtUtils;
import com.ds.HotelBooking.services.UserService;
import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.modelmapper.ModelMapper;
import org.modelmapper.TypeToken;
import org.springframework.data.domain.Sort;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
@RequiredArgsConstructor
@Slf4j
public class UserServiceImpl implements UserService {

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;
    private final JwtUtils jwtUtils;
    private final ModelMapper modelMapper;
    private final BookingRepository bookingRepository;

    @Override
    public Response registerUser(RegistationRequest registationRequest) {
        log.info("INSIDE registerUser()");

        UserRole role = UserRole.CUSTOMER;

        if (registationRequest.getRole() != null) {
            role = registationRequest.getRole();
        }

        User userToSave = User.builder()
                .firstName(registationRequest.getFirstName())
                .lastName(registationRequest.getLastName())
                .email(registationRequest.getEmail())
                .password(passwordEncoder.encode(registationRequest.getPassword()))
                .phoneNumber(registationRequest.getPhoneNumber())
                .role(role)
                .active(true)
                .build();

        userRepository.save(userToSave);

        return Response.builder()
                .status(200)
                .message("User registered successfully...")
                .build();
    }

    @Override
    public Response loginUser(LoginRequest loginRequest) {
        log.info("INSIDE loginUser()");

        User user = userRepository.findByEmail(loginRequest.getEmail())
                .orElseThrow(() -> new NotFoundException("Email Not Found"));
        if (!passwordEncoder.matches(loginRequest.getPassword(), user.getPassword())) {
            throw new InvalidCredentialException("Password doe not match");
        }

        String token = jwtUtils.generateToken(user.getEmail());

        return Response.builder()
                .status(200)
                .message("User login successfully.")
                .role(user.getRole())
                .token(token)
                .active(user.getActive())
                .expirationTime("6 month")
                .build();
    }

    @Override
    public Response getAllUser() {
        log.info("INSIDE getAllUser()");

        List<User> users = userRepository.findAll(Sort.by(Sort.Direction.DESC, "id"));

        List<UserDTO> userDTOList = modelMapper.map(users, new TypeToken<List<UserDTO>>() {
        }.getType());
        return Response.builder()
                .status(200)
                .message("Success")
                .users(userDTOList)
                .build();
    }

    @Override
    public Response getOwnAccountDetails() {
        log.info("INSIDE getOwnAccountDetails()");

        String email = SecurityContextHolder.getContext().getAuthentication().getName();
        User user = userRepository.findByEmail(email)
                .orElseThrow(() -> new NotFoundException("User not found"));

        UserDTO userDTO = modelMapper.map(user, UserDTO.class);

        return Response.builder()
                .status(200)
                .message("Success")
                .user(userDTO)
                .build();
    }

    @Override
    public User getCurrentLoggedInUser() {
        log.info("INSIDE getCurrentLoggedInUser()");

        String email = SecurityContextHolder.getContext().getAuthentication().getName();
        return userRepository.findByEmail(email)
                .orElseThrow(() -> new NotFoundException("User not found"));
    }

    @Override
    public Response updateOwnAccount(UserDTO userDTO) {
        log.info("INSIDE updateOwnAccount()");

        User existingUser = getCurrentLoggedInUser();

        if (userDTO.getEmail() != null) existingUser.setEmail(userDTO.getEmail());
        if (userDTO.getFirstName() != null) existingUser.setFirstName(userDTO.getFirstName());
        if (userDTO.getLastName() != null) existingUser.setLastName(userDTO.getLastName());
        if (userDTO.getPhoneNumber() != null) existingUser.setPhoneNumber(userDTO.getPhoneNumber());

        if (userDTO.getPassword() != null && !userDTO.getPassword().isEmpty()) {
            existingUser.setPassword(passwordEncoder.encode(userDTO.getPassword()));
        }

        userRepository.save(existingUser);

        return Response.builder()
                .status(200)
                .message("User Update Successfully")
                .build();
    }

    @Override
    public Response deleteOwnAccount() {
        log.info("INSIDE deleteOwnAccount()");

        User currentUser = getCurrentLoggedInUser();

        userRepository.delete(currentUser);

        return Response.builder()
                .status(200)
                .message("User Deleted Successfully")
                .build();
    }

    @Override
    public Response getMyBookingHistory() {
        log.info("INSIDE getMyBookingHistory()");

        User currentUser = getCurrentLoggedInUser();

        List<Booking> bookingList = bookingRepository.findByUserId(currentUser.getId());
        List<BookingDTO> bookingDTOList = modelMapper.map(bookingList, new TypeToken<List<BookingDTO>>() {
        }.getType());
        return Response.builder()
                .status(200)
                .message("Success")
                .bookings(bookingDTOList)
                .build();
    }
}
