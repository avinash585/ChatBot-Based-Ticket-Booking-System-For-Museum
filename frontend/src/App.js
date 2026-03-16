import React from 'react';
import { BrowserRouter as Router, Routes, Route } from 'react-router-dom';
import styled from 'styled-components';
import ChatbotInterface from './components/ChatbotInterface';
import TicketList from './components/TicketList';
import BookingForm from './components/BookingForm';
import AdminDashboard from './components/AdminDashboard';
import Header from './components/Header';
import './i18n';

const AppContainer = styled.div`
  min-height: 100vh;
  background: linear-gradient(135deg, #c8e6c9 0%, #a5d6a7 50%, #81c784 100%);
  font-family: 'Arial', sans-serif;
  position: relative;
  
  &::before {
    content: '';
    position: fixed;
    top: 0;
    left: 0;
    right: 0;
    bottom: 0;
    background-image: 
      radial-gradient(circle at 20% 50%, rgba(139, 195, 74, 0.1) 0%, transparent 50%),
      radial-gradient(circle at 80% 80%, rgba(76, 175, 80, 0.1) 0%, transparent 50%),
      radial-gradient(circle at 40% 20%, rgba(129, 199, 132, 0.1) 0%, transparent 50%);
    pointer-events: none;
    z-index: 0;
  }
  
  &::after {
    content: '';
    position: fixed;
    bottom: -50px;
    left: -50px;
    width: 200px;
    height: 200px;
    background: rgba(139, 195, 74, 0.1);
    border-radius: 50%;
    filter: blur(60px);
    pointer-events: none;
    z-index: 0;
  }
`;

const MainContent = styled.div`
  padding: 20px;
  max-width: 1200px;
  margin: 0 auto;
  position: relative;
  z-index: 1;
`;

function App() {
  return (
    <AppContainer>
      <Router>
        <Header />
        <MainContent>
          <Routes>
            <Route path="/" element={<ChatbotInterface />} />
            <Route path="/tickets" element={<TicketList />} />
            <Route path="/booking" element={<BookingForm />} />
            <Route path="/admin" element={<AdminDashboard />} />
          </Routes>
        </MainContent>
      </Router>
    </AppContainer>
  );
}

export default App;