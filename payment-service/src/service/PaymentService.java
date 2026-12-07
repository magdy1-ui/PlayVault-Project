package service;

import client.OrderClient;
import dto.*;
import entity.*;
import exception.BusinessException;
import repository.PaymentRepository;
import feign.FeignException;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.*;

@Service
public class PaymentService {

    private static final Logger log = LoggerFactory.getLogger(PaymentService.class);
    private static final List<PaymentStatus> OPEN_STATUSES = List.of(PaymentStatus.PENDING, PaymentStatus.PROCESSING);
    private static final int REFERENCE_SUFFIX_LENGTH = 8;
    private static final int PAYMENT_EXPIRY_HOURS = 1;
    private static final String SIMULATION_URL_PREFIX = "mock://pay/";

    private final PaymentRepository paymentRepository;
    private final OrderClient orderClient;

    public PaymentService(PaymentRepository paymentRepository, OrderClient orderClient) {
        this.paymentRepository = paymentRepository;
        this.orderClient = orderClient;
    }

    public PaymentResponse createPayment(Long customerId, Long orderId) {
        OrderInfo order = fetchCustomerOrder(customerId, orderId);
        ensureOrderCanBePaid(order);
        cancelOpenAttemptsForOrder(orderId);

        String merchantReference = buildMerchantReference(orderId);
        Payment payment = paymentRepository.save(new Payment(orderId, merchantReference, order.totalAmount()));

        payment.markProcessing();
        paymentRepository.save(payment);
        notifyOrderProcessing(orderId);
        return PaymentResponse.from(payment, SIMULATION_URL_PREFIX + merchantReference);
    }

    public PaymentResponse simulatePayment(Long customerId, Long paymentId, boolean isSuccess) {
        Payment payment = paymentRepository.findById(paymentId)
                .orElseThrow(() -> new BusinessException(HttpStatus.NOT_FOUND, "Payment not found"));
        fetchCustomerOrder(customerId, payment.getOrderId());
        applySimulationOutcome(payment, isSuccess);
        Payment updatedPayment = paymentRepository.findById(paymentId).orElseThrow();
        return PaymentResponse.from(updatedPayment, null);
    }

    public List<PaymentResponse> history(Long orderId, Long userId, boolean isAdmin) {
        if (!isAdmin) {
            fetchCustomerOrder(userId, orderId);
        }
        return paymentRepository.findByOrderIdOrderByIdDesc(orderId).stream()
                .map(payment -> PaymentResponse.from(payment, null))
                .toList();
    }

    public List<PaymentResponse> list(PaymentStatus status) {
        List<Payment> matchingPayments = (status == null)
                ? paymentRepository.findAllByOrderByIdDesc()
                : paymentRepository.findByStatusOrderByIdDesc(status);
        return matchingPayments.stream().map(payment -> PaymentResponse.from(payment, null)).toList();
    }

    public int updateExpired() {
        LocalDateTime cutoffTime = LocalDateTime.now().minusHours(PAYMENT_EXPIRY_HOURS);
        List<Payment> stalePayments = paymentRepository.findByStatusInAndPaymentDateBefore(OPEN_STATUSES, cutoffTime);
        for (Payment payment : stalePayments) {
            payment.markExpired();
            paymentRepository.save(payment);
        }
        return stalePayments.size();
    }

    private void applySimulationOutcome(Payment payment, boolean isSuccess) {
        if (payment.isFinal()) {
            return;
        }
        forwardPaymentOutcomeToOrderService(payment, isSuccess);
        if (isSuccess) {
            payment.markSuccessful();
        } else {
            payment.markFailed();
        }
        paymentRepository.save(payment);
    }

    private OrderInfo fetchCustomerOrder(Long customerId, Long orderId) {
        OrderInfo order = fetchOrder(orderId);
        if (!order.customerId().equals(customerId)) {
            throw new BusinessException(HttpStatus.NOT_FOUND, "Order not found");
        }
        return order;
    }

    private OrderInfo fetchOrder(Long orderId) {
        try {
            return orderClient.get(orderId);
        } catch (FeignException.NotFound ex) {
            throw new BusinessException(HttpStatus.NOT_FOUND, "Order not found");
        } catch (Exception ex) {
            throw new BusinessException(HttpStatus.SERVICE_UNAVAILABLE, "Order service is unavailable, try again later");
        }
    }

    private void ensureOrderCanBePaid(OrderInfo order) {
        if (!order.status().equals("PENDING_PAYMENT") && !order.status().equals("PAYMENT_PROCESSING")) {
            throw new BusinessException(HttpStatus.CONFLICT, "Order cannot be paid in status " + order.status());
        }
    }

    private void cancelOpenAttemptsForOrder(Long orderId) {
        for (Payment previousAttempt : paymentRepository.findByOrderIdAndStatusIn(orderId, OPEN_STATUSES)) {
            previousAttempt.cancel();
            paymentRepository.save(previousAttempt);
        }
    }

    private String buildMerchantReference(Long orderId) {
        String randomSuffix = UUID.randomUUID().toString().substring(0, REFERENCE_SUFFIX_LENGTH).toUpperCase();
        return "PV-" + orderId + "-" + randomSuffix;
    }

    private void notifyOrderProcessing(Long orderId) {
        try {
            orderClient.paymentProcessing(orderId);
        } catch (Exception ex) {
            log.warn("Could not mark order {} as processing: {}", orderId, ex.getMessage());
        }
    }

    private void forwardPaymentOutcomeToOrderService(Payment payment, boolean isSuccess) {
        try {
            orderClient.paymentResult(payment.getOrderId(), new PaymentResultRequest(isSuccess));
        } catch (FeignException.Conflict ex) {
            log.error("Order {} rejected payment result for reference {}",
                    payment.getOrderId(), payment.getTransactionReference());
            throw new BusinessException(HttpStatus.CONFLICT,
                    "Order cannot accept this payment result. Payment remains PROCESSING for reconciliation.");
        } catch (Exception ex) {
            log.error("Could not deliver payment result to order {}: {}", payment.getOrderId(), ex.getMessage());
            throw new BusinessException(HttpStatus.SERVICE_UNAVAILABLE,
                    "Order service is unavailable. Payment remains PROCESSING; retry the result later.");
        }
    }
}
