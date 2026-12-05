package repository;

import entity.*;
import org.springframework.data.jpa.repository.JpaRepository;

public interface ProductOptionRepository extends JpaRepository<ProductOption, Long> {
    boolean existsByGameIdAndPlatformAndAccountType(Long gameId, Platform platform, AccountType accountType);
}
