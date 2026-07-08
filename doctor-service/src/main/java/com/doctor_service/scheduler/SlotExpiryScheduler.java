package com.doctor_service.scheduler;

import com.doctor_service.repository.TimeSlotRepository;
import com.doctor_service.service.DoctorService;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

@Component
public class SlotExpiryScheduler {
    private final DoctorService doctorService;
    private final TimeSlotRepository timeSlotRepository;

    public SlotExpiryScheduler(DoctorService doctorService,
                               TimeSlotRepository timeSlotRepository) {
        this.doctorService = doctorService;
        this.timeSlotRepository = timeSlotRepository;
    }

    @Scheduled(cron = "0 */2 * * * *")
    public void releaseBlockedSlots(){

        doctorService.releaseBlockedSlots();
        }
    @Scheduled(cron = "0 * * * * *")
    public void updateExpiredSlots(){
        doctorService.updateSlotStatus();
    }
    }

