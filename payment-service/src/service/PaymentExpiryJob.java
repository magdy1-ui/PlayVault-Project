package service;

import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

@Component
public class PaymentExpiryJob {
    private final PaymentService service;
    public PaymentExpiryJob(PaymentService service) { this.service = service; }

    @Scheduled(fixedDelay = 300_000)
    public void run() { service.updateExpired(); }
}
