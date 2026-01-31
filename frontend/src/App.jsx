import React, { useState } from 'react';
import ChatContainer from './components/chat/ChatContainer';
import InsightsPanel from './components/insights/InsightsPanel';
import NotificationCenter from './components/notifications/NotificationCenter';
import './styles/global/App.css';

function App() {
  const [isPanelOpen, setIsPanelOpen] = useState(false);
  const [panelContent, setPanelContent] = useState(null);

  const openPanel = (content) => {
    setPanelContent(content);
    setIsPanelOpen(true);
  };

  const closePanel = () => {
    setIsPanelOpen(false);
    setPanelContent(null);
  };

  return (
    <div className="app-container">
      <NotificationCenter />
      <div className="app-content">
        <ChatContainer 
          onOpenPanel={openPanel}
          isPanelOpen={isPanelOpen}
        />
        <InsightsPanel 
          isOpen={isPanelOpen}
          onClose={closePanel}
          content={panelContent}
        />
      </div>
    </div>
  );
}

export default App;
