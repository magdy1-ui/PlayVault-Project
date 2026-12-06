package repository;

import entity.*;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.*;

public interface DeliveryRepository extends JpaRepository<Delivery, Long> {
    List<Delivery> findByEmployeeIdAndStatusOrderByClaimedAtDesc(Long employeeId, DeliveryStatus status);
    Optional<Delivery> findByOrderId(Long orderId);
}
