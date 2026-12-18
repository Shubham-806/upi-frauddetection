import pandas as pd
import psycopg2


DB_CONFIG = {
    "host": "localhost",
    "port": 5432,
    "database": "upi_fraud",
    "user": "postgres",
    "password": "postgres"
}


def get_connection():
    return psycopg2.connect(**DB_CONFIG)


def load_customers(cursor):
    df = pd.read_csv("data/customers.csv")

    for _, row in df.iterrows():
        cursor.execute(
            """
            INSERT INTO customers (
                customer_id,
                name,
                age,
                city,
                account_age_days,
                avg_transaction_amount,
                usual_transaction_count
            )
            VALUES (%s, %s, %s, %s, %s, %s, %s)
            ON CONFLICT (customer_id) DO NOTHING
            """,
            (
                row["customer_id"],
                row["name"],
                row["age"],
                row["city"],
                row["account_age_days"],
                row["avg_transaction_amount"],
                row["usual_transaction_count"]
            )
        )

    print(f"Customers loaded: {len(df)}")


def load_devices(cursor):
    devices = pd.read_csv("data/devices.csv")
    transactions = pd.read_csv("data/transactions.csv")

    # Find devices that appear in transactions
    # but are missing from devices.csv
    existing_devices = set(devices["device_id"])

    transaction_devices = transactions[
        ["device_id", "customer_id"]
    ].dropna().drop_duplicates()

    missing_devices = transaction_devices[
        ~transaction_devices["device_id"].isin(existing_devices)
    ]

    # Add missing devices to the device dataset
    if len(missing_devices) > 0:
        devices = pd.concat(
            [
                devices,
                missing_devices.assign(device_type="fraud_simulated")
            ],
            ignore_index=True
        )

    for _, row in devices.iterrows():
        cursor.execute(
            """
            INSERT INTO devices (
                device_id,
                customer_id,
                device_type
            )
            VALUES (%s, %s, %s)
            ON CONFLICT (device_id) DO NOTHING
            """,
            (
                row["device_id"],
                row["customer_id"],
                row.get("device_type", "mobile")
            )
        )

    print(f"Devices loaded: {len(devices)}")

    if len(missing_devices) > 0:
        print(f"Missing fraud/simulated devices added: {len(missing_devices)}")
def load_beneficiaries(cursor):
    beneficiaries = pd.read_csv("data/beneficiaries.csv")
    transactions = pd.read_csv("data/transactions.csv")

    # Find beneficiaries used by transactions
    # but missing from beneficiaries.csv
    existing_beneficiaries = set(
        beneficiaries["beneficiary_id"]
    )

    transaction_beneficiaries = transactions[
        ["beneficiary_id", "customer_id"]
    ].dropna().drop_duplicates()

    missing_beneficiaries = transaction_beneficiaries[
        ~transaction_beneficiaries["beneficiary_id"].isin(
            existing_beneficiaries
        )
    ]

    # Add missing simulated fraud beneficiaries
    if len(missing_beneficiaries) > 0:
        beneficiaries = pd.concat(
            [
                beneficiaries,
                missing_beneficiaries.assign(
                    beneficiary_type="fraud_simulated"
                )
            ],
            ignore_index=True
        )

    for _, row in beneficiaries.iterrows():
        cursor.execute(
            """
            INSERT INTO beneficiaries (
                beneficiary_id,
                customer_id,
                beneficiary_type
            )
            VALUES (%s, %s, %s)
            ON CONFLICT (beneficiary_id) DO NOTHING
            """,
            (
                row["beneficiary_id"],
                row["customer_id"],
                row.get("beneficiary_type", "P2P")
            )
        )

    print(f"Beneficiaries loaded: {len(beneficiaries)}")

    if len(missing_beneficiaries) > 0:
        print(
            f"Missing fraud/simulated beneficiaries added: "
            f"{len(missing_beneficiaries)}"
        )

def load_merchants(cursor):
    df = pd.read_csv("data/merchants.csv")

    for _, row in df.iterrows():
        cursor.execute(
            """
            INSERT INTO merchants (
                merchant_id,
                merchant_category,
                city
            )
            VALUES (%s, %s, %s)
            ON CONFLICT (merchant_id) DO NOTHING
            """,
            (
                row["merchant_id"],
                row["merchant_category"],
                row["merchant_city"]
            )
        )

    print(f"Merchants loaded: {len(df)}")

def load_transactions(cursor):
    df = pd.read_csv("data/transactions.csv")

    for _, row in df.iterrows():
        cursor.execute(
            """
            INSERT INTO transactions (
                transaction_id,
                customer_id,
                device_id,
                beneficiary_id,
                merchant_id,
                amount,
                transaction_type,
                city,
                timestamp,
                failed_attempts,
                fraud,
                fraud_type
            )
            VALUES (
                %s, %s, %s, %s, %s, %s, %s,
                %s, %s, %s, %s, %s
            )
            ON CONFLICT (transaction_id) DO NOTHING
            """,
            (
                row["transaction_id"],
                row["customer_id"],
                row.get("device_id"),
                row.get("beneficiary_id"),
                row.get("merchant_id"),
                row["amount"],
                row["transaction_type"],
                row["location"],
                row["timestamp"],
                row["failed_attempts"],
                bool(row["fraud"]),
                row.get("fraud_type")
            )
        )

    print(f"Transactions loaded: {len(df)}")


def main():

    connection = get_connection()
    cursor = connection.cursor()

    try:
        load_customers(cursor)
        load_devices(cursor)
        load_beneficiaries(cursor)
        load_merchants(cursor)
        load_transactions(cursor)

        connection.commit()

        print("\nAll data loaded successfully!")

    except Exception as e:
        connection.rollback()
        print("\nERROR:", e)

    finally:
        cursor.close()
        connection.close()


if __name__ == "__main__":
    main()