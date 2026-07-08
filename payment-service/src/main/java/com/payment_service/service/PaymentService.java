package com.payment_service.service;

import com.payment_service.client.BookingClient;
import com.payment_service.entity.Payment;
import com.payment_service.enums.PaymentStatus;
import com.payment_service.exception.PaymentAlreadyExistsException;
import com.payment_service.exception.PaymentNotFoundException;
import com.payment_service.exception.SessionCreationException;
import com.payment_service.repository.PaymentRepository;
import com.payment_service.requestDto.BookingConfirmationRequestDto;
import com.payment_service.requestDto.CreatePaymentRequestDto;
import com.payment_service.responseDto.PaymentResponseDto;
import com.payment_service.responseDto.PaymentStatusResponseDto;
import com.payment_service.responseDto.SlotConfirmOrReleaseResponseDto;
import com.stripe.exception.StripeException;
import com.stripe.model.Event;
import com.stripe.model.EventDataObjectDeserializer;
import com.stripe.model.checkout.Session;
import com.stripe.net.Webhook;
import com.stripe.param.checkout.SessionCreateParams;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import java.time.LocalDateTime;

@Service
public class PaymentService {
    private final PaymentRepository paymentRepository;
    private final BookingClient bookingClient;
    public PaymentService(PaymentRepository paymentRepository,BookingClient bookingClient) {
        this.paymentRepository = paymentRepository;
        this.bookingClient=bookingClient;
    }
    @Value("${stripe.webhook.secret}")
    private String webhookSecret;



    public PaymentResponseDto createPayment(CreatePaymentRequestDto requestDto) throws StripeException {
        paymentRepository.findByBookingId(requestDto.getBookingId()).ifPresent(
                payment ->{
                throw new PaymentAlreadyExistsException("Payment for booking id : "+requestDto.getBookingId()
                        +" already exists");
                });

        SessionCreateParams.LineItem.PriceData.ProductData productData=
                SessionCreateParams.LineItem.PriceData.ProductData.builder()
                        .setName("DoctorAppointmentBooking")
                        .build();

        String currency = requestDto.getCurrency();

        if (currency == null || currency.isBlank()) {
            currency = "usd";
        }
        currency= currency.toLowerCase();
        SessionCreateParams.LineItem.PriceData priceData=
                SessionCreateParams.LineItem.PriceData.builder()
                        .setProductData(productData)
                        .setCurrency(currency)
                        .setUnitAmount((long)(requestDto.getAmount()*100))
                        .build();

        SessionCreateParams.LineItem lineItem=SessionCreateParams.LineItem.builder()
                .setQuantity(1L)
                .setPriceData(priceData)
                .build();

        SessionCreateParams params= SessionCreateParams.builder()
                .setMode(SessionCreateParams.Mode.PAYMENT)
                .setSuccessUrl("http://localhost:8083/api/v1/booking-response/payment-success/"+requestDto.getBookingId())
                .setCancelUrl("http://localhost:8083/api/v1/booking-response/payment-success/"+requestDto.getBookingId())
                .addLineItem(lineItem)
                .build();


        Session session;
        try{
            session= Session.create(params);
        }catch(StripeException e){
            e.printStackTrace();

            throw new SessionCreationException(
                    e.getMessage()
            );
        }

        Payment payment = new Payment();

        payment.setBookingId(requestDto.getBookingId());
        payment.setPatientId(requestDto.getPatientId());

        payment.setAmount(requestDto.getAmount());
        payment.setCurrency(currency);

        payment.setPaymentIntent(session.getPaymentIntent());
        payment.setTransactionId(session.getId());
        payment.setStatus(PaymentStatus.PENDING);

        payment.setCreatedAt(LocalDateTime.now());

        paymentRepository.save(payment);

        PaymentResponseDto responseDto=new PaymentResponseDto();

        responseDto.setPaymentId(payment.getId());
        responseDto.setStatus(payment.getStatus().name());
        responseDto.setMessage("Checkout session created successfully");
        responseDto.setCheckoutUrl(session.getUrl());

        return responseDto;
    }

    public void handleWebhook(String payload, String signature) throws Exception {

        Event event = Webhook.constructEvent(payload, signature, webhookSecret);

        System.out.println("EVENT TYPE: " + event.getType());



        if ("checkout.session.completed".equals(event.getType())) {

            EventDataObjectDeserializer deserializer = event.getDataObjectDeserializer();

            Session session = (Session) deserializer.deserializeUnsafe();

            if (session == null) {

                throw new RuntimeException("Stripe session is null");
            }

            String sessionId = session.getId();


            Payment payment = paymentRepository.findByTransactionId(sessionId)
                    .orElseThrow(() -> new RuntimeException("Payment not found"));

            payment.setStatus(PaymentStatus.SUCCESS);

            payment.setPaymentIntent(session.getPaymentIntent());

            payment.setUpdatedAt(LocalDateTime.now());

            paymentRepository.save(payment);
            BookingConfirmationRequestDto requestDto = new BookingConfirmationRequestDto();
            requestDto.setBookingId(payment.getBookingId());
            bookingClient.confirmSlot(requestDto);
        }


    }

    public PaymentStatusResponseDto getPaymentStatus(Long bookingId){
        Payment payment = paymentRepository.findByBookingId(bookingId).orElseThrow(
                ()->new PaymentNotFoundException("Payment for booking Id :"+bookingId+" not found")
        );
        PaymentStatusResponseDto responseDto= new PaymentStatusResponseDto();
        responseDto.setPaymentStatus(payment.getStatus());
        return responseDto;
    }
}