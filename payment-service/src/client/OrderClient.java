package client;

import dto.*;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.*;
import java.util.Map;

/** Called by service name through Eureka. */
@FeignClient(name = "order-service")
public interface OrderClient {
    @GetMapping("/internal/orders/{id}")
    OrderInfo get(@PathVariable("id") Long id);

    @PostMapping("/internal/orders/{id}/payment-processing")
    Map<String, String> paymentProcessing(@PathVariable("id") Long id);

    @PostMapping("/internal/orders/{id}/payment-result")
    Map<String, String> paymentResult(@PathVariable("id") Long id, @RequestBody PaymentResultRequest request);
}
