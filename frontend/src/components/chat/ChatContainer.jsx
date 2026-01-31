import React, { useState } from 'react';
import { useSelector, useDispatch } from 'react-redux';
import {
  MainContainer,
  ChatContainer as ChatscopeChatContainer,
  MessageList,
  Message,
  MessageInput,
  TypingIndicator,
} from '@chatscope/chat-ui-kit-react';
import '@chatscope/chat-ui-kit-styles/dist/default/styles.min.css';
import { sendMessageRequest, clearChat, addBotMessage } from '../../redux/slices/chatSlice';
import QuickActions from './QuickActions';
import AddExpenseForm from './AddExpenseForm';
import '../../styles/components/chat/ChatContainer.css';

const ChatContainer = ({ onOpenPanel, isPanelOpen }) => {
  const dispatch = useDispatch();
  const { messages, isTyping, sessionId } = useSelector((state) => state.chat);
  const [showAddExpenseForm, setShowAddExpenseForm] = useState(false);

  const handleSend = (textMessage) => {
    // The @chatscope MessageInput passes the text directly
    const message = typeof textMessage === 'string' ? textMessage : textMessage;
    
    console.log('Send button clicked or Enter pressed:', message);
    
    if (message && message.trim()) {
      dispatch(sendMessageRequest({ message: message.trim(), sessionId }));
      
      // Check if message should open insights panel
      const lowerMsg = message.toLowerCase();
      if (lowerMsg.includes('insight') || lowerMsg.includes('chart') || 
          lowerMsg.includes('breakdown') || lowerMsg.includes('report')) {
        setTimeout(() => {
          onOpenPanel({ type: 'insights' });
        }, 1000);
      }
    }
  };

  const handleClearChat = () => {
    dispatch(clearChat());
  };

  const handleQuickAction = (action) => {
    // Trigger panel based on action
    if (action.includes('View Expenses')) {
      onOpenPanel({ type: 'expenses' });
    } else if (action.includes('Add Expense')) {
      setShowAddExpenseForm(true);
    } else if (action.includes('Check Budget')) {
      onOpenPanel({ type: 'budget' });
    } else if (action.includes('Savings Goals')) {
      onOpenPanel({ type: 'savings' });
    }
  };

  const handleExpenseFormSuccess = (message) => {
    dispatch(addBotMessage({
      id: Date.now(),
      text: message,
      timestamp: new Date().toISOString(),
      sender: 'bot'
    }));
  };

  return (
    <div className={`chat-wrapper ${isPanelOpen ? 'panel-open' : ''}`}>
      {/* Add Expense Form Modal */}
      {showAddExpenseForm && (
        <AddExpenseForm
          onClose={() => setShowAddExpenseForm(false)}
          onSuccess={handleExpenseFormSuccess}
        />
      )}

      {/* Header */}
      <div className="chat-header">
        <div className="header-left">
          <div className="bot-avatar-large">
            <span className="avatar-emoji">💰</span>
          </div>
          <div className="bot-details">
            <h1 className="bot-name">ExpenseAI</h1>
            <p className="bot-tagline">Your AI expense assistant</p>
          </div>
        </div>
        <div className="header-actions">
          <button 
            className="btn-insights"
            onClick={() => onOpenPanel({ type: 'insights' })}
          >
            📊 Insights
          </button>
          <button className="btn-clear" onClick={handleClearChat}>
            🗑️ Clear
          </button>
        </div>
      </div>

      {/* Main Chat */}
      <div className="chat-main">
        <MainContainer>
          <ChatscopeChatContainer>
            <MessageList
              className="custom-message-list"
              typingIndicator={
                isTyping ? (
                  <TypingIndicator content="ExpenseAI is thinking..." />
                ) : null
              }
            >
              {messages.length === 0 && (
                <div className="welcome-section">
                  <div className="welcome-icon">👋</div>
                  <h2 className="welcome-title">Welcome to ExpenseAI!</h2>
                  <p className="welcome-subtitle">
                    I'll help you track expenses, manage budgets, and achieve savings goals
                  </p>
                  <QuickActions onActionClick={handleQuickAction} />
                </div>
              )}

              {messages.map((msg) => (
                <Message
                  key={msg.id}
                  model={{
                    message: msg.text,
                    sentTime: msg.timestamp,
                    sender: msg.sender,
                    direction: msg.sender === 'user' ? 'outgoing' : 'incoming',
                    position: 'single',
                  }}
                  className={msg.error ? 'error-message' : ''}
                />
              ))}
            </MessageList>

            <MessageInput
              placeholder="Ask me about expenses, budgets, or savings..."
              onSend={handleSend}
              attachButton={false}
              disabled={false}
            />
          </ChatscopeChatContainer>
        </MainContainer>
      </div>
    </div>
  );
};

export default ChatContainer;

