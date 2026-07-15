package com.bookstore.order.dto;

import com.bookstore.order.OrderStatus;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

/**
 * What the client sends to PUT/PATCH an order. Only the status is editable, and
 * it is nullable so the same class serves a PATCH like {"status":"PAID"}.
 */
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class UpdateOrderRequest {

    private OrderStatus status;
}