package com.bookstore.loan;

import io.github.graceman.alicemvc.event.AliceCrudEvent;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.context.event.EventListener;
import org.springframework.stereotype.Component;

/**
 * SPRING EVENT LISTENER — the third hook mechanism. Fully decoupled: it never
 * references LoanService or LoanController. AliceMVC publishes an
 * {@link AliceCrudEvent} after every successful operation.
 */
@Component
public class LoanEventListener {

    private static final Logger log = LoggerFactory.getLogger(LoanEventListener.class);

    @EventListener(condition = "#event.entityClass.simpleName == 'Loan' && #event.action.name() == 'CREATE'")
    public void onLoanCreated(AliceCrudEvent<?> event) {
        // In a real system: queue a due-date reminder email / push notification.
        log.info("[NOTIFY] Reminder scheduled for loan id={}", event.getEntityId());
    }
}
