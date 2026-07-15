package com.bookstore.order;

import com.bookstore.catalog.book.Book;
import com.bookstore.catalog.book.BookRepository;
import com.bookstore.order.dto.CreateOrderRequest;
import com.bookstore.order.dto.OrderResponse;
import com.bookstore.order.dto.UpdateOrderRequest;
import io.github.graceman.alicemvc.exception.BusinessException;
import io.github.graceman.alicemvc.hook.HookContext;
import io.github.graceman.alicemvc.service.AliceService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.util.EnumSet;
import java.util.Map;
import java.util.Set;

import static com.bookstore.order.OrderStatus.*;

/**
 * THE UPDATE-HOOKS SHOWCASE (full DTO-mode version).
 *
 * <p>Same state machine as before, but now in DTO mode: the OLD status is
 * captured by {@link OrderMapper#applyUpdate} / applyPartialUpdate, and these
 * hooks validate and react to the transition.</p>
 */
@Service
public class OrderService
        extends AliceService<Order, Long, OrderResponse, CreateOrderRequest, UpdateOrderRequest> {

    private static final Logger log = LoggerFactory.getLogger(OrderService.class);

    /** The state machine: which statuses each status may move to. */
    private static final Map<OrderStatus, Set<OrderStatus>> ALLOWED = Map.of(
            PENDING,   EnumSet.of(PAID, CANCELLED),
            PAID,      EnumSet.of(SHIPPED, CANCELLED),
            SHIPPED,   EnumSet.of(DELIVERED),
            DELIVERED, EnumSet.noneOf(OrderStatus.class),   // terminal
            CANCELLED, EnumSet.noneOf(OrderStatus.class)    // terminal
    );

    private final BookRepository bookRepository;

    public OrderService(OrderRepository repository, OrderMapper mapper, BookRepository bookRepository) {
        super(repository, mapper);
        this.bookRepository = bookRepository;
    }

    // ───────── CREATE ─────────

    @Override
    protected void beforeCreate(HookContext<Order, Long> context) {
        Order order = context.getEntity();

        order.setCustomerUsername(currentUsername());

        if (order.getBookId() == null) throw new BusinessException("bookId is required");
        if (order.getQuantity() <= 0) throw new BusinessException("quantity must be at least 1");

        Book book = bookRepository.findById(order.getBookId())
                .orElseThrow(() -> new BusinessException("Book " + order.getBookId() + " does not exist"));

        order.setBookTitle(book.getTitle());
        order.setUnitPrice(book.getPrice());
        order.setTotalPrice(book.getPrice().multiply(BigDecimal.valueOf(order.getQuantity())));
        order.setStatus(PENDING);
    }

    // ───────── UPDATE (PUT) ─────────

    @Override
    protected void beforeUpdate(HookContext<Order, Long> context) { validateTransition(context); }

    @Override
    protected void afterUpdate(HookContext<Order, Long> context) { applyTransitionEffects(context); }

    // ───────── PARTIAL UPDATE (PATCH) ─────────

    @Override
    protected void beforePartialUpdate(HookContext<Order, Long> context) { validateTransition(context); }

    @Override
    protected void afterPartialUpdate(HookContext<Order, Long> context) { applyTransitionEffects(context); }

    // ───────── DELETE ─────────

    @Override
    protected void beforeDelete(HookContext<Order, Long> context) {
        OrderStatus status = context.getEntity().getStatus();
        if (status != PENDING && status != CANCELLED) {
            context.cancel("Only PENDING or CANCELLED orders can be deleted (this one is " + status + ")");
        }
    }

    @Override
    protected void afterDelete(HookContext<Order, Long> context) {
        log.info("ORDER deleted: id={}", context.getEntityId());
    }

    // ───────── shared transition logic ─────────

    private void validateTransition(HookContext<Order, Long> context) {
        Order order = context.getEntity();
        OrderStatus from = order.getPreviousStatus();
        OrderStatus to = order.getStatus();

        if (from == null || from == to) return;   // nothing changed -> allow

        if (!ALLOWED.getOrDefault(from, Set.of()).contains(to)) {
            context.cancel("Illegal status change: " + from + " -> " + to);
            return;
        }

        if (to == PAID) {
            Book book = bookRepository.findById(order.getBookId())
                    .orElseThrow(() -> new BusinessException("Book no longer exists"));
            if (book.getStock() < order.getQuantity()) {
                throw new BusinessException("Not enough stock to fulfil this order");
            }
        }

        context.setAttribute("from", from);
        context.setAttribute("to", to);
    }

    private void applyTransitionEffects(HookContext<Order, Long> context) {
        OrderStatus from = context.getAttribute("from");
        OrderStatus to = context.getAttribute("to");
        if (from == null || to == null) return;

        Order order = context.getEntity();
        switch (to) {
            case PAID -> {
                adjustStock(order.getBookId(), -order.getQuantity());
                log.info("ORDER {} PAID — reserved {}x '{}'", order.getId(), order.getQuantity(), order.getBookTitle());
            }
            case CANCELLED -> {
                if (from == PAID || from == SHIPPED) {
                    adjustStock(order.getBookId(), order.getQuantity());
                }
                log.info("ORDER {} CANCELLED (was {})", order.getId(), from);
            }
            case SHIPPED -> log.info("[NOTIFY] Order {} shipped to {}", order.getId(), order.getCustomerUsername());
            case DELIVERED -> log.info("ORDER {} delivered — complete", order.getId());
            default -> { /* PENDING: nothing to do */ }
        }
    }

    private void adjustStock(Long bookId, int delta) {
        bookRepository.findById(bookId).ifPresent(book -> {
            book.setStock(book.getStock() + delta);
            bookRepository.save(book);
        });
    }

    private String currentUsername() {
        var auth = SecurityContextHolder.getContext().getAuthentication();
        if (auth == null || auth.getName() == null) {
            throw new BusinessException("You must be logged in to place an order");
        }
        return auth.getName();
    }
}