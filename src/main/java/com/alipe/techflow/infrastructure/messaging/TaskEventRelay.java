package com.alipe.techflow.infrastructure.messaging;

import org.springframework.stereotype.Component;
import org.springframework.transaction.event.TransactionPhase;
import org.springframework.transaction.event.TransactionalEventListener;

/** Encaminha o evento ao publicador somente depois que a transação é confirmada. */
@Component
public class TaskEventRelay {
    private final TaskEventPublisher publisher;

    public TaskEventRelay(TaskEventPublisher publisher) {
        this.publisher = publisher;
    }

    @TransactionalEventListener(phase = TransactionPhase.AFTER_COMMIT)
    public void relay(TaskEvent event) {
        publisher.publish(event);
    }
}
