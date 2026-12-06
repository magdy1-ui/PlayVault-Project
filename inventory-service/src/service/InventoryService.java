package service;

import client.CatalogClient;
import dto.*;
import entity.*;
import exception.BusinessException;
import repository.*;
import feign.FeignException;
import jakarta.persistence.criteria.Predicate;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.*;

@Service
public class InventoryService {
    private final InventoryItemRepository items;
    private final InventoryHistoryRepository history;
    private final CatalogClient catalog;
    private final long reservationMinutes;

    public InventoryService(InventoryItemRepository items, InventoryHistoryRepository history, CatalogClient catalog,
                            @Value("${reservation.minutes}") long reservationMinutes) {
        this.items = items; this.history = history; this.catalog = catalog; this.reservationMinutes = reservationMinutes;
    }

    private void log(InventoryItem item, Long orderId) { history.save(new InventoryHistory(item, orderId, item.getStatus())); }

    private InventoryItem find(Long id) {
        return items.findById(id).orElseThrow(() -> new BusinessException(HttpStatus.NOT_FOUND, "Inventory item not found"));
    }

    // ---------------- admin operations (FR-14, FR-17, FR-18, FR-38) ----------------
    @Transactional
    public ItemResponse addItem(AddItemRequest r) {
        try {
            catalog.getOption(r.productOptionId());
        } catch (FeignException.NotFound e) {
            throw new BusinessException(HttpStatus.NOT_FOUND, "Product option not found in catalog");
        } catch (Exception e) {
            throw new BusinessException(HttpStatus.SERVICE_UNAVAILABLE, "Catalog service is unavailable, try again later");
        }
        InventoryItem item = items.save(new InventoryItem(r.productOptionId(), r.accountCredentials()));
        log(item, null);
        return ItemResponse.from(item);
    }

    @Transactional
    public ItemResponse updateItem(Long id, UpdateItemRequest r) {
        InventoryItem item = find(id);
        if (!item.isAvailable()) throw new BusinessException(HttpStatus.CONFLICT, "Only available items can be edited");
        item.changeCredentials(r.accountCredentials());
        return ItemResponse.from(item);
    }

    public List<ItemResponse> list(InventoryStatus status, Long optionId) {
        Specification<InventoryItem> spec = (root, q, cb) -> {
            List<Predicate> p = new ArrayList<>();
            if (status != null) p.add(cb.equal(root.get("status"), status));
            if (optionId != null) p.add(cb.equal(root.get("productOptionId"), optionId));
            return cb.and(p.toArray(new Predicate[0]));
        };
        return items.findAll(spec).stream().map(ItemResponse::from).toList();
    }

    public List<HistoryResponse> historyOf(Long id) {
        find(id);
        return history.findByInventoryItemIdOrderByChangedAtDesc(id).stream().map(HistoryResponse::from).toList();
    }

    public Map<String, Long> summary() {
        Map<String, Long> m = new LinkedHashMap<>();
        for (InventoryStatus s : InventoryStatus.values()) m.put(s.name(), 0L);
        for (Object[] row : items.countByStatus()) m.put(((InventoryStatus) row[0]).name(), (Long) row[1]);
        return m;
    }

    // ---------------- internal operations used by other services ----------------
    public Map<Long, Long> availability(List<Long> optionIds) {
        Map<Long, Long> m = new HashMap<>();
        optionIds.forEach(id -> m.put(id, 0L));
        if (!optionIds.isEmpty())
            for (Object[] row : items.availabilityCounts(optionIds)) m.put((Long) row[0], (Long) row[1]);
        return m;
    }

    /** All-or-nothing: if any line lacks stock the whole transaction rolls back (FR-15, FR-16). */
    @Transactional
    public ReservationResponse reserve(ReserveRequest r) {
        List<InventoryItem> existing = items.findByReservedOrderIdAndStatus(r.orderId(), InventoryStatus.RESERVED);
        if (!existing.isEmpty())                       // idempotent: same order reserved twice returns the same items
            return toReservation(r.orderId(), existing);

        LocalDateTime until = LocalDateTime.now().plusMinutes(reservationMinutes);
        List<InventoryItem> reserved = new ArrayList<>();
        r.items().stream().sorted(Comparator.comparing(ReserveRequest.Line::productOptionId)).forEach(line -> {
            List<InventoryItem> locked = items.lockAvailable(line.productOptionId(), PageRequest.of(0, line.quantity()));
            // OCL: post allReserved: result.items->size() = quantity
            if (locked.size() < line.quantity())
                throw new BusinessException(HttpStatus.CONFLICT, "Not enough stock for product option " + line.productOptionId());
            for (InventoryItem it : locked) { it.reserve(r.orderId(), until); log(it, r.orderId()); reserved.add(it); }
        });
        return toReservation(r.orderId(), reserved);
    }

    private ReservationResponse toReservation(Long orderId, List<InventoryItem> list) {
        LocalDateTime until = list.stream().map(InventoryItem::getReservedUntil).filter(Objects::nonNull).findFirst().orElse(null);
        return new ReservationResponse(orderId, until,
                list.stream().map(i -> new ReservationResponse.ReservedItem(i.getId(), i.getProductOptionId())).toList());
    }

    /** Payment failed / expired / order cancelled (BR-13). Safe to call twice. */
    @Transactional
    public int releaseOrder(Long orderId) {
        List<InventoryItem> list = items.findByReservedOrderIdAndStatus(orderId, InventoryStatus.RESERVED);
        for (InventoryItem it : list) { it.release(); log(it, orderId); }
        return list.size();
    }

    /** Payment confirmed: RESERVED -> SOLD. Safe to call twice (BR-02). */
    @Transactional
    public int confirmOrder(Long orderId) {
        List<InventoryItem> list = items.findByReservedOrderIdAndStatus(orderId, InventoryStatus.RESERVED);
        if (list.isEmpty()) {
            int sold = items.findByReservedOrderIdAndStatus(orderId, InventoryStatus.SOLD).size();
            if (sold == 0) throw new BusinessException(HttpStatus.CONFLICT, "No reserved items for order " + orderId);
            return sold;
        }
        for (InventoryItem it : list) { it.markSold(); log(it, orderId); }
        return list.size();
    }

    /** Credentials of the sold items of an order; only the Order Service calls this, after delivery rules pass (FR-19). */
    public List<CredentialResponse> credentials(Long orderId) {
        List<InventoryItem> list = items.findByReservedOrderIdAndStatus(orderId, InventoryStatus.SOLD);
        if (list.isEmpty()) throw new BusinessException(HttpStatus.NOT_FOUND, "No sold items for order " + orderId);
        return list.stream().map(CredentialResponse::from).toList();
    }

    @Transactional
    public int releaseExpired() {
        List<InventoryItem> list = items.findByStatusAndReservedUntilBefore(InventoryStatus.RESERVED, LocalDateTime.now());
        for (InventoryItem it : list) { Long o = it.getReservedOrderId(); it.release(); log(it, o); }
        return list.size();
    }
}
