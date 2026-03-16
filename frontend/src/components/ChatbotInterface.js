import React, { useState, useEffect, useRef } from 'react';
import styled from 'styled-components';
import axios from 'axios';
import { useTranslation } from 'react-i18next';

const ChatContainer = styled.div`
  max-width: 800px;
  margin: 0 auto;
  background: linear-gradient(135deg, #e8f5e9 0%, #c8e6c9 100%);
  border-radius: 20px;
  box-shadow: 0 10px 30px rgba(0, 0, 0, 0.15);
  overflow: hidden;
  border: 2px solid rgba(139, 195, 74, 0.3);
`;

const ChatHeader = styled.div`
  background: linear-gradient(135deg, #8fbc8f 0%, #6b9b6b 100%);
  color: white;
  padding: 25px;
  text-align: center;
  position: relative;
  
  h2 {
    margin: 0 0 8px 0;
    font-size: 1.5rem;
    font-weight: 600;
  }
  
  p {
    margin: 0;
    opacity: 0.9;
    font-size: 0.9rem;
  }
`;

const ChatMessages = styled.div`
  height: 400px;
  overflow-y: auto;
  padding: 20px;
  background: rgba(255, 255, 255, 0.5);
  backdrop-filter: blur(10px);
`;

const Message = styled.div`
  margin-bottom: 15px;
  display: flex;
  justify-content: ${props => props.isUser ? 'flex-end' : 'flex-start'};
`;

const MessageBubble = styled.div`
  max-width: 70%;
  padding: 12px 16px;
  border-radius: 18px;
  background: ${props => props.isUser ? '#8fbc8f' : 'white'};
  color: ${props => props.isUser ? 'white' : '#2d5016'};
  white-space: pre-wrap;
  word-wrap: break-word;
  box-shadow: 0 2px 8px rgba(0, 0, 0, 0.1);
  border: 1px solid ${props => props.isUser ? 'rgba(255, 255, 255, 0.3)' : 'rgba(139, 195, 74, 0.2)'};
`;

const ChatInput = styled.div`
  display: flex;
  padding: 20px;
  background: rgba(255, 255, 255, 0.7);
  backdrop-filter: blur(10px);
  border-top: 1px solid rgba(139, 195, 74, 0.2);
`;

const Input = styled.input`
  flex: 1;
  padding: 12px 16px;
  border: 2px solid rgba(139, 195, 74, 0.3);
  border-radius: 25px;
  outline: none;
  font-size: 14px;
  background: white;
  
  &:focus {
    border-color: #8fbc8f;
    box-shadow: 0 0 0 3px rgba(139, 195, 74, 0.1);
  }
  
  &::placeholder {
    color: #81c784;
  }
`;

const SendButton = styled.button`
  margin-left: 10px;
  padding: 12px 24px;
  background: linear-gradient(135deg, #8fbc8f 0%, #6b9b6b 100%);
  color: white;
  border: none;
  border-radius: 25px;
  cursor: pointer;
  font-weight: 600;
  transition: all 0.3s ease;
  box-shadow: 0 4px 12px rgba(0, 0, 0, 0.15);
  
  &:hover {
    transform: translateY(-2px);
    box-shadow: 0 6px 16px rgba(0, 0, 0, 0.2);
  }
  
  &:active {
    transform: translateY(0);
  }
  
  &:disabled {
    background: #ccc;
    cursor: not-allowed;
    transform: none;
  }
    cursor: not-allowed;
  }
`;

const LanguageSelector = styled.select`
  margin-left: 10px;
  padding: 8px 12px;
  border: 1px solid #ddd;
  border-radius: 20px;
  background: white;
  outline: none;
`;

const TypingIndicator = styled.div`
  display: flex;
  align-items: center;
  color: #666;
  font-style: italic;
  margin-bottom: 10px;
`;

function ChatbotInterface() {
  const [messages, setMessages] = useState([]);
  const [inputMessage, setInputMessage] = useState('');
  const [isLoading, setIsLoading] = useState(false);
  const [sessionId] = useState(() => Math.random().toString(36).substr(2, 9));
  const [language, setLanguage] = useState('en');
  const messagesEndRef = useRef(null);
  const { t, i18n } = useTranslation();

  useEffect(() => {
    // Initial greeting message
    setMessages([{
      text: t('welcome_message'),
      isUser: false,
      timestamp: new Date()
    }]);
  }, [t]);

  useEffect(() => {
    scrollToBottom();
  }, [messages]);

  useEffect(() => {
    i18n.changeLanguage(language);
  }, [language, i18n]);

  const scrollToBottom = () => {
    messagesEndRef.current?.scrollIntoView({ behavior: 'smooth' });
  };

  const sendMessage = async () => {
    if (!inputMessage.trim() || isLoading) return;

    const userMessage = {
      text: inputMessage,
      isUser: true,
      timestamp: new Date()
    };

    setMessages(prev => [...prev, userMessage]);
    setInputMessage('');
    setIsLoading(true);

    try {
      const response = await axios.post('/api/chatbot/message', {
        sessionId,
        message: inputMessage,
        language
      });

      const botMessage = {
        text: response.data.message,
        isUser: false,
        timestamp: new Date()
      };

      setMessages(prev => [...prev, botMessage]);
    } catch (error) {
      const errorMessage = {
        text: t('error_message'),
        isUser: false,
        timestamp: new Date()
      };
      setMessages(prev => [...prev, errorMessage]);
    } finally {
      setIsLoading(false);
    }
  };

  const handleKeyPress = (e) => {
    if (e.key === 'Enter') {
      sendMessage();
    }
  };

  return (
    <ChatContainer>
      <ChatHeader>
        <h2>{t('chatbot_title')}</h2>
        <p>{t('chatbot_subtitle')}</p>
        <LanguageSelector 
          value={language} 
          onChange={(e) => setLanguage(e.target.value)}
        >
          <option value="en">English</option>
          <option value="es">Español</option>
          <option value="fr">Français</option>
          <option value="hi">हिंदी</option>
        </LanguageSelector>
      </ChatHeader>
      
      <ChatMessages>
        {messages.map((message, index) => (
          <Message key={index} isUser={message.isUser}>
            <MessageBubble isUser={message.isUser}>
              {message.text}
            </MessageBubble>
          </Message>
        ))}
        
        {isLoading && (
          <TypingIndicator>
            <div>{t('typing_indicator')}</div>
          </TypingIndicator>
        )}
        
        <div ref={messagesEndRef} />
      </ChatMessages>
      
      <ChatInput>
        <Input
          type="text"
          value={inputMessage}
          onChange={(e) => setInputMessage(e.target.value)}
          onKeyPress={handleKeyPress}
          placeholder={t('input_placeholder')}
          disabled={isLoading}
        />
        <SendButton onClick={sendMessage} disabled={isLoading}>
          {t('send_button')}
        </SendButton>
      </ChatInput>
    </ChatContainer>
  );
}

export default ChatbotInterface;