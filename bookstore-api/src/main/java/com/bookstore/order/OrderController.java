package com.bookstore.order;

import com.bookstore.order.dto.CreateOrderRequest;
import com.bookstore.order.dto.OrderResponse;
import com.bookstore.order.dto.UpdateOrderRequest;
import io.github.graceman.alicemvc.annotation.AlicePermission;
import io.github.graceman.alicemvc.controller.AliceController;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * Full DTO-mode controller. Customers create/read; staff drive the lifecycle
 * with PATCH (e.g. {"status":"PAID"}), firing the partial-update hooks and the
 * state-machine checks.
 */
@RestController
@RequestMapping("/api/v1/orders")
@AlicePermission(
        list          = {"MEMBER", "LIBRARIAN", "ADMIN"},
        retrieve      = {"MEMBER", "LIBRARIAN", "ADMIN"},
        create        = {"MEMBER", "LIBRARIAN", "ADMIN"},
        update        = {"LIBRARIAN", "ADMIN"},
        partialUpdate = {"LIBRARIAN", "ADMIN"},
        delete        = {"ADMIN"}
)
public class OrderController
        extends AliceController<Order, Long, OrderResponse, CreateOrderRequest, UpdateOrderRequest> {

    public OrderController(OrderService service) {
        super(service);
    }
}