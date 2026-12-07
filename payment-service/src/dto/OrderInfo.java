package dto;

import java.math.BigDecimal;

public record OrderInfo(Long id, Long customerId, BigDecimal totalAmount, String status) {}
