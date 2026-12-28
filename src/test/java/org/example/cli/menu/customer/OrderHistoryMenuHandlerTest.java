package org.example.cli.menu.customer;

import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.PrintStream;
import java.math.BigDecimal;
import java.nio.charset.StandardCharsets;
import java.time.LocalDateTime;
import java.util.List;
import java.util.concurrent.atomic.AtomicInteger;
import org.example.cli.ConsoleIO;
import org.example.exception.DataAccessException;
import org.example.exception.InvalidOrderStateException;
import org.example.model.entity.Order;
import org.example.model.entity.User;
import org.example.model.enums.PaymentMethod;
import org.example.model.enums.UserRole;
import org.example.model.vo.Address;
import org.example.model.vo.Money;
import org.example.model.vo.OrderItem;
import org.example.model.vo.Quantity;
import org.example.service.api.CustomerOrderUseCase;
import org.example.service.api.PaymentUseCase;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

@DisplayName("OrderHistoryMenuHandler Boundary & DataAccessException Tests")
class OrderHistoryMenuHandlerTest {

    private User customer() {
        return new User("usr-1", "Sara Customer", "sara@aut.ac.ir", "09121112233", "hash", UserRole.CUSTOMER, LocalDateTime.now());
    }

    private Order sampleOrder() {
        Money unitPrice = new Money(new BigDecimal("1000.00"), "IRR");
        Address address = new Address("addr-1", "Sara", "09121112233", "Tehran", "Tehran", "Valiasr", "1234567890", "Home", true);
        OrderItem item = new OrderItem("prod-1", "Book", unitPrice, new Quantity(1), unitPrice);
        return new Order("ord-1", "usr-1", List.of(item), address, unitPrice, Money.ZERO, Money.ZERO, unitPrice, LocalDateTime.now());
    }

    private ConsoleIO io(String script, ByteArrayOutputStream out) {
        return new ConsoleIO(
                new ByteArrayInputStream(script.getBytes(StandardCharsets.UTF_8)),
                new PrintStream(out, true, StandardCharsets.UTF_8)
        );
    }

    @Test
    @DisplayName("handleRetryPayment calls PaymentUseCase directly without redundant getOrderDetails pre-check")
    void retryPaymentDelegatesStateRuleToPaymentService() {
        Order order = sampleOrder();
        AtomicInteger detailsCalls = new AtomicInteger();
        AtomicInteger paymentCalls = new AtomicInteger();

        CustomerOrderUseCase orderUseCase = new CustomerOrderUseCase() {
            @Override
            public Order checkout(String userId, String addressId, String couponCode) {
                throw new UnsupportedOperationException();
            }

            @Override
            public boolean cancelOrder(String userId, String orderId) {
                throw new UnsupportedOperationException();
            }

            @Override
            public List<Order> getOrderHistory(String userId) {
                return List.of(order);
            }

            @Override
            public Order getOrderDetails(String userId, String orderId) {
                detailsCalls.incrementAndGet();
                return order;
            }
        };

        PaymentUseCase paymentUseCase = new PaymentUseCase() {
            @Override
            public boolean processPayment(String orderId, PaymentMethod method, boolean simulateSuccess) {
                throw new UnsupportedOperationException();
            }

            @Override
            public boolean processPayment(String userId, String orderId, PaymentMethod method, boolean simulateSuccess) {
                paymentCalls.incrementAndGet();
                assertEquals("usr-1", userId);
                assertEquals("ord-1", orderId);
                assertEquals(PaymentMethod.ONLINE_GATEWAY, method);
                assertTrue(simulateSuccess);
                throw new InvalidOrderStateException("Order 'ord-1' cannot be processed for payment because it is in status PAID");
            }
        };

        ByteArrayOutputStream out = new ByteArrayOutputStream();
        ConsoleIO console = io("2\nord-1\n0\n", out);
        OrderHistoryMenuHandler handler = new OrderHistoryMenuHandler(orderUseCase, paymentUseCase, console, console);

        handler.handleOrderHistory(customer());

        String output = out.toString(StandardCharsets.UTF_8);
        assertEquals(0, detailsCalls.get());
        assertEquals(1, paymentCalls.get());
        assertTrue(output.contains("[WARNING] Order 'ord-1' cannot be processed for payment because it is in status PAID"));
    }

    @Test
    @DisplayName("handleRetryPayment prints storage error distinctly when PaymentUseCase throws DataAccessException")
    void retryPaymentReportsStorageErrorDistinctly() {
        Order order = sampleOrder();

        CustomerOrderUseCase orderUseCase = new CustomerOrderUseCase() {
            @Override
            public Order checkout(String userId, String addressId, String couponCode) {
                throw new UnsupportedOperationException();
            }

            @Override
            public boolean cancelOrder(String userId, String orderId) {
                throw new UnsupportedOperationException();
            }

            @Override
            public List<Order> getOrderHistory(String userId) {
                return List.of(order);
            }

            @Override
            public Order getOrderDetails(String userId, String orderId) {
                throw new UnsupportedOperationException();
            }
        };

        PaymentUseCase paymentUseCase = new PaymentUseCase() {
            @Override
            public boolean processPayment(String orderId, PaymentMethod method, boolean simulateSuccess) {
                throw new UnsupportedOperationException();
            }

            @Override
            public boolean processPayment(String userId, String orderId, PaymentMethod method, boolean simulateSuccess) {
                throw new DataAccessException("Order storage unavailable");
            }
        };

        ByteArrayOutputStream out = new ByteArrayOutputStream();
        ConsoleIO console = io("2\nord-1\n0\n", out);
        OrderHistoryMenuHandler handler = new OrderHistoryMenuHandler(orderUseCase, paymentUseCase, console, console);

        handler.handleOrderHistory(customer());

        String output = out.toString(StandardCharsets.UTF_8);
        assertTrue(output.contains("Storage error while accessing order data: Order storage unavailable"));
        assertFalse(output.contains("Payment error:"));
    }

    @Test
    @DisplayName("handleOrderHistory prints storage error and exits loop when getOrderHistory throws DataAccessException")
    void orderHistoryExitsOnDataAccessException() {
        CustomerOrderUseCase orderUseCase = new CustomerOrderUseCase() {
            @Override
            public Order checkout(String userId, String addressId, String couponCode) {
                throw new UnsupportedOperationException();
            }

            @Override
            public boolean cancelOrder(String userId, String orderId) {
                throw new UnsupportedOperationException();
            }

            @Override
            public List<Order> getOrderHistory(String userId) {
                throw new DataAccessException("Database unreachable");
            }

            @Override
            public Order getOrderDetails(String userId, String orderId) {
                throw new UnsupportedOperationException();
            }
        };

        PaymentUseCase paymentUseCase = new PaymentUseCase() {
            @Override
            public boolean processPayment(String orderId, PaymentMethod method, boolean simulateSuccess) {
                throw new UnsupportedOperationException();
            }

            @Override
            public boolean processPayment(String userId, String orderId, PaymentMethod method, boolean simulateSuccess) {
                throw new UnsupportedOperationException();
            }
        };

        ByteArrayOutputStream out = new ByteArrayOutputStream();
        ConsoleIO console = io("", out);
        OrderHistoryMenuHandler handler = new OrderHistoryMenuHandler(orderUseCase, paymentUseCase, console, console);

        handler.handleOrderHistory(customer());

        String output = out.toString(StandardCharsets.UTF_8);
        assertTrue(output.contains("Storage error while accessing order data: Database unreachable"));
        assertFalse(output.contains("You have not placed any orders yet."));
    }
}
