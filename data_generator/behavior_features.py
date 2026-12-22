import pandas as pd
from behavior_feature_calculator import calculate_behavior_features

# ============================================================
# 1. LOAD DATA
# ============================================================

transactions = pd.read_csv("data/transactions.csv")
customers = pd.read_csv("data/customers.csv")

transactions["timestamp"] = pd.to_datetime(
    transactions["timestamp"]
)

transactions = transactions.sort_values(
    ["customer_id", "timestamp"]
).reset_index(drop=True)


# ============================================================
# 2. CUSTOMER NORMAL AMOUNT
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
# 3. AMOUNT RATIO
# ============================================================

transactions["amount_ratio"] = (
    transactions["amount"]
    / transactions["avg_transaction_amount"]
)


# ============================================================
# 4. TIME FEATURES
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
# 5. HISTORY-BASED BEHAVIOR FEATURES
# ============================================================

# Each row uses only earlier timestamps for that customer. Equal-time
# transactions do not count as prior history in training or online inference.
behavior_features = {}
for customer_id, group in transactions.groupby("customer_id", sort=False):
    history = []
    for index, row in group.iterrows():
        average = row["avg_transaction_amount"]
        calculated = calculate_behavior_features(
            amount=float(row["amount"]),
            average_amount=None if pd.isna(average) else float(average),
            device_id=None if pd.isna(row["device_id"]) else str(row["device_id"]),
            beneficiary_id=None if pd.isna(row["beneficiary_id"]) else str(row["beneficiary_id"]),
            timestamp=row["timestamp"].to_pydatetime(),
            prior_transactions=history,
        )
        behavior_features[index] = calculated
        history.append({
            "timestamp": row["timestamp"].to_pydatetime(),
            "device_id": None if pd.isna(row["device_id"]) else str(row["device_id"]),
            "beneficiary_id": None if pd.isna(row["beneficiary_id"]) else str(row["beneficiary_id"]),
        })

for feature_name in (
    "amount_ratio", "new_device_calculated", "new_beneficiary_calculated",
    "transactions_last_1h_calculated", "transactions_last_24h_calculated",
    "time_since_last_transaction_minutes", "beneficiary_transaction_count",
):
    transactions[feature_name] = pd.Series(
        {index: values[feature_name] for index, values in behavior_features.items()}
    )


# ============================================================
# 8. PREVIOUS LOCATION
# ============================================================

transactions["location_changed_calculated"] = False

for customer_id, group in transactions.groupby("customer_id"):

    previous_location = None

    for index in group.index:

        current_location = transactions.loc[
            index,
            "location"
        ]

        if previous_location is not None:

            if current_location != previous_location:

                transactions.loc[
                    index,
                    "location_changed_calculated"
                ] = True

        previous_location = current_location


# ============================================================
# 9. PREVIOUS TRANSACTION TIME
# ============================================================

# ============================================================
# 11. CREATE FINAL ML DATASET
# ============================================================

features = [

    "amount",

    "amount_ratio",

    "new_device_calculated",

    "new_beneficiary_calculated",

    "location_changed_calculated",

    "transactions_last_1h_calculated",

    "transactions_last_24h_calculated",

    "failed_attempts",

    "hour",

    "is_night",

    "time_since_last_transaction_minutes",

    "beneficiary_transaction_count"
]


model_data = transactions[
    [
        "transaction_id",
        "customer_id",
        *features,
        "fraud",
        "fraud_type"
    ]
].copy()


# ============================================================
# 12. CLEAN MISSING VALUES
# ============================================================

model_data[
    "time_since_last_transaction_minutes"
] = model_data[
    "time_since_last_transaction_minutes"
].fillna(0)


# ============================================================
# 13. SAVE
# ============================================================

model_data.to_csv(
    "data/model_data_v2.csv",
    index=False
)


# ============================================================
# 14. SUMMARY
# ============================================================

print("\n===================================")
print("BEHAVIOR FEATURES CREATED")
print("===================================")

print("Rows:", len(model_data))

print("\nFeatures:")

for feature in features:
    print("-", feature)

print("\nSaved:")
print("data/model_data_v2.csv")

print("\nFraud distribution:")

print(
    model_data["fraud_type"].value_counts()
)
