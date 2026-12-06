package service;

import client.UserClient;
import dto.UserContactInfo;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;

import java.util.*;

@Component
public class UserLookup {
    private static final Logger log = LoggerFactory.getLogger(UserLookup.class);
    private final UserClient client;

    public UserLookup(UserClient client) { this.client = client; }

    public Map<Long, UserContactInfo> contacts(Collection<Long> customerIds) {
        if (customerIds == null || customerIds.isEmpty()) return Map.of();
        try {
            List<Long> unique = customerIds.stream().filter(Objects::nonNull).distinct().toList();
            if (unique.isEmpty()) return Map.of();
            Map<Long, UserContactInfo> res = client.contacts(unique);
            return res == null ? Map.of() : res;
        } catch (Exception e) {
            log.warn("Could not fetch customer contacts from user-service: {}", e.getMessage());
            return Map.of();
        }
    }

    public UserContactInfo contact(Long customerId) {
        if (customerId == null) return null;
        return contacts(List.of(customerId)).get(customerId);
    }
}
