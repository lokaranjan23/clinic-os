package com.booking_service.scheduler;

import com.booking_service.service.BookingService;
import org.springframework.stereotype.Component;

@Component
public class StatusUpdateScheduler {

    private final BookingService bookingService;

    public StatusUpdateScheduler(BookingService bookingService) {
        this.bookingService = bookingService;
    }


}
