import React from 'react';
import axios from 'axios';

function ConversationList({ conversations, activeConversationId, onSelectConversation, onNewConversation }) {
  const handleNewConversation = async () => {
    try {
      const response = await axios.post('http://localhost:8080/api/conversations');
      onNewConversation(response.data);
    } catch (error) {
      console.error('Failed to create conversation:', error);
    }
  };

  return (
    <div className="conversation-list-container">
      <button className="new-conversation-btn" onClick={handleNewConversation}>
        + New Conversation
      </button>
      <div className="conversation-list">
        {conversations.map(conversation => (
          <div
            key={conversation.id}
            className={`conversation-item ${activeConversationId === conversation.id ? 'active' : ''}`}
            onClick={() => onSelectConversation(conversation.id)}
          >
            <div style={{ fontWeight: 500 }}>{conversation.title}</div>
            <div style={{ fontSize: '12px', opacity: 0.7, marginTop: '4px' }}>
              {conversation.messages?.length || 0} messages
            </div>
          </div>
        ))}
      </div>
    </div>
  );
}

export default ConversationList;
