from datetime import datetime, timedelta
from typing import Any, Iterable, Mapping


def calculate_behavior_features(
    *,
    amount: float,
    average_amount: float | None,
    device_id: str | None,
    beneficiary_id: str | None,
    timestamp: datetime,
    prior_transactions: Iterable[Mapping[str, Any]],
) -> dict[str, float | int]:
    """Calculate model features from transactions strictly before the current one."""
    prior = [row for row in prior_transactions if row["timestamp"] < timestamp]
    one_hour_ago = timestamp - timedelta(hours=1)
    one_day_ago = timestamp - timedelta(hours=24)

    def in_window(row: Mapping[str, Any], start: datetime) -> bool:
        return start <= row["timestamp"] < timestamp

    previous_times = [row["timestamp"] for row in prior]
    latest_previous = max(previous_times) if previous_times else None
    beneficiary_history = sum(
        row.get("beneficiary_id") == beneficiary_id
        for row in prior
    ) if beneficiary_id is not None else 0

    return {
        "amount_ratio": amount / average_amount if average_amount and average_amount > 0 else 1.0,
        "new_device_calculated": int(
            device_id is not None and all(row.get("device_id") != device_id for row in prior)
        ),
        "new_beneficiary_calculated": int(
            beneficiary_id is not None and all(row.get("beneficiary_id") != beneficiary_id for row in prior)
        ),
        "transactions_last_1h_calculated": sum(in_window(row, one_hour_ago) for row in prior),
        "transactions_last_24h_calculated": sum(in_window(row, one_day_ago) for row in prior),
        "time_since_last_transaction_minutes": (
            (timestamp - latest_previous).total_seconds() / 60 if latest_previous else 0.0
        ),
        "beneficiary_transaction_count": beneficiary_history,
    }
