package com.upifraud.platform.transaction;

import java.util.List;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.bind.annotation.RequestParam;


@RestController
@RequestMapping("/api/transactions")
public class TransactionController {

    private final TransactionRepository repository;
    private final TransactionService service;

    public TransactionController(TransactionRepository repository, TransactionService service) {
        this.repository = repository;
        this.service = service;
    }

    @GetMapping
    public List<Transaction> getTransactions() {
        return repository.findAll();
    }

    @GetMapping("/search")
    public PageResponse<TransactionResponse> searchTransactions(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "100") int size,
            @RequestParam(required = false) String search,
            @RequestParam(required = false) Boolean fraud,
            @RequestParam(required = false) String riskLevel,
            @RequestParam(defaultValue = "timestamp") String sortBy,
            @RequestParam(defaultValue = "DESC") String direction) {
        return service.search(page, size, search, fraud, riskLevel, sortBy, direction);
    }

    @GetMapping("/summary")
    public TransactionSummary summary() {
        return service.summary();
    }

    @GetMapping("/{id}")
    public Transaction getTransaction(@PathVariable String id) {
        return repository.findById(id)
                .orElseThrow();
    }
}
