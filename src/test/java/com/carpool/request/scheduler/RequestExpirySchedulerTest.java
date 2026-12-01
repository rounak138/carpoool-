package com.carpool.request.scheduler;

import com.carpool.request.service.RequestExpiryService;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class RequestExpirySchedulerTest {

    @Mock
    private RequestExpiryService requestExpiryService;

    @InjectMocks
    private RequestExpiryScheduler scheduler;

    @Test
    @DisplayName("sweepExpiredRequests: Invokes RequestExpiryService to expire overdue requests")
    void sweepExpiredRequests_InvokesService() {
        when(requestExpiryService.expirePendingRequests()).thenReturn(2);

        scheduler.sweepExpiredRequests();

        verify(requestExpiryService, times(1)).expirePendingRequests();
    }

    @Test
    @DisplayName("sweepExpiredRequests: Gracefully handles exceptions without crashing the scheduler thread")
    void sweepExpiredRequests_ExceptionHandledGracefully() {
        when(requestExpiryService.expirePendingRequests()).thenThrow(new RuntimeException("Database timeout"));

        assertDoesNotThrow(() -> scheduler.sweepExpiredRequests());
        verify(requestExpiryService, times(1)).expirePendingRequests();
    }
}

