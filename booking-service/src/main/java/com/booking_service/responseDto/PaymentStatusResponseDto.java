package com.booking_service.responseDto;

import com.booking_service.enums.PaymentStatus;

public class PaymentStatusResponseDto {
    public PaymentStatus paymentStatus;


    public PaymentStatus getPaymentStatus() {
        return paymentStatus;
    }

    public void setPaymentStatus(PaymentStatus paymentStatus) {
        this.paymentStatus = paymentStatus;
    }
}
