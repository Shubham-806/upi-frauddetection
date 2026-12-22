import unittest
from datetime import datetime, timedelta

from behavior_feature_calculator import calculate_behavior_features


class BehaviorFeatureCalculatorTests(unittest.TestCase):
    def test_matches_history_definition_and_excludes_current_and_equal_time(self):
        current_time = datetime(2025, 1, 2, 12, 0)
        history = [
            {"timestamp": current_time - timedelta(hours=24), "device_id": "old", "beneficiary_id": "B1"},
            {"timestamp": current_time - timedelta(hours=1), "device_id": "D1", "beneficiary_id": "B2"},
            {"timestamp": current_time - timedelta(minutes=30), "device_id": "D1", "beneficiary_id": "B1"},
            {"timestamp": current_time, "device_id": "D1", "beneficiary_id": "B1"},
        ]

        result = calculate_behavior_features(
            amount=250,
            average_amount=100,
            device_id="D1",
            beneficiary_id="B1",
            timestamp=current_time,
            prior_transactions=history,
        )

        self.assertEqual(result, {
            "amount_ratio": 2.5,
            "new_device_calculated": 0,
            "new_beneficiary_calculated": 0,
            "transactions_last_1h_calculated": 2,
            "transactions_last_24h_calculated": 3,
            "time_since_last_transaction_minutes": 30.0,
            "beneficiary_transaction_count": 2,
        })

    def test_empty_history_and_nonpositive_average(self):
        result = calculate_behavior_features(
            amount=250,
            average_amount=0,
            device_id="D1",
            beneficiary_id="B1",
            timestamp=datetime(2025, 1, 2, 12, 0),
            prior_transactions=[],
        )
        self.assertEqual(result["amount_ratio"], 1.0)
        self.assertEqual(result["new_device_calculated"], 1)
        self.assertEqual(result["new_beneficiary_calculated"], 1)
        self.assertEqual(result["time_since_last_transaction_minutes"], 0.0)
        self.assertEqual(result["beneficiary_transaction_count"], 0)


if __name__ == "__main__":
    unittest.main()
