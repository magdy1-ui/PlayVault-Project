package controller;

import dto.UserContactResponse;
import repository.UserRepository;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.web.bind.annotation.*;

import java.util.*;
import java.util.stream.Collectors;

/** Service-to-service API protected by the shared internal service token. */
@RestController
@RequestMapping("/internal/users")
@Tag(name = "Internal (service-to-service)")
public class InternalUserController {
    private final UserRepository repo;
    public InternalUserController(UserRepository repo) { this.repo = repo; }

    @Operation(summary = "Batch lookup customer contact info (name, email, phone) by user IDs")
    @GetMapping("/contacts")
    public Map<Long, UserContactResponse> contacts(@RequestParam List<Long> ids) {
        if (ids == null || ids.isEmpty()) return Map.of();
        return repo.findAllById(ids).stream()
                .collect(Collectors.toMap(u -> u.getId(), UserContactResponse::from));
    }
}
