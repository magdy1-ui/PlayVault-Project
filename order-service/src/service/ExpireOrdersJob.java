package service;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

@Component
public class ExpireOrdersJob {
    private static final Logger log = LoggerFactory.getLogger(ExpireOrdersJob.class);
    private final OrderService service;
    public ExpireOrdersJob(OrderService service) { this.service = service; }

    @Scheduled(fixedDelay = 60_000)
    public void run() {
        int n = service.expireStaleOrders();
        if (n > 0) log.info("Expired {} unpaid orders", n);
    }
}
