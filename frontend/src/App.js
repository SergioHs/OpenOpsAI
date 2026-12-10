import React, { useState } from 'react';
import './App.css';
import ConversationList from './components/ConversationList';
import ChatWindow from './components/ChatWindow';

function App() {
  const [conversations, setConversations] = useState([]);
  const [activeConversationId, setActiveConversationId] = useState(null);

  return (
    <div className="app">
      <div className="sidebar">
        <div className="header">
          <h1>OpenOps AI</h1>
          <p>Agentic Operations Assistant</p>
        </div>
        <ConversationList 
          conversations={conversations}
          activeConversationId={activeConversationId}
          onSelectConversation={setActiveConversationId}
          onNewConversation={(conv) => {
            setConversations([...conversations, conv]);
            setActiveConversationId(conv.id);
          }}
        />
      </div>
      <div className="main">
        {activeConversationId ? (
          <ChatWindow 
            conversationId={activeConversationId}
            conversation={conversations.find(c => c.id === activeConversationId)}
          />
        ) : (
          <div className="welcome">
            <h2>Welcome to OpenOps AI</h2>
            <p>Create a new conversation to get started</p>
          </div>
        )}
      </div>
    </div>
  );
}

export default App;
