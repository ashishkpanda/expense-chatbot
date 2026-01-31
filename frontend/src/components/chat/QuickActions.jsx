import React from 'react';
import { useDispatch, useSelector } from 'react-redux';
import { sendMessageRequest } from '../../redux/slices/chatSlice';
import '../../styles/components/chat/QuickActions.css';

const QuickActions = ({ onActionClick }) => {
  const dispatch = useDispatch();
  const sessionId = useSelector((state) => state.chat.sessionId);

  const actions = [
    { 
      label: '📊 View Expenses', 
      message: 'Show me my recent expenses',
      icon: '📊'
    },
    { 
      label: '➕ Add Expense', 
      message: 'I want to add a new expense',
      icon: '➕'
    },
    { 
      label: '💰 Check Budget', 
      message: 'What is my budget status?',
      icon: '💰'
    },
    { 
      label: '🎯 Savings Goals', 
      message: 'Show my savings goals',
      icon: '🎯'
    },
  ];

  const handleActionClick = (action) => {
    dispatch(sendMessageRequest({ 
      message: action.message, 
      sessionId 
    }));
    
    if (onActionClick) {
      onActionClick(action.label);
    }
  };

  return (
    <div className="quick-actions">
      <p className="quick-actions-label">Quick Actions</p>
      <div className="quick-actions-grid">
        {actions.map((action, index) => (
          <button
            key={index}
            className="quick-action-btn"
            onClick={() => handleActionClick(action)}
          >
            <span className="action-icon">{action.icon}</span>
            <span className="action-text">{action.label.replace(/^.{2}\s/, '')}</span>
          </button>
        ))}
      </div>
    </div>
  );
};

export default QuickActions;
