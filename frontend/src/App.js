import React, { useState } from 'react';
import './App.css';
import ConversationList from './components/ConversationList';
import ChatWindow from './components/ChatWindow';
import RepositoryChatWindow from './components/RepositoryChatWindow';

function App() {
  const [conversations, setConversations] = useState([]);
  const [activeConversationId, setActiveConversationId] = useState(null);
  const [activeTab, setActiveTab] = useState('chat');

  return (
    <div className="app">
      <div className="sidebar">
        <div className="header">
          <h1>OpenOps AI</h1>
          <p>Agentic Operations Assistant</p>
        </div>
        <div className="tab-buttons">
          <button 
            className={`tab-btn ${activeTab === 'chat' ? 'active' : ''}`}
            onClick={() => setActiveTab('chat')}
          >
            💬 Chat
          </button>
          <button 
            className={`tab-btn ${activeTab === 'repository' ? 'active' : ''}`}
            onClick={() => setActiveTab('repository')}
          >
            🔍 Repository
          </button>
        </div>
        {activeTab === 'chat' && (
          <ConversationList 
            conversations={conversations}
            activeConversationId={activeConversationId}
            onSelectConversation={setActiveConversationId}
            onNewConversation={(conv) => {
              setConversations([...conversations, conv]);
              setActiveConversationId(conv.id);
            }}
          />
        )}
      </div>
      <div className="main">
        {activeTab === 'chat' ? (
          activeConversationId ? (
            <ChatWindow 
              conversationId={activeConversationId}
              conversation={conversations.find(c => c.id === activeConversationId)}
            />
          ) : (
            <div className="welcome">
              <h2>Welcome to OpenOps AI</h2>
              <p>Create a new conversation to get started</p>
            </div>
          )
        ) : (
          <RepositoryChatWindow />
        )}
      </div>
    </div>
  );
}

export default App;
