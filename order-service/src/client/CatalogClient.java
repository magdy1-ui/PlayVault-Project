package client;

import dto.OptionInfo;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.*;

@FeignClient(name = "catalog-service")
public interface CatalogClient {
    @GetMapping("/api/product-options/{id}")
    OptionInfo getOption(@PathVariable("id") Long id);
}
