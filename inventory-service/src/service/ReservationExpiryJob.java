package service;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

/** BR-13: reservations that were never paid are released automatically. */
@Component
public class ReservationExpiryJob {
    private static final Logger log = LoggerFactory.getLogger(ReservationExpiryJob.class);
    private final InventoryService service;
    public ReservationExpiryJob(InventoryService service) { this.service = service; }

    @Scheduled(fixedDelay = 60_000)
    public void run() {
        int n = service.releaseExpired();
        if (n > 0) log.info("Released {} expired reservations", n);
    }
}
