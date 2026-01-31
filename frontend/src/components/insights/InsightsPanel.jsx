import React, { useEffect } from 'react';
import { useSelector, useDispatch } from 'react-redux';
import { fetchExpensesRequest } from '../../redux/slices/expenseSlice';
import apiClient from '../../services/apiClient';
import '../../styles/components/insights/InsightsPanel.css';

const InsightsPanel = ({ isOpen, onClose, content }) => {
  const dispatch = useDispatch();
  const { expenses, loading } = useSelector(state => state.expense);

  useEffect(() => {
    if (isOpen) {
      dispatch(fetchExpensesRequest());
    }
  }, [isOpen, dispatch]);

  if (!isOpen) return null;

  const renderContent = () => {
    switch (content?.type) {
      case 'expenses':
        return <ExpensesView expenses={expenses} loading={loading} />;
      case 'budget':
        return <BudgetView expenses={expenses} />;
      case 'savings':
        return <SavingsView />;
      case 'insights':
        return <InsightsView expenses={expenses} />;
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

// Expense View - Shows real expenses from database
const ExpensesView = ({ expenses, loading }) => {
  const totalAmount = expenses.reduce((sum, exp) => sum + (exp.amount || 0), 0);

  if (loading) {
    return <div className="view-container"><p>Loading expenses...</p></div>;
  }

  if (!expenses || expenses.length === 0) {
    return (
      <div className="view-container">
        <p>No expenses recorded yet. Start by adding an expense!</p>
      </div>
    );
  }

  return (
    <div className="view-container">
      <div className="filter-section">
        <select className="filter-select">
          <option>This Month</option>
          <option>Last Month</option>
          <option>All Time</option>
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
            {expenses.map((expense, idx) => (
              <tr key={idx}>
                <td>{new Date(expense.expenseDate).toLocaleDateString()}</td>
                <td>{expense.categoryName || 'Uncategorized'}</td>
                <td>{expense.description}</td>
                <td>${expense.amount?.toFixed(2)}</td>
              </tr>
            ))}
          </tbody>
        </table>
      </div>
      <div className="total-section">
        <strong>Total:</strong> ${totalAmount.toFixed(2)}
      </div>
    </div>
  );
};

// Budget View - Shows spending by category with budget limits
const BudgetView = ({ expenses }) => {
  const [budgets, setBudgets] = React.useState([]);
  const [budgetLoading, setBudgetLoading] = React.useState(true);
  
  React.useEffect(() => {
    const fetchBudgets = async () => {
      try {
        const response = await apiClient.get('/api/budgets');
        setBudgets(response.data || []);
      } catch (error) {
        console.error('Failed to fetch budgets:', error);
      } finally {
        setBudgetLoading(false);
      }
    };
    fetchBudgets();
  }, []);
  
  const categorySums = {};
  expenses.forEach(exp => {
    const cat = exp.categoryName || 'Other';
    categorySums[cat] = (categorySums[cat] || 0) + (exp.amount || 0);
  });
  
  if (budgetLoading) {
    return (
      <div className="view-container">
        <p>Loading budget data...</p>
      </div>
    );
  }

  if (budgets.length === 0) {
    return (
      <div className="view-container">
        <p>No budgets set yet. Create a budget to track your spending limits.</p>
        <p style={{ fontSize: '0.9em', marginTop: '10px', opacity: 0.7 }}>
          Try saying: "Set food budget to $500"
        </p>
      </div>
    );
  }

  return (
    <div className="view-container">
      <table style={{ width: '100%', borderCollapse: 'collapse' }}>
        <thead>
          <tr style={{ borderBottom: '2px solid #ddd' }}>
            <th style={{ textAlign: 'left', padding: '10px' }}>Category</th>
            <th style={{ textAlign: 'right', padding: '10px' }}>Spent</th>
            <th style={{ textAlign: 'right', padding: '10px' }}>Budget</th>
            <th style={{ textAlign: 'right', padding: '10px' }}>Remaining</th>
            <th style={{ textAlign: 'right', padding: '10px' }}>%</th>
          </tr>
        </thead>
        <tbody>
          {budgets.map((budget) => {
            const spent = categorySums[budget.categoryName] || 0;
            const budgetAmount = budget.amount || 0;
            const remaining = budgetAmount - spent;
            const percentage = budgetAmount > 0 ? (spent / budgetAmount) * 100 : 0;
            const isOverBudget = spent > budgetAmount;
            
            return (
              <tr key={budget.id} style={{ borderBottom: '1px solid #eee' }}>
                <td style={{ padding: '10px', fontWeight: 'bold' }}>{budget.categoryName}</td>
                <td style={{ padding: '10px', textAlign: 'right' }}>${spent.toFixed(2)}</td>
                <td style={{ padding: '10px', textAlign: 'right' }}>${budgetAmount.toFixed(2)}</td>
                <td style={{ 
                  padding: '10px', 
                  textAlign: 'right',
                  color: isOverBudget ? '#d32f2f' : '#388e3c',
                  fontWeight: 'bold'
                }}>
                  ${Math.max(0, remaining).toFixed(2)}
                </td>
                <td style={{ 
                  padding: '10px', 
                  textAlign: 'right',
                  color: percentage > 90 ? '#d32f2f' : percentage > 70 ? '#f57c00' : '#388e3c',
                  fontWeight: 'bold'
                }}>
                  {percentage.toFixed(0)}%
                </td>
              </tr>
            );
          })}
        </tbody>
      </table>
      <div style={{ marginTop: '15px', fontSize: '0.9em', opacity: 0.7 }}>
        <p>💡 Tip: Use "Set [category] budget to $[amount]" to create/update budgets</p>
      </div>
    </div>
  );
};

// Savings View - Placeholder for savings goals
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

// Insights View - AI-powered insights based on actual data
const InsightsView = ({ expenses }) => {
  const totalSpent = expenses.reduce((sum, exp) => sum + (exp.amount || 0), 0);
  const avgExpense = expenses.length > 0 ? (totalSpent / expenses.length).toFixed(2) : 0;

  return (
    <div className="view-container">
      <div className="insight-card">
        <h4>📈 Spending Summary</h4>
        <ul>
          <li>Total spent: ${totalSpent.toFixed(2)}</li>
          <li>Number of transactions: {expenses.length}</li>
          <li>Average expense: ${avgExpense}</li>
        </ul>
      </div>
      {expenses.length > 0 && (
        <div className="insight-card">
          <h4>💡 Recommendations</h4>
          <ul>
            <li>Keep tracking your expenses regularly</li>
            <li>Set category budgets to monitor spending</li>
            <li>Review your expenses weekly</li>
          </ul>
        </div>
      )}
    </div>
  );
};

const DefaultView = () => (
  <div className="view-container">
    <p>Select an option from the chat to view details</p>
  </div>
);

export default InsightsPanel;
