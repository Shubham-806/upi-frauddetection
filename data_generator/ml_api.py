from fastapi import FastAPI
from pydantic import BaseModel

from risk_engine import calculate_risk


app = FastAPI(
    title="UPI Fraud Detection ML Service",
    version="1.0"
)


class Transaction(BaseModel):
    amount: float
    amount_ratio: float

    new_device_calculated: int
    new_beneficiary_calculated: int
    location_changed_calculated: int

    transactions_last_1h_calculated: int
    transactions_last_24h_calculated: int

    failed_attempts: int
    hour: int
    is_night: int

    time_since_last_transaction_minutes: float
    beneficiary_transaction_count: int


@app.get("/")
def health_check():
    return {
        "service": "UPI Fraud Detection ML Service",
        "status": "running"
    }


@app.post("/predict")
def predict(transaction: Transaction):

    result = calculate_risk(
        transaction.model_dump()
    )

    return result