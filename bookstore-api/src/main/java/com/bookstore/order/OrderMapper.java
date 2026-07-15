package com.bookstore.order;

import com.bookstore.order.dto.CreateOrderRequest;
import com.bookstore.order.dto.OrderResponse;
import com.bookstore.order.dto.UpdateOrderRequest;
import io.github.graceman.alicemvc.mapper.EntityMapper;
import org.springframework.stereotype.Component;

/**
 * Full DTO-mode mapper. Implementing EntityMapper is what switches OrderService
 * into DTO mode.
 *
 * <p>Note where the OLD status is captured: applyUpdate / applyPartialUpdate run
 * BEFORE the service's beforeUpdate hook, while {@code entity} still holds the
 * old values — so this is the right place to remember previousStatus.</p>
 */
@Component
public class OrderMapper
        implements EntityMapper<Order, OrderResponse, CreateOrderRequest, UpdateOrderRequest> {

    @Override
    public OrderResponse toResponse(Order o) {
        return new OrderResponse(
                o.getId(),
                o.getCustomerUsername(),
                o.getBookId(),
                o.getBookTitle(),
                o.getQuantity(),
                o.getUnitPrice(),
                o.getTotalPrice(),
                o.getStatus());
    }

    @Override
    public Order fromCreateRequest(CreateOrderRequest req) {
        Order o = new Order();
        o.setBookId(req.getBookId());
        o.setQuantity(req.getQuantity());
        // price/title snapshot, total, status and customer are filled in beforeCreate
        return o;
    }

    @Override
    public void applyUpdate(UpdateOrderRequest req, Order entity) {
        entity.setPreviousStatus(entity.getStatus());                 // remember OLD
        if (req.getStatus() != null) entity.setStatus(req.getStatus()); // apply NEW
    }

    @Override
    public void applyPartialUpdate(UpdateOrderRequest req, Order entity) {
        entity.setPreviousStatus(entity.getStatus());
        if (req.getStatus() != null) entity.setStatus(req.getStatus());
    }
}