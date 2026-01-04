package com.ds.HotelBooking.repositories;

import com.ds.HotelBooking.entities.Room;
import com.ds.HotelBooking.enums.RoomType;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.time.LocalDate;
import java.util.List;

public interface RoomRepository extends JpaRepository<Room, Long> {

        // Query to find available rooms based on check-in/out dates and room type
        @Query("""
            SELECT r FROM Room r
            WHERE r.id NOT IN (
                SELECT b.room.id
                FROM Booking b
                WHERE :checkInDate <= b.checkOutDate
                AND :checkOutDate >= b.checkInDate
                AND b.bookingStatus IN ('BOOKED', 'CHECKED_IN')
            )
            AND (:roomType IS NULL OR r.type = :roomType)
            """)
        List<Room> findAvailableRooms(
                @Param("checkInDate") LocalDate checkInDate,
                @Param("checkOutDate") LocalDate checkOutDate,
                @Param("roomType") RoomType roomType
        );

        // Native SQL query for flexible searching across multiple room fields
        @Query(value = """
                SELECT * FROM room r
                WHERE CAST(r.room_number AS CHAR) LIKE CONCAT('%', :searchParam, '%')
                   OR LOWER(CAST(r.type AS CHAR)) LIKE LOWER(CONCAT('%', :searchParam, '%'))
                   OR CAST(r.price_per_night AS CHAR) LIKE CONCAT('%', :searchParam, '%')
                   OR CAST(r.capacity AS CHAR) LIKE CONCAT('%', :searchParam, '%')
                   OR LOWER(r.description) LIKE LOWER(CONCAT('%', :searchParam, '%'))
            """, nativeQuery = true)
        List<Room> searchRooms(@Param("searchParam") String searchParam);
}