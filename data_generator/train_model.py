import pandas as pd
import joblib

from sklearn.model_selection import train_test_split
from sklearn.metrics import (
    classification_report,
    confusion_matrix,
    roc_auc_score
)
from xgboost import XGBClassifier


# 1. Load dataset
df = pd.read_csv("data/model_data_v2.csv")

print("Dataset shape:", df.shape)


# 2. Features used by the model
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

X = df[features]
y = df["fraud"].astype(int)


# 3. Train / test split
X_train, X_test, y_train, y_test = train_test_split(
    X,
    y,
    test_size=0.2,
    random_state=42,
    stratify=y
)

print("Training samples:", len(X_train))
print("Testing samples:", len(X_test))


# 4. Create XGBoost model
model = XGBClassifier(
    n_estimators=300,
    max_depth=6,
    learning_rate=0.05,
    subsample=0.8,
    colsample_bytree=0.8,
    random_state=42,
    eval_metric="logloss"
)


# 5. Train
print("\nTraining model...")
model.fit(X_train, y_train)


# 6. Predictions
y_pred = model.predict(X_test)
y_probability = model.predict_proba(X_test)[:, 1]


# 7. Evaluation
print("\nClassification Report:")
print(classification_report(y_test, y_pred))

print("Confusion Matrix:")
print(confusion_matrix(y_test, y_pred))

print("\nROC-AUC:", roc_auc_score(y_test, y_probability))


# 8. Feature importance
importance = pd.Series(
    model.feature_importances_,
    index=features
).sort_values(ascending=False)

print("\nFeature Importance:")
print(importance)


# 9. Save model
joblib.dump(
    {
        "model": model,
        "features": features
    },
    "fraud_model.pkl"
)

print("\nModel saved as fraud_model.pkl")