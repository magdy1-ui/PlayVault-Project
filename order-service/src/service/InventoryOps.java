package service;

import client.InventoryClient;
import dto.*;
import exception.BusinessException;
import feign.FeignException;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Component;
import java.util.List;

@Component
public class InventoryOps {
    private static final Logger log = LoggerFactory.getLogger(InventoryOps.class);
    private final InventoryClient client;
    public InventoryOps(InventoryClient client) { this.client = client; }

    public void reserve(Long orderId, List<ReserveRequest.Line> lines) {
        try {
            client.reserve(new ReserveRequest(orderId, lines));
        } catch (FeignException.Conflict e) {
            throw new BusinessException(HttpStatus.CONFLICT, "Some items are out of stock, please update your cart");
        } catch (Exception e) {
            throw new BusinessException(HttpStatus.SERVICE_UNAVAILABLE, "Inventory service is unavailable, try again later");
        }
    }

    /** Best effort: the inventory expiry job is the safety net if this call fails. */
    public void release(Long orderId) {
        try { client.release(orderId); } catch (Exception e) { log.warn("Could not release inventory of order {}: {}", orderId, e.getMessage()); }
    }

    public void confirm(Long orderId) {
        try {
            client.confirm(orderId);
        } catch (FeignException.Conflict e) {
            throw new BusinessException(HttpStatus.CONFLICT, "Reservation of order " + orderId + " is no longer valid");
        } catch (Exception e) {
            throw new BusinessException(HttpStatus.SERVICE_UNAVAILABLE, "Inventory service is unavailable");
        }
    }

    public List<CredentialInfo> credentials(Long orderId) {
        try {
            return client.credentials(orderId);
        } catch (Exception e) {
            throw new BusinessException(HttpStatus.SERVICE_UNAVAILABLE, "Could not load account information, try again later");
        }
    }
}
