package service;

import dto.*;
import entity.Discount;
import exception.BusinessException;
import repository.DiscountRepository;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.List;

@Service
public class DiscountService {
    private final DiscountRepository repo;
    public DiscountService(DiscountRepository repo) { this.repo = repo; }

    private Discount find(Long id) { return repo.findById(id).orElseThrow(() -> new BusinessException(HttpStatus.NOT_FOUND, "Discount not found")); }

    public List<DiscountResponse> list() { return repo.findAll().stream().map(DiscountResponse::from).toList(); }

    @Transactional
    public DiscountResponse createDiscount(DiscountRequest r) {
        String code = r.code().trim().toUpperCase();
        if (repo.existsByCode(code)) throw new BusinessException(HttpStatus.CONFLICT, "Discount code already exists");
        return DiscountResponse.from(repo.save(new Discount(code, r.percentage(), r.startDate(), r.endDate())));
    }

    @Transactional
    public DiscountResponse updateDiscount(Long id, DiscountRequest r) {
        Discount d = find(id);
        String code = r.code().trim().toUpperCase();
        if (!d.getCode().equals(code) && repo.existsByCode(code)) throw new BusinessException(HttpStatus.CONFLICT, "Discount code already exists");
        d.update(code, r.percentage(), r.startDate(), r.endDate());
        return DiscountResponse.from(d);
    }

    @Transactional
    public DiscountResponse setDiscountActive(Long id, boolean active) {
        Discount d = find(id);
        if (active) d.activate(); else d.deactivate();
        return DiscountResponse.from(d);
    }

    /** Lets the checkout page tell the customer whether a code works (BR-09). */
    public DiscountResponse validateCode(String code) {
        Discount d = repo.findByCode(code.trim().toUpperCase()).orElseThrow(() -> new BusinessException(HttpStatus.NOT_FOUND, "Discount code not found"));
        if (!d.isValidOn(LocalDate.now())) throw new BusinessException(HttpStatus.CONFLICT, "Discount code is not valid right now");
        return DiscountResponse.from(d);
    }
}
