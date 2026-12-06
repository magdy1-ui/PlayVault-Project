package client;

import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import java.util.Map;

/** Used to check that a product option really exists before stock is added. Resolved by name via Eureka. */
@FeignClient(name = "catalog-service")
public interface CatalogClient {
    @GetMapping("/api/product-options/{id}")
    Map<String, Object> getOption(@PathVariable("id") Long id);
}
