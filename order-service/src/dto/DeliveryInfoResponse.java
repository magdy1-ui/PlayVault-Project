package dto;

import io.swagger.v3.oas.annotations.media.Schema;
import java.time.LocalDateTime;
import java.util.List;

@Schema(description = "Delivered account credentials for FULL accounts or direct-delivery notice for PRIMARY/SECONDARY")
public record DeliveryInfoResponse(
        @Schema(example = "PV-A1B2C3D4") String orderNumber,
        @Schema(example = "2026-12-04T12:30:00") LocalDateTime deliveredAt,
        List<CredentialInfo> accounts,
        @Schema(example = "Showing Full account credentials only.") String message) {}
