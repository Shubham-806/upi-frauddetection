package com.upifraud.platform.transaction;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.util.List;
import com.upifraud.platform.customer.CustomerRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;

@ExtendWith(MockitoExtension.class)
class TransactionServiceTest {
    @Mock TransactionRepository transactions;
    @Mock CustomerRepository customers;
    private TransactionService service;

    @BeforeEach
    void setUp() {
        service = new TransactionService(transactions, customers);
    }

    @Test
    void searchReturnsStablePageEnvelopeAndForwardsFilters() {
        when(transactions.searchTransactions(eq("TX"), eq(true), eq("HIGH"), any(Pageable.class)))
                .thenReturn(new PageImpl<>(List.of(),
                        PageRequest.of(0, 25, Sort.by(Sort.Direction.DESC, "timestamp")), 0));

        PageResponse<TransactionResponse> result = service.search(
                0, 25, "TX", true, "HIGH", "timestamp", "DESC");

        assertEquals(0, result.page());
        assertEquals(25, result.size());
        assertEquals(0, result.totalElements());
        assertEquals("timestamp", result.sortBy());
        verify(transactions).searchTransactions(eq("TX"), eq(true), eq("HIGH"), any(Pageable.class));
    }

    @Test
    void invalidPageSizeIsRejected() {
        assertThrows(IllegalArgumentException.class,
                () -> service.search(0, 101, null, null, null, "timestamp", "DESC"));
    }

    @Test
    void emptySearchIsForwardedAsStringInsteadOfNull() {
        when(transactions.searchTransactions(eq(""), eq(null), eq(null), any(Pageable.class)))
                .thenReturn(new PageImpl<>(List.of()));

        service.search(0, 100, null, null, null, "timestamp", "DESC");

        verify(transactions).searchTransactions(eq(""), eq(null), eq(null), any(Pageable.class));
    }
}
