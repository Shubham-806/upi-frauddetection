import joblib
import pandas as pd


# Load trained model
model_data = joblib.load("fraud_model.pkl")

model = model_data["model"]
features = model_data["features"]


def calculate_risk(transaction):

    # Convert transaction into DataFrame
    df = pd.DataFrame([transaction])

    # Ensure correct feature order
    X = df[features]

    # ML prediction
    fraud_probability = model.predict_proba(X)[0][1]

    risk_score = round(float(fraud_probability) * 100)

    # Risk level
    if risk_score >= 70:
        risk_level = "HIGH"
    elif risk_score >= 40:
        risk_level = "MEDIUM"
    else:
        risk_level = "LOW"

    # -----------------------------------
    # Generate explanation
    # -----------------------------------

    reasons = []

    amount_ratio = transaction["amount_ratio"]
    velocity_1h = transaction["transactions_last_1h_calculated"]
    velocity_24h = transaction["transactions_last_24h_calculated"]

    # Amount behavior
    if amount_ratio >= 5:
        reasons.append(
            f"Transaction amount is {amount_ratio:.1f}x "
            "the customer's normal amount"
        )
    elif amount_ratio >= 2:
        reasons.append(
            f"Transaction amount is elevated at "
            f"{amount_ratio:.1f}x the customer's normal amount"
        )

    # Device behavior
    # Device behavior
    if transaction["new_device_calculated"] == 1 and risk_score >= 40:
      reasons.append("Transaction originated from a new device")

# Beneficiary behavior
    if transaction["new_beneficiary_calculated"] == 1 and risk_score >= 40:
     reasons.append("Transaction involves a new beneficiary")

    # Location behavior
    if transaction["location_changed_calculated"] == 1:
        reasons.append(
            "Transaction location differs from the customer's usual location"
        )

    # Transaction velocity
    if velocity_1h >= 5:
        reasons.append(
            f"High transaction velocity: {velocity_1h} transactions "
            "detected in the last hour"
        )
    elif velocity_1h >= 3:
        reasons.append(
            f"Elevated transaction velocity: {velocity_1h} transactions "
            "detected in the last hour"
        )

    # 24-hour activity
    if velocity_24h >= 10:
        reasons.append(
            f"High transaction activity: {velocity_24h} transactions "
            "detected in the last 24 hours"
        )

    # Failed attempts
    if transaction["failed_attempts"] >= 2:
        reasons.append(
            f"{transaction['failed_attempts']} failed transaction attempts detected"
        )

    # Night activity
    if transaction["is_night"] == 1:
        reasons.append(
            "Transaction occurred during unusual late-night hours"
        )

    # Beneficiary history
    if (
      transaction["beneficiary_transaction_count"] == 0
    and risk_score >= 40
):
      reasons.append(
        "No previous transaction history with this beneficiary"
    )

    # -----------------------------------
    # Fallback explanation
    # -----------------------------------

    if not reasons:

        if risk_score >= 40:
            reasons.append(
                "Multiple behavioral signals combined to produce elevated risk"
            )
        else:
            reasons.append(
                "No significant behavioral anomalies detected"
            )

    return {
        "fraud_probability": round(float(fraud_probability), 4),
        "risk_score": risk_score,
        "risk_level": risk_level,
        "reasons": reasons
    }


if __name__ == "__main__":

    df = pd.read_csv("data/model_data_v2.csv")

    # Normal transaction
    normal_transaction = df[df["fraud"] == False].iloc[0].to_dict()

    # Fraud transaction
    fraud_transaction = df[df["fraud"] == True].iloc[0].to_dict()

    print("\n========== NORMAL TRANSACTION ==========")

    normal_result = calculate_risk(normal_transaction)

    print("Fraud Probability:", normal_result["fraud_probability"])
    print("Risk Score:", normal_result["risk_score"])
    print("Risk Level:", normal_result["risk_level"])

    print("\nReasons:")
    for reason in normal_result["reasons"]:
        print("-", reason)


    print("\n========== FRAUD TRANSACTION ==========")

    fraud_result = calculate_risk(fraud_transaction)

    print("Fraud Probability:", fraud_result["fraud_probability"])
    print("Risk Score:", fraud_result["risk_score"])
    print("Risk Level:", fraud_result["risk_level"])

    print("\nReasons:")
    for reason in fraud_result["reasons"]:
        print("-", reason)