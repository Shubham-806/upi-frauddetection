import pandas as pd
import numpy as np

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
# 5. TRANSACTION VELOCITY
# ============================================================

# Number of previous transactions from the same customer
# within the previous 1 hour.

transactions["transactions_last_1h_calculated"] = 0

transactions["transactions_last_24h_calculated"] = 0

for customer_id, group in transactions.groupby("customer_id"):

    timestamps = group["timestamp"].values

    for i in range(len(group)):

        current_time = timestamps[i]

        one_hour_ago = (
            current_time
            - np.timedelta64(1, "h")
        )

        one_day_ago = (
            current_time
            - np.timedelta64(1, "D")
        )

        transactions.loc[
            group.index[i],
            "transactions_last_1h_calculated"
        ] = (
            (timestamps[:i] >= one_hour_ago)
            &
            (timestamps[:i] < current_time)
        ).sum()

        transactions.loc[
            group.index[i],
            "transactions_last_24h_calculated"
        ] = (
            (timestamps[:i] >= one_day_ago)
            &
            (timestamps[:i] < current_time)
        ).sum()


# ============================================================
# 6. NEW DEVICE
# ============================================================

transactions["new_device_calculated"] = False

for customer_id, group in transactions.groupby("customer_id"):

    seen_devices = set()

    for index in group.index:

        device = transactions.loc[
            index,
            "device_id"
        ]

        if device not in seen_devices:
            transactions.loc[
                index,
                "new_device_calculated"
            ] = True

        seen_devices.add(device)


# ============================================================
# 7. NEW BENEFICIARY
# ============================================================

transactions["new_beneficiary_calculated"] = False

for customer_id, group in transactions.groupby("customer_id"):

    seen_beneficiaries = set()

    for index in group.index:

        beneficiary = transactions.loc[
            index,
            "beneficiary_id"
        ]

        if beneficiary not in seen_beneficiaries:
            transactions.loc[
                index,
                "new_beneficiary_calculated"
            ] = True

        seen_beneficiaries.add(beneficiary)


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

transactions["time_since_last_transaction_minutes"] = np.nan

for customer_id, group in transactions.groupby("customer_id"):

    previous_time = None

    for index in group.index:

        current_time = transactions.loc[
            index,
            "timestamp"
        ]

        if previous_time is not None:

            difference = (
                current_time - previous_time
            ).total_seconds() / 60

            transactions.loc[
                index,
                "time_since_last_transaction_minutes"
            ] = difference

        previous_time = current_time


# ============================================================
# 10. BENEFICIARY HISTORY
# ============================================================

transactions["beneficiary_transaction_count"] = 0

for customer_id, group in transactions.groupby("customer_id"):

    beneficiary_counts = {}

    for index in group.index:

        beneficiary = transactions.loc[
            index,
            "beneficiary_id"
        ]

        previous_count = beneficiary_counts.get(
            beneficiary,
            0
        )

        transactions.loc[
            index,
            "beneficiary_transaction_count"
        ] = previous_count

        beneficiary_counts[beneficiary] = (
            previous_count + 1
        )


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