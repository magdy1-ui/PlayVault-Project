package dto;

import io.swagger.v3.oas.annotations.media.Schema;

@Schema(description = "Status response for password-reset OTP steps")
public record OtpResponse(
        @Schema(example = "OTP verified successfully. You may now set a new password.") String message,
        @Schema(example = "true") boolean verified) {}
