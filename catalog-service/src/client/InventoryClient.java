package client;

import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;
import java.util.List;
import java.util.Map;

/** Called by service NAME through Eureka (no fixed host/port). */
@FeignClient(name = "inventory-service")
public interface InventoryClient {
    @GetMapping("/internal/inventory/availability")
    Map<Long, Long> availability(@RequestParam("productOptionIds") List<Long> productOptionIds);
}
