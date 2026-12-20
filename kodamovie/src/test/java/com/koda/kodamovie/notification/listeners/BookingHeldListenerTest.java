package com.koda.kodamovie.notification.listeners;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.clearInvocations;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.test.context.bean.override.mockito.MockitoSpyBean;
import org.springframework.transaction.PlatformTransactionManager;
import org.springframework.transaction.support.TransactionTemplate;

import com.koda.kodamovie.booking.events.BookingHeldEvent;

@SpringBootTest
public class BookingHeldListenerTest {

    @Autowired
    private ApplicationEventPublisher eventPublisher;

    @Autowired
    private PlatformTransactionManager transactionManager;

    @MockitoSpyBean
    private BookingHeldListener listener;

    private TransactionTemplate template;

    @BeforeEach
    void setUp() {
        template = new TransactionTemplate(transactionManager);
        clearInvocations(listener);
    }

    @Test
    void shouldProcessEventAfterTransactionCommit() {

        BookingHeldEvent event = new BookingHeldEvent(1L, "BK-TEST-001");

        template.executeWithoutResult(status -> eventPublisher.publishEvent(event));

        verify(listener, times(1)).handleBookingHeld(event);
    }

    @Test
    void shouldNotProcessEventAfterTransactionRollback() {

        BookingHeldEvent event = new BookingHeldEvent(1L, "BK-TEST-002");

        template.executeWithoutResult(
                status -> {
                    eventPublisher.publishEvent(event);
                    status.setRollbackOnly();
                });

        verify(listener, never()).handleBookingHeld(any());

    }
}
