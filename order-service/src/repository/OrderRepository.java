package repository;

import entity.*;
import jakarta.persistence.LockModeType;
import org.springframework.data.jpa.repository.*;
import org.springframework.data.repository.query.Param;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.*;

public interface OrderRepository extends JpaRepository<Order, Long> {
    List<Order> findByCustomerIdOrderByCreatedAtDesc(Long customerId);
    List<Order> findByStatusOrderByCreatedAtAsc(OrderStatus status);
    List<Order> findAllByOrderByCreatedAtDesc();
    List<Order> findByStatusInAndCreatedAtBefore(Collection<OrderStatus> statuses, LocalDateTime time);
    long countByStatusInAndCreatedAtBetween(Collection<OrderStatus> statuses, LocalDateTime from, LocalDateTime to);
    List<Order> findByStatusInAndCreatedAtBetween(Collection<OrderStatus> statuses, LocalDateTime from, LocalDateTime to);

    /** Row lock: two employees claiming the same order, or two payment callbacks, are processed one after the other. */
    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("select o from PurchaseOrder o where o.id = :id")
    Optional<Order> findForUpdate(@Param("id") Long id);

    @Query("select o.status, count(o) from PurchaseOrder o group by o.status")
    List<Object[]> countByStatus();

    @Query("select coalesce(sum(o.totalAmount), 0) from PurchaseOrder o where o.status in :statuses and o.createdAt between :from and :to")
    BigDecimal revenue(@Param("statuses") Collection<OrderStatus> statuses, @Param("from") LocalDateTime from, @Param("to") LocalDateTime to);
}
