package com.ds.HotelBooking.services.impl;

import com.ds.HotelBooking.dtos.BookingDTO;
import com.ds.HotelBooking.dtos.NotificationDTO;
import com.ds.HotelBooking.dtos.Response;
import com.ds.HotelBooking.entities.Booking;
import com.ds.HotelBooking.entities.Room;
import com.ds.HotelBooking.entities.User;
import com.ds.HotelBooking.enums.BookingStatus;
import com.ds.HotelBooking.enums.PaymentStatus;
import com.ds.HotelBooking.exceptions.InvalidBookingStateAndDateException;
import com.ds.HotelBooking.exceptions.NotFoundException;
import com.ds.HotelBooking.notifications.NotificationService;
import com.ds.HotelBooking.repositories.BookingRepository;
import com.ds.HotelBooking.repositories.RoomRepository;
import com.ds.HotelBooking.services.BookingCodeGenerator;
import com.ds.HotelBooking.services.BookingService;
import com.ds.HotelBooking.services.UserService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.modelmapper.ModelMapper;
import org.modelmapper.TypeToken;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.temporal.ChronoUnit;
import java.util.List;

@Service
@RequiredArgsConstructor
@Slf4j
public class BookingServiceImpl implements BookingService {

    private final BookingRepository bookingRepository;
    private final RoomRepository roomRepository;
    private final NotificationService notificationService;
    private final ModelMapper modelMapper;
    private final UserService userService;
    private final BookingCodeGenerator bookingCodeGenerator;

    @Override
    public Response getAllBookings() {
        List<Booking> bookingList = bookingRepository.findAll(Sort.by(Sort.Direction.DESC, "id"));
        List<BookingDTO> bookingDTOList = modelMapper.map(bookingList, new TypeToken<List<BookingDTO>>() {
        }.getType());

        for (BookingDTO bookingDTO : bookingDTOList) {
            bookingDTO.setUser(null);
            bookingDTO.setRoom(null);
        }
        return Response.builder()
                .status(200)
                .message("Success")
                .bookings(bookingDTOList)
                .build();
    }

    @Override
    public Response createBooking(BookingDTO bookingDTO) {
        User currentUser = userService.getCurrentLoggedInUser();

        Room room = roomRepository.findById(bookingDTO.getRoomId())
                .orElseThrow(() -> new NotFoundException("Room not found."));

        // VALIDATION: ENSURE CHECK IN DATE IS NOT BEFORE TODAY
        if (bookingDTO.getCheckInDate().isBefore(LocalDate.now())) {
            throw new InvalidBookingStateAndDateException("Check in date cannot be before today");
        }

        // VALIDATION: ENSURE CHECK OUT SHOULD NOT BE BEFORE CHECK IN DATE
        if (bookingDTO.getCheckOutDate().isBefore(bookingDTO.getCheckInDate())) {
            throw new InvalidBookingStateAndDateException("Check out date cannot be before check in date");
        }

        // VALIDATION: ENSURE CHECK IN DATE CANNOT BE SAME AS CHECK OUT DATE
        if (bookingDTO.getCheckInDate().isEqual(bookingDTO.getCheckOutDate())) {
            throw new InvalidBookingStateAndDateException("Check in date cannot be equal to check out date");
        }

        // VALIDATION: VALID ROOM AVAILABILITY
        boolean isAvailable = bookingRepository.isRoomAvailable(
                room.getId(),
                bookingDTO.getCheckInDate(),
                bookingDTO.getCheckOutDate()
        );
        if (!isAvailable) {
            throw new InvalidBookingStateAndDateException("Room is not available to be booked");
        }

        BigDecimal totalPrice = calculateTotalPrice(room, bookingDTO);
        String bookingReference = bookingCodeGenerator.generateBookingReference();

        // CREATE AND SAVE TO DATABASE
        Booking booking = new Booking();

        booking.setUser(currentUser);
        booking.setRoom(room);
        booking.setCheckInDate(bookingDTO.getCheckInDate());
        booking.setCheckOutDate(bookingDTO.getCheckOutDate());
        booking.setTotalPrice(totalPrice);
        booking.setBookingReference(bookingReference);
        booking.setBookingStatus(BookingStatus.BOOKED);
        booking.setPaymentStatus(PaymentStatus.PENDING);
        booking.setCreatedAt(LocalDate.now());

        bookingRepository.save(booking);

        String paymentLink = "http://localhost:4200/payment/" + bookingReference + "/" + totalPrice;
        log.info("BOOKING SUCCESSFULLY. PAYMENT LINK IS {}", paymentLink);

        // SEND EMAIL TO USER VIA MAIL
        NotificationDTO notificationDTO = NotificationDTO.builder()
                .recipient(currentUser.getEmail())
                .subject("BOOKING CONFIRMATION")
                .body(String.format("Your Booking has been created successfully.\n" +
                        " Please proceed with your payment using the payment" +
                        " link below \n%s", paymentLink))
                .bookingReference(bookingReference)
                .build();

        notificationService.sendEmail(notificationDTO);

        return Response.builder()
                .status(200)
                .message("Booking is successful")
                .booking(bookingDTO)
                .build();
    }

    @Override
    public Response bookingByReferenceNo(String bookingReferenceNo) {
        Booking booking = bookingRepository.findByBookingReference(bookingReferenceNo)
                .orElseThrow(() -> new NotFoundException("Booking Not Found"));
        BookingDTO bookingDTO = modelMapper.map(booking, BookingDTO.class);

        return Response.builder()
                .status(200)
                .message("Success")
                .booking(bookingDTO)
                .build();
    }

    @Override
    public Response updateBooking(BookingDTO bookingDTO) {

        if (bookingDTO.getId() == null) throw new NotFoundException("Booking id is required");

        Booking existingBooking = bookingRepository.findById(bookingDTO.getId())
                .orElseThrow(() -> new NotFoundException("Booking Not Found"));

        if (bookingDTO.getBookingStatus() != null) {
            existingBooking.setBookingStatus(bookingDTO.getBookingStatus());
        }

        if (bookingDTO.getPaymentStatus() != null) {
            existingBooking.setPaymentStatus(bookingDTO.getPaymentStatus());
        }

        bookingRepository.save(existingBooking);

        return Response.builder()
                .status(200)
                .message("Booking Update Successful")
                .build();
    }

    private BigDecimal calculateTotalPrice(Room room, BookingDTO bookingDTO) {
        BigDecimal pricePerNight = room.getPricePerNight();
        long days = ChronoUnit.DAYS.between(bookingDTO.getCheckInDate(), bookingDTO.getCheckOutDate());
        return pricePerNight.multiply(BigDecimal.valueOf(days));
    }
}
