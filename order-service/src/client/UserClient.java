package client;

import dto.UserContactInfo;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.*;
import java.util.*;

@FeignClient(name = "user-service")
public interface UserClient {
    @GetMapping("/internal/users/contacts")
    Map<Long, UserContactInfo> contacts(@RequestParam("ids") List<Long> ids);
}
