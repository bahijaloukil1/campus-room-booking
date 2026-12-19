package com.example.demo.booking;

import java.time.LocalDateTime;
import org.springframework.data.jpa.repository.JpaRepository;

public interface BookingRepository extends JpaRepository<Booking, Long> {

	boolean existsByRoomIdAndStartTimeLessThanAndEndTimeGreaterThan(Long roomId, LocalDateTime slotEnd,
			LocalDateTime slotStart);

}
