package com.prysh.payment_service.service;

import com.prysh.payment_service.dto.PaymentRequest;
import com.prysh.payment_service.dto.PaymentResponse;
import com.prysh.payment_service.entity.Payment;
import com.prysh.payment_service.enums.PaymentStatus;
import com.prysh.payment_service.exception.PaymentNotFound;
import com.prysh.payment_service.repository.PaymentRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class PaymentService {
    private final PaymentRepository paymentRepository;
    @Transactional
    public PaymentResponse createPayment(PaymentRequest request){
        Payment payment=new Payment();
        payment.setUserId(request.userId());
        payment.setOrderId(request.orderId());
        payment.setAmount(request.amount());
        payment.setPaymentMethod(request.paymentMethod());
        payment.setPaymentStatus(PaymentStatus.PENDING);
        payment.setCreatedAt(LocalDateTime.now());
        Payment savedPayment=paymentRepository.save(payment);

        return mapToResponse(savedPayment);

    }

    public PaymentResponse getPaymentById(Long id){
        Payment payment=paymentRepository.findById(id)
                .orElseThrow(()->new PaymentNotFound("Payment with id: "+id+" Not Found"));
        return mapToResponse(payment);
    }

    public List<PaymentResponse> getPaymentsByOrderId(Long orderId){
        return paymentRepository.findByOrderId(orderId)
                .stream()
                .map(this::mapToResponse)
                .toList();
    }

    @Transactional
    public PaymentResponse updatePaymentStatus(Long id,PaymentStatus status){
        Payment payment=paymentRepository.findById(id)
                .orElseThrow(()->
                        new PaymentNotFound("Payment with id: "+id+" Not Found"));
        payment.setPaymentStatus(status);
        return mapToResponse(payment);
    }

    private PaymentResponse mapToResponse(Payment payment){
        return new PaymentResponse(
                payment.getId(),
                payment.getUserId(),
                payment.getOrderId(),
                payment.getAmount(),
                payment.getPaymentMethod(),
                payment.getPaymentStatus(),
                payment.getCreatedAt()
        );
    }

}
