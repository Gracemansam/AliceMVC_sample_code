package com.bookstore.order;

/** The lifecycle states an order can be in. */
public enum OrderStatus {
    PENDING,    // just created, awaiting payment
    PAID,       // paid -> stock reserved
    SHIPPED,    // dispatched to the customer
    DELIVERED,  // completed (terminal)
    CANCELLED   // cancelled (terminal); stock returned if it had been reserved
}