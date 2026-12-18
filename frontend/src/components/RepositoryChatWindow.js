import React, { useState, useEffect, useRef } from 'react';
import axios from 'axios';

function RepositoryChatWindow() {
  const [owner, setOwner] = useState('');
  const [repo, setRepo] = useState('');
  const [question, setQuestion] = useState('');
  const [messages, setMessages] = useState([]);
  const [loading, setLoading] = useState(false);
  const [repoInfo, setRepoInfo] = useState(null);
  const messagesEndRef = useRef(null);

  useEffect(() => {
    messagesEndRef.current?.scrollIntoView({ behavior: 'smooth' });
  }, [messages]);

  const handleLoadRepository = async () => {
    if (!owner.trim() || !repo.trim()) {
      alert('Please enter both owner and repository name');
      return;
    }

    setLoading(true);
    try {
      const response = await axios.get(
        `http://localhost:8080/api/repository-chat/info/${owner}/${repo}`
      );
      
      setRepoInfo(response.data);
      setMessages([{
        role: 'assistant',
        content: 'Repository loaded! You can now ask questions about it.',
        timestamp: new Date().toISOString(),
        isInfo: true
      }]);
    } catch (error) {
      console.error('Failed to load repository:', error);
      alert('Error loading repository. Make sure the owner and name are correct.');
    } finally {
      setLoading(false);
    }
  };

  const handleAskQuestion = async () => {
    if (!question.trim()) {
      return;
    }
    
    if (!repoInfo) {
      alert('Please load a repository first');
      return;
    }

    const userMessage = {
      role: 'user',
      content: question,
      timestamp: new Date().toISOString()
    };

    setMessages(prev => [...prev, userMessage]);
    setQuestion('');
    setLoading(true);

    try {
      const response = await axios.post(
        'http://localhost:8080/api/repository-chat/ask',
        {
          owner: owner,
          repository: repo,
          question: question,
          model: 'gpt-4o-mini'
        }
      );

      const assistantMessage = {
        role: 'assistant',
        content: response.data.response,
        timestamp: response.data.timestamp,
        context: response.data.context
      };

      setMessages(prev => [...prev, assistantMessage]);
    } catch (error) {
      console.error('Failed to ask question:', error);
      const errorMessage = {
        role: 'assistant',
        content: 'Error: ' + (error.response?.data?.message || error.message),
        timestamp: new Date().toISOString(),
        isError: true
      };
      setMessages(prev => [...prev, errorMessage]);
    } finally {
      setLoading(false);
    }
  };

  const handleKeyPress = (e) => {
    if (e.key === 'Enter' && !e.shiftKey) {
      e.preventDefault();
      handleAskQuestion();
    }
  };

  return (
    <div className="repository-chat-window">
      <div className="repository-header">
        <h2>🔍 Repository Chat</h2>
        <p>Ask questions about any public GitHub repository</p>
      </div>

      {!repoInfo ? (
        <div className="repository-setup">
          <div className="setup-section">
            <h3>Load a Repository</h3>
            <div className="input-group">
              <label>Repository Owner:</label>
              <input
                type="text"
                placeholder="e.g., torvalds"
                value={owner}
                onChange={(e) => setOwner(e.target.value)}
                onKeyPress={(e) => e.key === 'Enter' && handleLoadRepository()}
                disabled={loading}
              />
            </div>
            <div className="input-group">
              <label>Repository Name:</label>
              <input
                type="text"
                placeholder="e.g., linux"
                value={repo}
                onChange={(e) => setRepo(e.target.value)}
                onKeyPress={(e) => e.key === 'Enter' && handleLoadRepository()}
                disabled={loading}
              />
            </div>
            <button
              className="load-repo-btn"
              onClick={handleLoadRepository}
              disabled={loading || !owner.trim() || !repo.trim()}
            >
              {loading ? 'Loading...' : 'Load Repository'}
            </button>
          </div>
          
          <div className="example-repos">
            <h4>Example repositories:</h4>
            <ul>
              <li>
                <button onClick={() => { setOwner('facebook'); setRepo('react'); }}>
                  facebook/react
                </button>
              </li>
              <li>
                <button onClick={() => { setOwner('kubernetes'); setRepo('kubernetes'); }}>
                  kubernetes/kubernetes
                </button>
              </li>
              <li>
                <button onClick={() => { setOwner('openai'); setRepo('gpt-4'); }}>
                  openai/gpt-4
                </button>
              </li>
              <li>
                <button onClick={() => { setOwner('spring-projects'); setRepo('spring-ai'); }}>
                  spring-projects/spring-ai
                </button>
              </li>
            </ul>
          </div>
        </div>
      ) : (
        <div className="repository-chat">
          <div className="repo-title">
            <strong>{owner}/{repo}</strong>
            <button 
              className="change-repo-btn"
              onClick={() => {
                setRepoInfo(null);
                setMessages([]);
                setQuestion('');
              }}
            >
              Change Repository
            </button>
          </div>

          <div className="chat-messages">
            {messages.length === 0 ? (
              <div style={{ textAlign: 'center', color: '#999', marginTop: '40px' }}>
                <p>Ask a question about {owner}/{repo}</p>
              </div>
            ) : (
              messages.map((msg, idx) => (
                <div key={idx} className={`message ${msg.role} ${msg.isInfo ? 'info' : ''} ${msg.isError ? 'error' : ''}`}>
                  <div className="message-content">{msg.content}</div>
                  {msg.context && msg.context.length > 0 && (
                    <div className="context-info">
                      <details>
                        <summary>📚 Context sources ({msg.context.length})</summary>
                        <div className="context-list">
                          {msg.context.filter(c => c.type !== 'error').map((ctx, cidx) => (
                            <div key={cidx} className="context-item">
                              <span className="context-type">[{ctx.type.toUpperCase()}]</span>
                              <strong>{ctx.title}</strong>
                              {ctx.url && <a href={ctx.url} target="_blank" rel="noopener noreferrer">View →</a>}
                            </div>
                          ))}
                        </div>
                      </details>
                    </div>
                  )}
                  <div className="timestamp">
                    {new Date(msg.timestamp).toLocaleTimeString()}
                  </div>
                </div>
              ))
            )}
            <div ref={messagesEndRef} />
          </div>

          <div className="chat-input-area">
            <textarea
              className="chat-input"
              value={question}
              onChange={(e) => setQuestion(e.target.value)}
              onKeyPress={handleKeyPress}
              placeholder="Ask a question about this repository... (Shift+Enter for newline)"
              disabled={loading}
              rows={1}
            />
            <button
              className="send-btn"
              onClick={handleAskQuestion}
              disabled={loading || !question.trim()}
            >
              {loading ? 'Thinking...' : 'Send'}
            </button>
          </div>
        </div>
      )}
    </div>
  );
}

export default RepositoryChatWindow;
