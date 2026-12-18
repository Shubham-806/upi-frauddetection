import pandas as pd
import numpy as np

# ============================================================
# 1. LOAD DATA
# ============================================================

transactions = pd.read_csv("data/transactions.csv")
customers = pd.read_csv("data/customers.csv")

print("Transactions loaded:", len(transactions))


# ============================================================
# 2. CONVERT TIMESTAMP
# ============================================================

transactions["timestamp"] = pd.to_datetime(
    transactions["timestamp"]
)


# ============================================================
# 3. SORT TRANSACTIONS BY CUSTOMER + TIME
# ============================================================

transactions = transactions.sort_values(
    ["customer_id", "timestamp"]
).reset_index(drop=True)


# ============================================================
# 4. CUSTOMER NORMAL SPENDING
# ============================================================

transactions = transactions.merge(
    customers[
        [
            "customer_id",
            "avg_transaction_amount"
        ]
    ],
    on="customer_id",
    how="left"
)


# ============================================================
# 5. AMOUNT RATIO
# ============================================================

transactions["amount_ratio"] = (
    transactions["amount"]
    / transactions["avg_transaction_amount"]
)


# ============================================================
# 6. TIME FEATURES
# ============================================================

transactions["hour"] = (
    transactions["timestamp"].dt.hour
)

transactions["is_night"] = (
    (transactions["hour"] < 6)
    |
    (transactions["hour"] >= 23)
).astype(int)


# ============================================================
# 7. LOCATION CHANGE
# ============================================================

transactions["location_changed"] = (
    transactions["location"]
    != transactions.groupby("customer_id")["location"]
    .transform("first")
).astype(int)


# ============================================================
# 8. TRANSACTION VELOCITY
# ============================================================

transactions["transactions_last_1h"] = (
    transactions["transactions_last_1h"]
    .fillna(0)
)


# ============================================================
# 9. FAILED ATTEMPTS
# ============================================================

transactions["failed_attempts"] = (
    transactions["failed_attempts"]
    .fillna(0)
)


# ============================================================
# 10. SELECT ML FEATURES
# ============================================================

feature_columns = [
    "amount",
    "amount_ratio",
    "new_device",
    "new_beneficiary",
    "transactions_last_1h",
    "failed_attempts",
    "location_changed",
    "hour",
    "is_night"
]

model_data = transactions[
    [
        "transaction_id",
        "customer_id",
        *feature_columns,
        "fraud",
        "fraud_type"
    ]
].copy()


# ============================================================
# 11. SAVE ML DATA
# ============================================================

model_data.to_csv(
    "data/model_data.csv",
    index=False
)


# ============================================================
# 12. SUMMARY
# ============================================================

print("\n===================================")
print("FEATURE ENGINEERING COMPLETE")
print("===================================")

print("Rows:", len(model_data))
print("Features:", len(feature_columns))

print("\nFeature columns:")
for feature in feature_columns:
    print("-", feature)

print("\nFraud distribution:")
print(
    model_data["fraud_type"].value_counts()
)

print("\nSaved:")
print("data/model_data.csv")