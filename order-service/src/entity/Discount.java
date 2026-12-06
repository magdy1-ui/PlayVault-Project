package entity;

import exception.BusinessException;
import jakarta.persistence.*;
import org.springframework.http.HttpStatus;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDate;

@Entity
@Table(name = "discounts")
public class Discount {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY) private Long id;
    @Column(nullable = false, unique = true, length = 30) private String code;
    @Column(nullable = false, precision = 5, scale = 2) private BigDecimal percentage;
    @Column(name = "start_date", nullable = false) private LocalDate startDate;
    @Column(name = "end_date", nullable = false) private LocalDate endDate;
    @Column(nullable = false) private boolean active = true;

    protected Discount() {}
    public Discount(String code, BigDecimal percentage, LocalDate startDate, LocalDate endDate) {
        this.code = code; set(percentage, startDate, endDate);
    }
    public void update(String code, BigDecimal percentage, LocalDate startDate, LocalDate endDate) {
        this.code = code; set(percentage, startDate, endDate);
    }
    /** OCL: inv percentageRange: self.percentage > 0 and self.percentage <= 100   (BR-10)
     *       inv validPeriod:     self.endDate >= self.startDate */
    private void set(BigDecimal percentage, LocalDate start, LocalDate end) {
        if (percentage == null || percentage.signum() <= 0 || percentage.compareTo(BigDecimal.valueOf(100)) > 0)
            throw new BusinessException(HttpStatus.BAD_REQUEST, "Percentage must be greater than 0 and at most 100");
        if (end.isBefore(start)) throw new BusinessException(HttpStatus.BAD_REQUEST, "End date must not be before start date");
        this.percentage = percentage; this.startDate = start; this.endDate = end;
    }
    /** BR-09: active and today inside the validity period. */
    public boolean isValidOn(LocalDate d) { return active && !d.isBefore(startDate) && !d.isAfter(endDate); }

    /** OCL: context Discount::applyTo(amount) pre valid: self.isValidOn(today)
     *       post result: result = amount * percentage / 100 */
    public BigDecimal applyTo(BigDecimal amount) {
        if (!isValidOn(LocalDate.now())) throw new BusinessException(HttpStatus.CONFLICT, "Discount code is not valid right now");
        return amount.multiply(percentage).divide(BigDecimal.valueOf(100), 2, RoundingMode.HALF_UP);
    }
    public void activate() { this.active = true; }
    public void deactivate() { this.active = false; }

    public Long getId() { return id; }
    public String getCode() { return code; }
    public BigDecimal getPercentage() { return percentage; }
    public LocalDate getStartDate() { return startDate; }
    public LocalDate getEndDate() { return endDate; }
    public boolean isActive() { return active; }
}
