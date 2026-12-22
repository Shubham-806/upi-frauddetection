package com.upifraud.platform.transaction;

public record TransactionSummary(long totalCount, long fraudCount, long normalCount) {
}
