package entity;

import exception.BusinessException;
import jakarta.persistence.*;
import org.springframework.http.HttpStatus;
import java.math.BigDecimal;
import java.time.LocalDateTime;

@Entity
@Table(name = "payments")
public class Payment {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY) private Long id;
    @Column(name = "order_id", nullable = false) private Long orderId;
    @Column(name = "transaction_reference", nullable = false, unique = true, length = 100) private String transactionReference;
    @Column(nullable = false, precision = 10, scale = 2) private BigDecimal amount;
    @Enumerated(EnumType.STRING) @Column(nullable = false, length = 20) private PaymentStatus status = PaymentStatus.PENDING;
    @Column(name = "payment_date", nullable = false) private LocalDateTime paymentDate = LocalDateTime.now();

    protected Payment() {}

    /** OCL: inv positiveAmount: self.amount > 0   (BR-12) */
    public Payment(Long orderId, String transactionReference, BigDecimal amount) {
        if (amount == null || amount.signum() <= 0) throw new BusinessException(HttpStatus.CONFLICT, "Payment amount must be greater than zero");
        this.orderId = orderId; this.transactionReference = transactionReference; this.amount = amount;
    }

    public boolean isOpen() { return status == PaymentStatus.PENDING || status == PaymentStatus.PROCESSING; }
    public boolean isFinal() { return !isOpen(); }

    private void finish(PaymentStatus s) {
        if (!isOpen()) throw new BusinessException(HttpStatus.CONFLICT, "Payment is already " + status);
        this.status = s; this.paymentDate = LocalDateTime.now();
    }
    public void markProcessing() { if (status == PaymentStatus.PENDING) status = PaymentStatus.PROCESSING; }
    /** OCL: context Payment::markSuccessful pre open: status = PENDING or PROCESSING */
    public void markSuccessful() { finish(PaymentStatus.SUCCESSFUL); }
    public void markFailed() { finish(PaymentStatus.FAILED); }
    public void markExpired() { finish(PaymentStatus.EXPIRED); }
    public void cancel() { finish(PaymentStatus.CANCELLED); }

    public Long getId() { return id; }
    public Long getOrderId() { return orderId; }
    public String getTransactionReference() { return transactionReference; }
    public BigDecimal getAmount() { return amount; }
    public PaymentStatus getStatus() { return status; }
    public LocalDateTime getPaymentDate() { return paymentDate; }
}
