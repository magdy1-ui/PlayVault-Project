package repository;

import entity.*;
import org.springframework.data.jpa.repository.JpaRepository;
import java.time.LocalDateTime;
import java.util.*;

public interface PaymentRepository extends JpaRepository<Payment, Long> {
    Optional<Payment> findByTransactionReference(String ref);
    List<Payment> findByOrderIdOrderByIdDesc(Long orderId);
    List<Payment> findByOrderIdAndStatusIn(Long orderId, Collection<PaymentStatus> statuses);
    List<Payment> findByStatusOrderByIdDesc(PaymentStatus status);
    List<Payment> findAllByOrderByIdDesc();
    List<Payment> findByStatusInAndPaymentDateBefore(Collection<PaymentStatus> statuses, LocalDateTime time);
}
