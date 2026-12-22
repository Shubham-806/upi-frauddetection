package com.upifraud.platform.transaction;

import java.util.Set;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import com.upifraud.platform.config.ResourceNotFoundException;
import com.upifraud.platform.customer.CustomerRepository;

@Service
public class TransactionService {
    private static final Set<String> SORT_FIELDS = Set.of("timestamp", "amount", "transactionId");
    private final TransactionRepository repository;
    private final CustomerRepository customerRepository;

    public TransactionService(TransactionRepository repository, CustomerRepository customerRepository) {
        this.repository = repository;
        this.customerRepository = customerRepository;
    }

    public PageResponse<TransactionResponse> search(int page, int size, String search,
            Boolean fraud, String riskLevel, String sortBy, String direction) {
        validatePage(page, size);
        if (search != null && search.length() > 100) {
            throw new IllegalArgumentException("Search must be at most 100 characters");
        }
        if (riskLevel != null && !Set.of("LOW", "MEDIUM", "HIGH").contains(riskLevel)) {
            throw new IllegalArgumentException("Unsupported risk level");
        }
        if (!SORT_FIELDS.contains(sortBy)) throw new IllegalArgumentException("Unsupported sort field");
        Sort.Direction sortDirection;
        try {
            sortDirection = Sort.Direction.fromString(direction);
        } catch (IllegalArgumentException exception) {
            throw new IllegalArgumentException("Sort direction must be ASC or DESC");
        }
        Sort stableSort = Sort.by(sortDirection, sortBy)
                .and(Sort.by(Sort.Direction.ASC, "transactionId"));
        Page<Transaction> result = repository.searchTransactions(
                search == null || search.isBlank() ? "" : search.trim(), fraud, riskLevel,
                PageRequest.of(page, size, stableSort));
        return PageResponse.from(result, result.getContent().stream()
                .map(TransactionResponse::from).toList(), sortBy, sortDirection.name());
    }

    public PageResponse<TransactionResponse> customerHistory(String customerId, int page, int size) {
        validatePage(page, size);
        if (!customerRepository.existsById(customerId)) {
            throw new ResourceNotFoundException("Customer not found: " + customerId);
        }
        Page<Transaction> result = repository.findByCustomerId(customerId,
                PageRequest.of(page, size, Sort.by(Sort.Direction.DESC, "timestamp")
                        .and(Sort.by(Sort.Direction.ASC, "transactionId"))));
        return PageResponse.from(result, result.getContent().stream()
                .map(TransactionResponse::from).toList(), "timestamp", "DESC");
    }

    public TransactionSummary summary() {
        return new TransactionSummary(repository.count(), repository.countByFraudTrue(),
                repository.countByFraudFalse());
    }

    private void validatePage(int page, int size) {
        if (page < 0) throw new IllegalArgumentException("Page must be zero or greater");
        if (size < 1 || size > 100) throw new IllegalArgumentException("Page size must be between 1 and 100");
    }
}
