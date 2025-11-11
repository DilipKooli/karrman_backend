package com.karrman.rider.payments.repository;

import com.karrman.rider.payments.domain.Payment;
import com.karrman.rider.payments.enums.PaymentStatus;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;
import java.util.UUID;

public interface PaymentRepository extends JpaRepository<Payment, UUID> {
    Optional<Payment> findByBookingId(UUID bookingId);
    long countByStatus(PaymentStatus status);
}
