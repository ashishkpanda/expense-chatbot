import React from 'react';
import '../../styles/components/insights/InsightsPanel.css';

const InsightsPanel = ({ isOpen, onClose, content }) => {
  if (!isOpen) return null;

  const renderContent = () => {
    switch (content?.type) {
      case 'expenses':
        return <ExpensesView />;
      case 'budget':
        return <BudgetView />;
      case 'savings':
        return <SavingsView />;
      case 'insights':
        return <InsightsView />;
      default:
        return <DefaultView />;
    }
  };

  return (
    <div className="insights-panel">
      <div className="panel-header">
        <h2 className="panel-title">
          {content?.type === 'expenses' && '📊 Expense Details'}
          {content?.type === 'budget' && '💰 Budget Dashboard'}
          {content?.type === 'savings' && '🎯 Savings Goals'}
          {content?.type === 'insights' && '🤖 AI Insights'}
          {!content?.type && '📊 Insights'}
        </h2>
        <button className="btn-close-panel" onClick={onClose}>
          ✕
        </button>
      </div>
      <div className="panel-content">
        {renderContent()}
      </div>
    </div>
  );
};

// Placeholder views
const ExpensesView = () => (
  <div className="view-container">
    <div className="filter-section">
      <select className="filter-select">
        <option>January 2026</option>
        <option>December 2025</option>
      </select>
      <select className="filter-select">
        <option>All Categories</option>
        <option>Food</option>
        <option>Transport</option>
      </select>
    </div>
    <div className="expense-table">
      <table>
        <thead>
          <tr>
            <th>Date</th>
            <th>Category</th>
            <th>Description</th>
            <th>Amount</th>
          </tr>
        </thead>
        <tbody>
          <tr>
            <td>Jan 31</td>
            <td>Food</td>
            <td>Lunch</td>
            <td>$15.50</td>
          </tr>
          <tr>
            <td>Jan 30</td>
            <td>Transport</td>
            <td>MRT</td>
            <td>$2.30</td>
          </tr>
        </tbody>
      </table>
    </div>
    <div className="total-section">
      <strong>Total:</strong> $450.00
    </div>
  </div>
);

const BudgetView = () => (
  <div className="view-container">
    <div className="budget-card">
      <h3>Food & Dining</h3>
      <div className="progress-bar">
        <div className="progress-fill" style={{ width: '75%' }}></div>
      </div>
      <p>$375 / $500 (75%)</p>
    </div>
    <div className="budget-card">
      <h3>Transport</h3>
      <div className="progress-bar">
        <div className="progress-fill" style={{ width: '60%' }}></div>
      </div>
      <p>$180 / $300 (60%)</p>
    </div>
  </div>
);

const SavingsView = () => (
  <div className="view-container">
    <div className="savings-card">
      <h3>🗾 Japan Trip</h3>
      <div className="progress-bar">
        <div className="progress-fill" style={{ width: '40%' }}></div>
      </div>
      <p>$2,000 / $5,000 saved</p>
      <small>Target: Dec 2026</small>
    </div>
  </div>
);

const InsightsView = () => (
  <div className="view-container">
    <div className="insight-card">
      <h4>📈 Spending Trends</h4>
      <ul>
        <li>Food spending up 15% this month</li>
        <li>Transport costs stable</li>
      </ul>
    </div>
    <div className="insight-card">
      <h4>💡 Recommendations</h4>
      <ul>
        <li>Reduce dining out to save $50/month</li>
        <li>You're on track for your savings goal</li>
      </ul>
    </div>
  </div>
);

const DefaultView = () => (
  <div className="view-container">
    <p>Select an option from the chat to view details</p>
  </div>
);

export default InsightsPanel;
