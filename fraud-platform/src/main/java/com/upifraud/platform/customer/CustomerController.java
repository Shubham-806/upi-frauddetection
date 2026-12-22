package com.upifraud.platform.customer;

import com.upifraud.platform.transaction.PageResponse;
import com.upifraud.platform.transaction.TransactionResponse;
import com.upifraud.platform.transaction.TransactionService;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/customers")
public class CustomerController {
    private final TransactionService transactionService;

    public CustomerController(TransactionService transactionService) {
        this.transactionService = transactionService;
    }

    @GetMapping("/{customerId}/transactions")
    public PageResponse<TransactionResponse> history(
            @PathVariable String customerId,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "50") int size) {
        return transactionService.customerHistory(customerId, page, size);
    }
}
