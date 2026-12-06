package dto;

import entity.*;
import java.math.BigDecimal;

/** What the Catalog Service returns for a product option. */
public record OptionInfo(Long id, Long gameId, String gameName, Platform platform, AccountType accountType,
                         BigDecimal price, boolean active, Boolean available) {}
