package com.glenwood.ecommerce.service;

import com.glenwood.ecommerce.dto.PaymentDTO;
import com.glenwood.ecommerce.entity.Order;
import com.glenwood.ecommerce.entity.Payment;
import com.glenwood.ecommerce.exception.InvalidPaymentException;
import com.glenwood.ecommerce.exception.OrderNotFoundException;
import com.glenwood.ecommerce.repository.OrderRepository;
import com.glenwood.ecommerce.repository.PaymentRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/**
 * Handles payment processing for orders and payment detail retrieval.
 * A successful payment automatically confirms the associated order.
 */
@Service
public class PaymentService {

    private final PaymentRepository paymentRepository;
    private final OrderRepository orderRepository;
    private final OrderService orderService;

    public PaymentService(PaymentRepository paymentRepository,
                           OrderRepository orderRepository,
                           OrderService orderService) {
        this.paymentRepository = paymentRepository;
        this.orderRepository = orderRepository;
        this.orderService = orderService;
    }

    /**
     * Processes payment for an order.
     * Validates that the order exists, is not cancelled, has no prior payment,
     * and that the payment amount matches the order total exactly.
     * On success, the order is automatically confirmed.
     */
    @Transactional
    public PaymentDTO makePayment(PaymentDTO paymentDTO) {
        Order order = orderRepository.findById(paymentDTO.getOrderId())
                .orElseThrow(() -> new OrderNotFoundException(
                        "Order not found with id: " + paymentDTO.getOrderId()));

        if (order.getStatus() == Order.OrderStatus.CANCELLED) {
            throw new InvalidPaymentException("Cannot process payment for a cancelled order");
        }

        if (paymentRepository.existsByOrder_OrderId(order.getOrderId())) {
            throw new InvalidPaymentException("Payment has already been made for this order");
        }

        if (paymentDTO.getAmount().compareTo(order.getTotalAmount()) != 0) {
            throw new InvalidPaymentException(
                    "Payment amount does not match the order total. Expected: " + order.getTotalAmount());
        }

        Payment payment = Payment.builder()
                .paymentMethod(paymentDTO.getPaymentMethod())
                .amount(paymentDTO.getAmount())
                .paymentStatus(Payment.PaymentStatus.SUCCESS)
                .order(order)
                .build();

        Payment savedPayment = paymentRepository.save(payment);

        // Order is confirmed only after successful payment
        orderService.confirmOrder(order.getOrderId());

        return mapToDTO(savedPayment);
    }

    /**
     * Retrieves payment details for a given order.
     */
    public PaymentDTO getPaymentByOrderId(Long orderId) {
        Payment payment = paymentRepository.findByOrder_OrderId(orderId)
                .orElseThrow(() -> new OrderNotFoundException(
                        "No payment found for order id: " + orderId));
        return mapToDTO(payment);
    }

    private PaymentDTO mapToDTO(Payment payment) {
        return PaymentDTO.builder()
                .paymentId(payment.getPaymentId())
                .paymentMethod(payment.getPaymentMethod())
                .amount(payment.getAmount())
                .paymentStatus(payment.getPaymentStatus().name())
                .orderId(payment.getOrder().getOrderId())
                .build();
    }
}
