package repository;

import entity.*;
import jakarta.persistence.LockModeType;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.*;
import org.springframework.data.repository.query.Param;
import java.time.LocalDateTime;
import java.util.Collection;
import java.util.List;

public interface InventoryItemRepository extends JpaRepository<InventoryItem, Long>, JpaSpecificationExecutor<InventoryItem> {

    /** Row-locks the first N available items so two concurrent checkouts can never get the same account (BR-02). */
    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("select i from InventoryItem i where i.productOptionId = :optionId and i.status = entity.InventoryStatus.AVAILABLE order by i.id")
    List<InventoryItem> lockAvailable(@Param("optionId") Long optionId, Pageable page);

    @Query("select i.productOptionId, count(i) from InventoryItem i where i.status = entity.InventoryStatus.AVAILABLE and i.productOptionId in :ids group by i.productOptionId")
    List<Object[]> availabilityCounts(@Param("ids") Collection<Long> ids);

    @Query("select i.status, count(i) from InventoryItem i group by i.status")
    List<Object[]> countByStatus();

    List<InventoryItem> findByReservedOrderIdAndStatus(Long orderId, InventoryStatus status);
    List<InventoryItem> findByStatusAndReservedUntilBefore(InventoryStatus status, LocalDateTime time);
}
