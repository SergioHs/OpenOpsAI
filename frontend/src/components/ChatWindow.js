import React, { useState, useEffect, useRef } from 'react';
import axios from 'axios';

function ChatWindow({ conversationId, conversation }) {
  const [messages, setMessages] = useState([]);
  const [input, setInput] = useState('');
  const [loading, setLoading] = useState(false);
  const messagesEndRef = useRef(null);

  useEffect(() => {
    if (conversation) {
      setMessages(conversation.messages || []);
    }
  }, [conversation]);

  useEffect(() => {
    messagesEndRef.current?.scrollIntoView({ behavior: 'smooth' });
  }, [messages]);

  const handleSendMessage = async () => {
    if (!input.trim()) return;

    const userMessage = {
      role: 'user',
      content: input,
      timestamp: new Date().toISOString(),
      toolCalls: []
    };

    setMessages(prev => [...prev, userMessage]);
    setInput('');
    setLoading(true);

    try {
      const response = await axios.post(
        `http://localhost:8080/api/conversations/${conversationId}/messages`,
        { message: input }
      );

      const assistantMessage = {
        role: 'assistant',
        content: response.data.content,
        timestamp: response.data.timestamp,
        toolCalls: response.data.toolCalls || []
      };

      setMessages(prev => [...prev, assistantMessage]);
    } catch (error) {
      console.error('Failed to send message:', error);
      const errorMessage = {
        role: 'assistant',
        content: 'Error: ' + (error.response?.data?.error || error.message),
        timestamp: new Date().toISOString(),
        toolCalls: []
      };
      setMessages(prev => [...prev, errorMessage]);
    } finally {
      setLoading(false);
    }
  };

  const handleKeyPress = (e) => {
    if (e.key === 'Enter' && !e.shiftKey) {
      e.preventDefault();
      handleSendMessage();
    }
  };

  return (
    <div className="chat-window">
      <div className="chat-messages">
        {messages.length === 0 ? (
          <div style={{ textAlign: 'center', color: '#999', marginTop: '40px' }}>
            <p>No messages yet. Start a conversation!</p>
          </div>
        ) : (
          messages.map((msg, idx) => (
            <div key={idx} className={`message ${msg.role}`}>
              <div>
                <div className="message-content">{msg.content}</div>
                {msg.toolCalls && msg.toolCalls.length > 0 && (
                  <div className="tool-calls">
                    <strong>🔧 Tools Used:</strong>
                    {msg.toolCalls.map((tool, tidx) => (
                      <div key={tidx} className="tool-call">
                        <span className="tool-name">{tool.toolName}</span> ({tool.executionTimeMs}ms)
                        <div style={{ marginTop: '4px', fontSize: '11px' }}>
                          Output: {tool.output.substring(0, 100)}...
                        </div>
                      </div>
                    ))}
                  </div>
                )}
                <div className="timestamp">
                  {new Date(msg.timestamp).toLocaleTimeString()}
                </div>
              </div>
            </div>
          ))
        )}
        <div ref={messagesEndRef} />
      </div>

      <div className="chat-input-area">
        <textarea
          className="chat-input"
          value={input}
          onChange={(e) => setInput(e.target.value)}
          onKeyPress={handleKeyPress}
          placeholder="Type your message... (Shift+Enter for newline)"
          disabled={loading}
          rows={1}
        />
        <button
          className="send-btn"
          onClick={handleSendMessage}
          disabled={loading || !input.trim()}
        >
          {loading ? 'Sending...' : 'Send'}
        </button>
      </div>
    </div>
  );
}

export default ChatWindow;
