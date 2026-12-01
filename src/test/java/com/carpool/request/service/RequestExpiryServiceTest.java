package com.carpool.request.service;

import com.carpool.request.entity.RequestStatus;
import com.carpool.request.repository.RequestRepository;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.LocalDateTime;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class RequestExpiryServiceTest {

    @Mock
    private RequestRepository requestRepository;

    @InjectMocks
    private RequestExpiryService requestExpiryService;

    @Test
    @DisplayName("expirePendingRequests: Transitions overdue PENDING requests to EXPIRED")
    void expirePendingRequests_TransitionsOverdueRequests() {
        when(requestRepository.bulkExpirePendingRequests(
                eq(RequestStatus.PENDING),
                eq(RequestStatus.EXPIRED),
                any(LocalDateTime.class)
        )).thenReturn(4);

        int count = requestExpiryService.expirePendingRequests();

        assertThat(count).isEqualTo(4);
        verify(requestRepository).bulkExpirePendingRequests(
                eq(RequestStatus.PENDING),
                eq(RequestStatus.EXPIRED),
                any(LocalDateTime.class)
        );
    }

    @Test
    @DisplayName("expirePendingRequests: Returns 0 when no pending requests have exceeded the SLA")
    void expirePendingRequests_NoOverdue_ReturnsZero() {
        when(requestRepository.bulkExpirePendingRequests(
                eq(RequestStatus.PENDING),
                eq(RequestStatus.EXPIRED),
                any(LocalDateTime.class)
        )).thenReturn(0);

        int count = requestExpiryService.expirePendingRequests();

        assertThat(count).isEqualTo(0);
    }
}

