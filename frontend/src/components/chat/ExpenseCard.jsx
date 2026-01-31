import React from 'react';
import '../../styles/components/chat/ExpenseCard.css';

const ExpenseCard = ({ data }) => {
  const { description, amount, category, date, icon } = data;

  return (
    <div className="expense-card">
      <div className="expense-card-header">
        <span className="expense-icon">{icon || '💳'}</span>
        <div className="expense-details">
          <h4>{description}</h4>
          <span className="expense-category">{category}</span>
        </div>
      </div>
      <div className="expense-card-footer">
        <span className="expense-amount">${amount}</span>
        <span className="expense-date">{date}</span>
      </div>
    </div>
  );
};

export default ExpenseCard;
