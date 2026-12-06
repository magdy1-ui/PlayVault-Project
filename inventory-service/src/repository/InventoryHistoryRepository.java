package repository;

import entity.InventoryHistory;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;

public interface InventoryHistoryRepository extends JpaRepository<InventoryHistory, Long> {
    List<InventoryHistory> findByInventoryItemIdOrderByChangedAtDesc(Long itemId);
}
