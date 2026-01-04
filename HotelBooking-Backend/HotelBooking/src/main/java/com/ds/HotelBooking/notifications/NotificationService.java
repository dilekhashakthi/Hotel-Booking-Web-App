package com.ds.HotelBooking.notifications;

import com.ds.HotelBooking.dtos.NotificationDTO;

public interface NotificationService {
    void sendEmail(NotificationDTO notificationDTO);
    void sendSms();
    void sendWhatsapp();
}
