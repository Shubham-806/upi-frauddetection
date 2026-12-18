import pandas as pd
import numpy as np
from faker import Faker
from datetime import timedelta

fake = Faker("en_IN")

np.random.seed(42)
Faker.seed(42)

# ============================================================
# CONFIG
# ============================================================

NUM_CUSTOMERS = 1000
NUM_NORMAL_TRANSACTIONS = 10000
NUM_FRAUD_TRANSACTIONS = 300

cities = [
    "Jabalpur", "Bhopal", "Indore", "Delhi", "Mumbai",
    "Bengaluru", "Hyderabad", "Pune", "Jaipur", "Lucknow"
]

merchant_categories = [
    "Grocery",
    "Food",
    "Shopping",
    "Travel",
    "Utilities",
    "Entertainment",
    "Healthcare",
    "Education"
]

transaction_types = [
    "P2P",
    "P2M",
    "BILL_PAYMENT",
    "RECHARGE"
]

fraud_types = [
    "ACCOUNT_TAKEOVER",
    "NEW_DEVICE",
    "UNUSUAL_AMOUNT",
    "NEW_BENEFICIARY",
    "UNUSUAL_LOCATION",
    "TRANSACTION_BURST"
]


# ============================================================
# 1. CUSTOMERS
# ============================================================

customers = []

for i in range(NUM_CUSTOMERS):

    customers.append({
        "customer_id": f"CUST_{i+1:05d}",
        "name": fake.name(),
        "age": np.random.randint(18, 70),
        "city": np.random.choice(cities),
        "account_age_days": np.random.randint(30, 3650),

        "avg_transaction_amount": round(
            np.random.uniform(300, 5000), 2
        ),

        "usual_transaction_count": np.random.randint(1, 5)
    })

customers_df = pd.DataFrame(customers)


# ============================================================
# 2. DEVICES
# ============================================================

devices = []

for _, customer in customers_df.iterrows():

    num_devices = np.random.choice(
        [1, 2],
        p=[0.8, 0.2]
    )

    for _ in range(num_devices):

        devices.append({
            "device_id": f"DEV_{len(devices)+1:05d}",
            "customer_id": customer["customer_id"],
            "device_type": np.random.choice(["Android", "iOS"]),
            "device_age_days": np.random.randint(30, 1500)
        })

devices_df = pd.DataFrame(devices)


# ============================================================
# 3. BENEFICIARIES
# ============================================================

beneficiaries = []

for _, customer in customers_df.iterrows():

    num_beneficiaries = np.random.randint(2, 9)

    for _ in range(num_beneficiaries):

        beneficiaries.append({
            "beneficiary_id": f"BEN_{len(beneficiaries)+1:06d}",
            "customer_id": customer["customer_id"],
            "beneficiary_name": fake.name(),
            "beneficiary_city": np.random.choice(cities)
        })

beneficiaries_df = pd.DataFrame(beneficiaries)


# ============================================================
# 4. MERCHANTS
# ============================================================

merchants = []

for i in range(300):

    merchants.append({
        "merchant_id": f"MER_{i+1:05d}",
        "merchant_name": fake.company(),
        "merchant_category": np.random.choice(
            merchant_categories
        ),
        "merchant_city": np.random.choice(cities)
    })

merchants_df = pd.DataFrame(merchants)


# ============================================================
# 5. NORMAL TRANSACTIONS
# ============================================================

transactions = []

for i in range(NUM_NORMAL_TRANSACTIONS):

    customer = customers_df.sample(1).iloc[0]

    customer_id = customer["customer_id"]

    customer_devices = devices_df[
        devices_df["customer_id"] == customer_id
    ]

    customer_beneficiaries = beneficiaries_df[
        beneficiaries_df["customer_id"] == customer_id
    ]

    device = customer_devices.sample(1).iloc[0]
    beneficiary = customer_beneficiaries.sample(1).iloc[0]

    amount = max(
        50,
        np.random.normal(
            customer["avg_transaction_amount"],
            customer["avg_transaction_amount"] * 0.35
        )
    )

    # Some legitimate high-value transactions
    if np.random.random() < 0.03:

        amount = (
            customer["avg_transaction_amount"]
            * np.random.uniform(4, 10)
        )

    transactions.append({

        "transaction_id":
            f"TXN_{i+1:06d}",

        "customer_id":
            customer_id,

        "timestamp":
            fake.date_time_between(
                start_date="-30d",
                end_date="now"
            ),

        "amount":
            round(amount, 2),

        "transaction_type":
            np.random.choice(transaction_types),

        "device_id":
            device["device_id"],

        "beneficiary_id":
            beneficiary["beneficiary_id"],

        "location":
            customer["city"],

        "merchant_id":
            np.random.choice(
                merchants_df["merchant_id"]
            ),

        "new_device":
            False,

        "new_beneficiary":
            False,

        "transactions_last_1h":
            0,

        "transactions_last_24h":
            0,

        "failed_attempts":
            np.random.choice(
                [0, 1, 2],
                p=[0.75, 0.20, 0.05]
            ),

        "fraud":
            False,

        "fraud_type":
            "NONE"
    })


# ============================================================
# 6. FRAUD TRANSACTIONS
# ============================================================

transactions_per_type = (
    NUM_FRAUD_TRANSACTIONS // len(fraud_types)
)

fraud_counter = 0

for fraud_type in fraud_types:

    for _ in range(transactions_per_type):

        fraud_counter += 1

        customer = customers_df.sample(1).iloc[0]

        customer_id = customer["customer_id"]

        customer_devices = devices_df[
            devices_df["customer_id"] == customer_id
        ]

        customer_beneficiaries = beneficiaries_df[
            beneficiaries_df["customer_id"] == customer_id
        ]

        normal_device = customer_devices.sample(1).iloc[0]
        normal_beneficiary = (
            customer_beneficiaries.sample(1).iloc[0]
        )

        device_id = normal_device["device_id"]
        beneficiary_id = normal_beneficiary["beneficiary_id"]

        location = customer["city"]

        amount = (
            customer["avg_transaction_amount"]
            * np.random.uniform(1, 2)
        )

        new_device = False
        new_beneficiary = False
        failed_attempts = 0

        # ----------------------------------------------------
        # ACCOUNT TAKEOVER
        # ----------------------------------------------------

        if fraud_type == "ACCOUNT_TAKEOVER":

            device_id = (
                f"FRAUD_DEVICE_{fraud_counter:05d}"
            )

            beneficiary_id = (
                f"FRAUD_BEN_{fraud_counter:05d}"
            )

            location = np.random.choice(
                [
                    c for c in cities
                    if c != customer["city"]
                ]
            )

            amount = (
                customer["avg_transaction_amount"]
                * np.random.uniform(8, 20)
            )

            new_device = True
            new_beneficiary = True
            failed_attempts = np.random.randint(2, 6)

        # ----------------------------------------------------
        # NEW DEVICE
        # ----------------------------------------------------

        elif fraud_type == "NEW_DEVICE":

            device_id = (
                f"NEW_DEVICE_{fraud_counter:05d}"
            )

            new_device = True

            amount = (
                customer["avg_transaction_amount"]
                * np.random.uniform(2, 6)
            )

        # ----------------------------------------------------
        # UNUSUAL AMOUNT
        # ----------------------------------------------------

        elif fraud_type == "UNUSUAL_AMOUNT":

            amount = (
                customer["avg_transaction_amount"]
                * np.random.uniform(8, 20)
            )

        # ----------------------------------------------------
        # NEW BENEFICIARY
        # ----------------------------------------------------

        elif fraud_type == "NEW_BENEFICIARY":

            beneficiary_id = (
                f"NEW_BEN_{fraud_counter:05d}"
            )

            new_beneficiary = True

            amount = (
                customer["avg_transaction_amount"]
                * np.random.uniform(3, 10)
            )

        # ----------------------------------------------------
        # UNUSUAL LOCATION
        # ----------------------------------------------------

        elif fraud_type == "UNUSUAL_LOCATION":

            location = np.random.choice(
                [
                    c for c in cities
                    if c != customer["city"]
                ]
            )

            amount = (
                customer["avg_transaction_amount"]
                * np.random.uniform(2, 5)
            )

        # ----------------------------------------------------
        # TRANSACTION BURST
        # ----------------------------------------------------

        elif fraud_type == "TRANSACTION_BURST":

            # Create a base timestamp.
            burst_time = fake.date_time_between(
                start_date="-30d",
                end_date="now"
            )

            # Create several transactions close together.
            for burst_number in range(
                np.random.randint(8, 13)
            ):

                burst_amount = (
                    customer["avg_transaction_amount"]
                    * np.random.uniform(1, 3)
                )

                transactions.append({

                    "transaction_id":
                        f"FRAUD_BURST_{fraud_counter:05d}_{burst_number}",

                    "customer_id":
                        customer_id,

                    "timestamp":
                        burst_time + timedelta(
                            minutes=np.random.randint(0, 45)
                        ),

                    "amount":
                        round(burst_amount, 2),

                    "transaction_type":
                        "P2P",

                    "device_id":
                        normal_device["device_id"],

                    "beneficiary_id":
                        normal_beneficiary["beneficiary_id"],

                    "location":
                        customer["city"],

                    "merchant_id":
                        np.random.choice(
                            merchants_df["merchant_id"]
                        ),

                    "new_device":
                        False,

                    "new_beneficiary":
                        False,

                    "transactions_last_1h":
                        0,

                    "transactions_last_24h":
                        0,

                    "failed_attempts":
                        0,

                    "fraud":
                        True,

                    "fraud_type":
                        "TRANSACTION_BURST"
                })

            continue

        # ----------------------------------------------------
        # ALL OTHER FRAUD TYPES
        # ----------------------------------------------------

        transactions.append({

            "transaction_id":
                f"FRAUD_TXN_{fraud_counter:06d}",

            "customer_id":
                customer_id,

            "timestamp":
                fake.date_time_between(
                    start_date="-30d",
                    end_date="now"
                ),

            "amount":
                round(amount, 2),

            "transaction_type":
                "P2P",

            "device_id":
                device_id,

            "beneficiary_id":
                beneficiary_id,

            "location":
                location,

            "merchant_id":
                np.random.choice(
                    merchants_df["merchant_id"]
                ),

            "new_device":
                new_device,

            "new_beneficiary":
                new_beneficiary,

            "transactions_last_1h":
                0,

            "transactions_last_24h":
                0,

            "failed_attempts":
                failed_attempts,

            "fraud":
                True,

            "fraud_type":
                fraud_type
        })


# ============================================================
# 7. SAVE DATA
# ============================================================

transactions_df = pd.DataFrame(transactions)

customers_df.to_csv(
    "data/customers.csv",
    index=False
)

devices_df.to_csv(
    "data/devices.csv",
    index=False
)

beneficiaries_df.to_csv(
    "data/beneficiaries.csv",
    index=False
)

merchants_df.to_csv(
    "data/merchants.csv",
    index=False
)

transactions_df.to_csv(
    "data/transactions.csv",
    index=False
)


# ============================================================
# 8. SUMMARY
# ============================================================

print("\n===================================")
print("UPI DATA V3 GENERATED")
print("===================================")

print("Customers:", len(customers_df))
print("Devices:", len(devices_df))
print("Beneficiaries:", len(beneficiaries_df))
print("Merchants:", len(merchants_df))
print("Transactions:", len(transactions_df))

print("\nFraud distribution:")

print(
    transactions_df[
        transactions_df["fraud"] == True
    ]["fraud_type"].value_counts()
)

print("\n===================================")