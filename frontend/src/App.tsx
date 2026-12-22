
import { useEffect, useState } from "react";
import axios from "axios";
import "./App.css";
interface Transaction {
  transactionId: string;
  customerId: string;
  amount: number;
  transactionType: string;
  city: string;
  timestamp: string;
  fraud: boolean;
  fraudType: string | null;
}
interface FraudCase {
  caseId: number;
  transactionId: string;
  status: string;
  priority: string;
  assignedTo: string | null;
  investigatorNotes: string | null;
  decision: string;
  createdAt: string;
  updatedAt: string;
}
interface RiskAssessment {
  assessmentId: number;
  transactionId: string;
  fraudProbability: number;
  riskScore: number;
  riskLevel: string;
  reasons: string;
  createdAt: string;
}
interface PageResponse<T> {
  content: T[];
  page: number;
  size: number;
  totalElements: number;
  totalPages: number;
  sortBy: string;
  sortDirection: string;
}
interface TransactionSummary {
  totalCount: number;
  fraudCount: number;
  normalCount: number;
}
interface RiskResult {
  fraud_probability: number;
  risk_score: number;
  risk_level: string;
  reasons: string[];
  assessment_id: number;
  created_at: string;
  assessment_source: "FRESH" | "CACHED" | "REASSESSMENT";
  reassessment_reason: string | null;
}

function App() {
  const [riskAssessments, setRiskAssessments] =
  useState<RiskAssessment[]>([]);
const [transactionSummary, setTransactionSummary] =
  useState<TransactionSummary>({ totalCount: 0, fraudCount: 0, normalCount: 0 });
  const [transactions, setTransactions] = useState<Transaction[]>([]);
  const [loading, setLoading] = useState(true);
const [page, setPage] = useState(0);
const [totalPages, setTotalPages] = useState(0);
  const [selectedTransaction, setSelectedTransaction] =
  useState<Transaction | null>(null);
const [selectedCase, setSelectedCase] = useState<FraudCase | null>(null);
const [caseUpdating, setCaseUpdating] = useState(false);
const [riskAssessment, setRiskAssessment] = useState<RiskResult | null>(null);
const [riskLoading, setRiskLoading] = useState(false);
const [cases, setCases] = useState<FraudCase[]>([]);
const [searchTerm, setSearchTerm] = useState("");
const [riskFilter, setRiskFilter] = useState("ALL");
const [fraudFilter, setFraudFilter] = useState("ALL");

useEffect(() => {
  const loadData = async () => {
    try {
      setLoading(true);
      const response = await axios.get<PageResponse<Transaction>>(
        "http://localhost:8080/api/transactions/search",
        {
          params: {
            page,
            size: 100,
            search: searchTerm || undefined,
            fraud: fraudFilter === "ALL" ? undefined : fraudFilter === "FRAUD",
            riskLevel: riskFilter === "ALL" ? undefined : riskFilter,
          },
        }
      );
      setTransactions(response.data.content);
      setTotalPages(response.data.totalPages);
    } catch (error) {
      console.error("Failed to load transactions:", error);
    } finally {
      setLoading(false);
    }
  };

  loadData();
}, [page, searchTerm, fraudFilter, riskFilter]);

useEffect(() => {
  const loadSupportingData = async () => {
    try {
      const [casesResponse, riskAssessmentsResponse, summaryResponse] = await Promise.all([
        axios.get<FraudCase[]>("http://localhost:8080/api/cases"),
        axios.get<RiskAssessment[]>("http://localhost:8080/api/risk-assessments"),
        axios.get<TransactionSummary>("http://localhost:8080/api/transactions/summary"),
      ]);
      setCases(casesResponse.data);
      setRiskAssessments(riskAssessmentsResponse.data);
      setTransactionSummary(summaryResponse.data);
    } catch (error) {
      console.error("Failed to load investigation metadata:", error);
    }
  };
  loadSupportingData();
}, []);

useEffect(() => {
  setPage(0);
}, [searchTerm, fraudFilter, riskFilter]);

const investigateTransaction = async (transactionId: string) => {
  try {
    setRiskLoading(true);
    setRiskAssessment(null);
    setSelectedCase(null);

    const [riskResponse, casesResponse] = await Promise.all([
      axios.get<RiskResult>(
        `http://localhost:8080/api/risk/${transactionId}`
      ),
      axios.get<FraudCase[]>(
        "http://localhost:8080/api/cases"
      ),
    ]);

    const transaction = transactions.find(
      (t) => t.transactionId === transactionId
    );

    const fraudCase = casesResponse.data.find(
      (c) => c.transactionId === transactionId
    );

    setSelectedTransaction(transaction || null);
    setRiskAssessment(riskResponse.data);
    setSelectedCase(fraudCase || null);

  } catch (error) {
    console.error("Investigation failed:", error);
    alert("Failed to load investigation data.");
  } finally {
    setRiskLoading(false);
  }
};

const reassessTransaction = async () => {
  if (!selectedTransaction) return;
  try {
    setRiskLoading(true);
    const response = await axios.post<RiskResult>(
      `http://localhost:8080/api/risk/${selectedTransaction.transactionId}/reassess`,
      { reason: "Investigator requested a fresh assessment" }
    );
    setRiskAssessment(response.data);
  } catch (error) {
    console.error("Risk reassessment failed:", error);
    alert("Failed to reassess transaction risk.");
  } finally {
    setRiskLoading(false);
  }
};

const getLatestRiskAssessment = (
  transactionId: string
): RiskAssessment | undefined => {
  return riskAssessments
    .filter(
      (assessment) =>
        assessment.transactionId === transactionId
    )
    .sort(
      (a, b) =>
        new Date(b.createdAt).getTime() -
        new Date(a.createdAt).getTime()
    )[0];
};

const filteredTransactions = transactions.filter((transaction) => {
  const matchesSearch =
    transaction.transactionId
      .toLowerCase()
      .includes(searchTerm.toLowerCase()) ||
    transaction.customerId
      .toLowerCase()
      .includes(searchTerm.toLowerCase());

  const matchesFraud =
    fraudFilter === "ALL" ||
    (fraudFilter === "FRAUD" && transaction.fraud) ||
    (fraudFilter === "NORMAL" && !transaction.fraud);

  const assessment = getLatestRiskAssessment(
    transaction.transactionId
  );

  const matchesRisk =
    riskFilter === "ALL" ||
    (assessment !== undefined &&
      assessment.riskLevel === riskFilter);

  return matchesSearch && matchesFraud && matchesRisk;
});

const openCases = cases.filter(
  (fraudCase) => fraudCase.status !== "RESOLVED"
).length;
  return (
  <div className="app">

    <header className="header">
      <div>
        <h1>UPI Fraud Investigation Platform</h1>
        <span>AI-Assisted Transaction Risk Monitoring</span>
      </div>

      <span>Investigator Dashboard</span>
    </header>

    <main className="container">

      <div className="cards">

    <div className="card">
  <div className="card-title">
    Fraud Transactions
  </div>

  <div className="card-value high">
    {transactionSummary.fraudCount}
  </div>
</div>

<div className="card">
  <div className="card-title">
    Normal Transactions
  </div>

  <div className="card-value normal">
    {transactionSummary.normalCount}
  </div>
</div>

<div className="card">
  <div className="card-title">
    Open Cases
  </div>

  <div className="card-value high">
    {openCases}
  </div>
</div>

      </div>

      <div className="table-container">

        <div className="table-header">
          <h2>Recent Transactions</h2>
        </div>
         <div className="filters">

  <input
    type="text"
    placeholder="Search transaction or customer..."
    value={searchTerm}
    onChange={(e) => setSearchTerm(e.target.value)}
  />

  <select
    value={fraudFilter}
    onChange={(e) => setFraudFilter(e.target.value)}
  >
    <option value="ALL">All Transactions</option>
    <option value="FRAUD">Fraud Only</option>
    <option value="NORMAL">Normal Only</option>
  </select>

  <select
    value={riskFilter}
    onChange={(e) => setRiskFilter(e.target.value)}
  >
    <option value="ALL">All Risk Levels</option>
    <option value="HIGH">High Risk</option>
    <option value="MEDIUM">Medium Risk</option>
    <option value="LOW">Low Risk</option>
  </select>

</div>
        {loading ? (
          <p style={{ padding: "20px" }}>
            Loading transactions...
          </p>
        ) : (

          <table>

            <thead>
              <tr>
                <th>Transaction ID</th>
                <th>Customer</th>
                <th>Amount</th>
                <th>Type</th>
                <th>Location</th>
                <th>Status</th>
                <th>Fraud Type</th>
                <th>Action</th>
              </tr>
            </thead>

            <tbody>
  {filteredTransactions
    .slice(0, 100)
    .map((transaction) => {
      const assessment = getLatestRiskAssessment(
        transaction.transactionId
      );

      return (
        <tr key={transaction.transactionId}>
          <td>
            {transaction.transactionId}
          </td>

          <td>
            {transaction.customerId}
          </td>

          <td>
            ₹{transaction.amount.toLocaleString()}
          </td>

          <td>
            {transaction.transactionType}
          </td>

          <td>
            {transaction.city}
          </td>

          <td
            className={
              transaction.fraud
                ? "fraud high"
                : "normal"
            }
          >
            {transaction.fraud ? "FRAUD" : "NORMAL"}
          </td>

          <td>
            {transaction.fraudType || "-"}
          </td>

          <td>
            {assessment ? (
              <span
                className={`risk-badge ${assessment.riskLevel.toLowerCase()}`}
              >
                {assessment.riskLevel}
              </span>
            ) : (
              <span className="risk-badge unknown">
                NOT ASSESSED
              </span>
            )}
          </td>

          <td>
            <button
              onClick={() =>
                investigateTransaction(
                  transaction.transactionId
                )
              }
            >
              Investigate
            </button>
          </td>
        </tr>
      );
    })}
</tbody>
          </table>
          

        )}

        <div className="pagination-controls">
          <button disabled={page <= 0 || loading} onClick={() => setPage(page - 1)}>
            Previous
          </button>
          <span>Page {totalPages === 0 ? 0 : page + 1} of {totalPages}</span>
          <button disabled={page + 1 >= totalPages || loading} onClick={() => setPage(page + 1)}>
            Next
          </button>
        </div>
        {riskLoading && (
  <div className="investigation-panel">
    <h2>Analyzing Transaction...</h2>
    <p>Fetching behavioral risk assessment.</p>
  </div>
)}

{riskAssessment && selectedTransaction && (
  <div className="investigation-panel">

    <div className="investigation-header">
      <div>
        <h2>Transaction Investigation</h2>
        <p>{selectedTransaction.transactionId}</p>
        <small>
          {riskAssessment.assessment_source} · {new Date(riskAssessment.created_at).toLocaleString()}
        </small>
      </div>

      <button
        onClick={() => {
          setRiskAssessment(null);
          setSelectedTransaction(null);
        }}
      >
        Close
      </button>
      <button disabled={riskLoading} onClick={reassessTransaction}>
        Reassess
      </button>
    </div>

    <div className="risk-summary">

      <div>
        <span>Risk Level</span>
        <strong className={riskAssessment.risk_level.toLowerCase()}>
          {riskAssessment.risk_level}
        </strong>
      </div>

      <div>
        <span>Risk Score</span>
        <strong>
          {riskAssessment.risk_score}/100
        </strong>
      </div>

      <div>
        <span>Fraud Probability</span>
        <strong>
          {(riskAssessment.fraud_probability * 100).toFixed(2)}%
        </strong>
      </div>

    </div>

    <div className="transaction-details">

      <h3>Transaction Details</h3>

      <p>
        <b>Customer:</b> {selectedTransaction.customerId}
      </p>

      <p>
        <b>Amount:</b> ₹
        {selectedTransaction.amount.toLocaleString()}
      </p>

      <p>
        <b>Transaction Type:</b>{" "}
        {selectedTransaction.transactionType}
      </p>

      <p>
        <b>Location:</b> {selectedTransaction.city}
      </p>

      <p>
        <b>Fraud Type:</b>{" "}
        {selectedTransaction.fraudType || "None"}
      </p>

    </div>

    <div className="risk-reasons">

      <h3>Why was this transaction flagged?</h3>

      <ul>
        {riskAssessment.reasons.map(
          (reason: string, index: number) => (
            <li key={index}>{reason}</li>
          )
        )}
      </ul>

    </div>

  </div>
  
)}{selectedCase && (
  <div className="case-management">

    <h3>Case Management</h3>

    <div className="case-info">
      <p>
        <b>Case ID:</b> #{selectedCase.caseId}
      </p>

      <p>
        <b>Status:</b> {selectedCase.status}
      </p>

      <p>
        <b>Priority:</b> {selectedCase.priority}
      </p>

      <p>
        <b>Assigned To:</b>{" "}
        {selectedCase.assignedTo || "Unassigned"}
      </p>
    </div>

    <div className="case-actions">

      <button
        disabled={caseUpdating}
        onClick={async () => {
          try {
            setCaseUpdating(true);

            const response = await axios.put<FraudCase>(
              `http://localhost:8080/api/cases/${selectedCase.caseId}`,
              {
                status: "UNDER_REVIEW",
                priority: "HIGH",
                assignedTo: "investigator-001",
                investigatorNotes:
                  "Investigation started. Reviewing transaction behavior and risk indicators.",
                decision: "PENDING",
              }
            );

            setSelectedCase(response.data);

          } catch (error) {
            console.error("Case update failed:", error);
            alert("Failed to update case.");
          } finally {
            setCaseUpdating(false);
          }
        }}
      >
        {caseUpdating ? "Updating..." : "Start Investigation"}
      </button>

      <button
        disabled={caseUpdating}
        onClick={async () => {
          try {
            setCaseUpdating(true);

            const response = await axios.put<FraudCase>(
              `http://localhost:8080/api/cases/${selectedCase.caseId}`,
              {
                status: "RESOLVED",
                priority: "HIGH",
                assignedTo:
                  selectedCase.assignedTo || "investigator-001",
                investigatorNotes:
                  "Investigation completed. Multiple strong fraud indicators identified.",
                decision: "CONFIRMED_FRAUD",
              }
            );

            setSelectedCase(response.data);

          } catch (error) {
            console.error("Case resolution failed:", error);
            alert("Failed to resolve case.");
          } finally {
            setCaseUpdating(false);
          }
        }}
      >
        Confirm Fraud & Resolve
      </button>

    </div>

  </div>
)}

      </div>

    </main>

  </div>
);
}

export default App;
