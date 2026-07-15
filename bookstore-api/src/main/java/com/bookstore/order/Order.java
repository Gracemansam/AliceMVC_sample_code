package com.bookstore.order;

import com.bookstore.common.BaseEntity;
import io.github.graceman.alicemvc.annotation.SearchField;
import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;

import java.math.BigDecimal;

/**
 * A purchase order (full DTO mode — see OrderMapper). Lombok generates the
 * getters/setters. We use @Getter/@Setter (not @Data) on JPA entities to avoid
 * equals/hashCode surprises.
 */
@Entity
@Table(name = "orders")
@Getter
@Setter
public class Order extends BaseEntity {

    @SearchField(operator = SearchField.Operator.EQUALS)
    private String customerUsername;     // set from the JWT in beforeCreate

    private Long bookId;
    private String bookTitle;            // snapshot
    private int quantity;
    private BigDecimal unitPrice;        // snapshot of the book price at order time
    private BigDecimal totalPrice;

    @SearchField(operator = SearchField.Operator.EQUALS)
    @Enumerated(EnumType.STRING)
    private OrderStatus status;

    /**
     * Holds the status BEFORE an update is applied, so a hook can validate the
     * transition (old -> new). @Transient = not stored in the database.
     */
    @Transient
    private OrderStatus previousStatus;
}