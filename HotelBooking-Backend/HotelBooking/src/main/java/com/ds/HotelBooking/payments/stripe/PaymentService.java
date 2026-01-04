package com.ds.HotelBooking.payments.stripe;

import com.ds.HotelBooking.dtos.NotificationDTO;
import com.ds.HotelBooking.dtos.Response;
import com.ds.HotelBooking.entities.Booking;
import com.ds.HotelBooking.entities.PaymentEntity;
import com.ds.HotelBooking.enums.NotificationType;
import com.ds.HotelBooking.enums.PaymentGateway;
import com.ds.HotelBooking.enums.PaymentStatus;
import com.ds.HotelBooking.exceptions.NotFoundException;
import com.ds.HotelBooking.notifications.NotificationService;
import com.ds.HotelBooking.repositories.BookingRepository;
import com.ds.HotelBooking.repositories.PaymentRepository;
import com.stripe.Stripe;
import com.stripe.model.PaymentIntent;
import com.stripe.param.PaymentIntentCreateParams;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Service
@Slf4j
@RequiredArgsConstructor
public class PaymentService {

    private final BookingRepository bookingRepository;
    private final PaymentRepository paymentRepository;
    private final NotificationService emailService;

    @Value("${stripe.api.secret.key}")
    private String secretKey;

    //We are initializing a payment, this will return a unique transaction is called secrete which
    // will be used to process, complete the payment in the frontend
    public Response initializePayment(PaymentRequest paymentRequest) {
        log.info("Inside createPaymentIntent()");
        Stripe.apiKey = secretKey;

        String bookingReference = paymentRequest.getBookingReference();

        Booking booking = bookingRepository.findByBookingReference(bookingReference)
                .orElseThrow(() -> new NotFoundException("Booking Not Found"));

        if (booking.getPaymentStatus() == PaymentStatus.COMPLETED) {
            throw new NotFoundException("Payment Already Made For This Booking");
        }

        if (booking.getTotalPrice().compareTo(paymentRequest.getAmount()) != 0) {
            throw new NotFoundException("Payment Amount Does Not Tally. Please Contact Out Customer Support Agent");
        }

        try {
            PaymentIntentCreateParams params = PaymentIntentCreateParams.builder()
                    .setAmount(paymentRequest.getAmount().multiply(BigDecimal.valueOf(100)).longValue()) // converting to cent
                    .setCurrency("usd")
                    .putMetadata("bookingReference", bookingReference)
                    .build();

            PaymentIntent intent = PaymentIntent.create(params);
            String uniqueTransactionId = intent.getClientSecret();

            return Response.builder()
                    .status(200)
                    .message("Success")
                    .transactionId(uniqueTransactionId)
                    .build();
        } catch (Exception e) {
            throw new RuntimeException("Error Creating payment unique transaction id");
        }
    }

    public void updatePaymentBooking(PaymentRequest paymentRequest) {
        log.info("inside updatePaymentBooking()");

        String bookingReference = paymentRequest.getBookingReference();

        Booking booking = bookingRepository.findByBookingReference(bookingReference)
                .orElseThrow(() -> new NotFoundException("Booking Not Found"));

        PaymentEntity payment = new PaymentEntity();
        payment.setPaymentGateway(PaymentGateway.STRIPE);
        payment.setAmount(paymentRequest.getAmount());
        payment.setTransactionId(paymentRequest.getTransactionId());
        payment.setPaymentStatus(paymentRequest.isSuccess() ? PaymentStatus.COMPLETED : PaymentStatus.FAILED);
        payment.setPaymentDate(LocalDateTime.now());
        payment.setBookingReference(bookingReference);
        payment.setUser(booking.getUser());

        if (!paymentRequest.isSuccess()) {
            payment.setFailureReason(paymentRequest.getFailureReason());
        }

        paymentRepository.save(payment); //save to our payment table

        // CREATE AND SEND NOTIFICATION VIA EMAIL
        NotificationDTO notificationDTO = NotificationDTO.builder()
                .recipient(booking.getUser().getEmail())
                .notificationType(NotificationType.EMAIL)
                .bookingReference(bookingReference)
                .build();

        if (paymentRequest.isSuccess()){
            booking.setPaymentStatus(PaymentStatus.COMPLETED);
            bookingRepository.save(booking); // Update Booking status to SUCCESS

            notificationDTO.setSubject("BOOKING PAYMENT SUCCESSFUL");
            notificationDTO.setBody("Congratulations!! Your payment for booking with reference: "
                    + bookingReference + " is successful");
            emailService.sendEmail(notificationDTO);
        }
        else {
            booking.setPaymentStatus(PaymentStatus.FAILED);
            bookingRepository.save(booking); // UPDATE THE BOOKING

            notificationDTO.setSubject("BOOKING PAYMENT FAILED");
            notificationDTO.setBody("Your payment for booking with reference: " + bookingReference
                    + " is failed with reason" + paymentRequest.getFailureReason());
            emailService.sendEmail(notificationDTO);
        }
    }
}