package client;

import dto.*;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.*;
import java.util.*;

@FeignClient(name = "inventory-service")
public interface InventoryClient {
    @PostMapping("/internal/inventory/reserve")
    Map<String, Object> reserve(@RequestBody ReserveRequest request);

    @PostMapping("/internal/inventory/release/{orderId}")
    Map<String, Object> release(@PathVariable("orderId") Long orderId);

    @PostMapping("/internal/inventory/confirm/{orderId}")
    Map<String, Object> confirm(@PathVariable("orderId") Long orderId);

    @GetMapping("/internal/inventory/credentials/{orderId}")
    List<CredentialInfo> credentials(@PathVariable("orderId") Long orderId);
}
