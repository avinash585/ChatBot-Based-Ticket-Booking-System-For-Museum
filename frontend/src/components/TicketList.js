import React, { useState, useEffect } from 'react';
import styled from 'styled-components';
import axios from 'axios';
import { useTranslation } from 'react-i18next';

const Container = styled.div`
  max-width: 1000px;
  margin: 0 auto;
  position: relative;
  z-index: 1;
`;

const TitleSection = styled.div`
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 2rem;
`;

const Title = styled.h1`
  color: #2d5016;
  font-size: 2rem;
  font-weight: 600;
  text-shadow: 0 2px 4px rgba(0, 0, 0, 0.1);
`;

const RefreshButton = styled.button`
  padding: 0.8rem 1.5rem;
  background: linear-gradient(135deg, #8fbc8f 0%, #6b9b6b 100%);
  color: white;
  border: none;
  border-radius: 20px;
  font-size: 1rem;
  font-weight: 600;
  cursor: pointer;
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
`;

const TicketGrid = styled.div`
  display: grid;
  grid-template-columns: repeat(auto-fit, minmax(280px, 1fr));
  gap: 1.5rem;
`;

const TicketCard = styled.div`
  background: linear-gradient(135deg, #e8f5e9 0%, #c8e6c9 100%);
  border-radius: 20px;
  padding: 1.5rem;
  box-shadow: 0 4px 15px rgba(0, 0, 0, 0.1);
  transition: all 0.3s ease;
  border: 2px solid rgba(139, 195, 74, 0.3);
  position: relative;
  overflow: hidden;
  
  &::before {
    content: '';
    position: absolute;
    top: -50%;
    right: -50%;
    width: 200%;
    height: 200%;
    background: radial-gradient(circle, rgba(255, 255, 255, 0.1) 0%, transparent 70%);
    pointer-events: none;
  }
  
  &:hover {
    transform: translateY(-5px);
    box-shadow: 0 8px 25px rgba(0, 0, 0, 0.15);
    border-color: rgba(139, 195, 74, 0.5);
  }
`;

const TicketName = styled.h3`
  color: #2d5016;
  margin-bottom: 0.8rem;
  font-size: 1.1rem;
  font-weight: 600;
`;

const TicketDescription = styled.p`
  color: #4a6741;
  margin-bottom: 1rem;
  line-height: 1.5;
  font-size: 0.9rem;
`;

const TicketPrice = styled.div`
  font-size: 1.8rem;
  font-weight: bold;
  color: #2d5016;
  margin-bottom: 1rem;
`;

const TicketInfo = styled.div`
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 0.5rem;
  gap: 0.5rem;
`;

const AvailabilityBadge = styled.span`
  padding: 0.4rem 0.9rem;
  border-radius: 20px;
  font-size: 0.8rem;
  font-weight: 600;
  background: ${props => props.available > 0 ? '#66bb6a' : '#ef5350'};
  color: white;
  box-shadow: 0 2px 8px rgba(0, 0, 0, 0.15);
`;

const TicketType = styled.span`
  padding: 0.4rem 0.9rem;
  border-radius: 20px;
  font-size: 0.8rem;
  font-weight: 600;
  background: #8fbc8f;
  color: white;
  box-shadow: 0 2px 8px rgba(0, 0, 0, 0.1);
`;

const LoadingMessage = styled.div`
  text-align: center;
  color: #2d5016;
  font-size: 1.2rem;
  margin-top: 2rem;
  font-weight: 500;
`;

const ErrorMessage = styled.div`
  text-align: center;
  color: #c62828;
  font-size: 1.2rem;
  margin-top: 2rem;
  background: white;
  padding: 1.5rem;
  border-radius: 15px;
  box-shadow: 0 4px 15px rgba(0, 0, 0, 0.1);
`;

function TicketList() {
  const [tickets, setTickets] = useState([]);
  const [loading, setLoading] = useState(true);
  const [error, setError] = useState(null);
  const [refreshing, setRefreshing] = useState(false);
  const { t } = useTranslation();

  useEffect(() => {
    fetchTickets();
    
    // Auto-refresh every 30 seconds
    const interval = setInterval(() => {
      fetchTickets(true);
    }, 30000);
    
    return () => clearInterval(interval);
  }, []);

  const fetchTickets = async (silent = false) => {
    if (!silent) {
      setLoading(true);
    }
    setRefreshing(true);
    
    try {
      const response = await axios.get('/api/tickets/available');
      setTickets(response.data);
      setError(null);
    } catch (err) {
      setError(t('error_loading_tickets'));
    } finally {
      setLoading(false);
      setRefreshing(false);
    }
  };

  const handleRefresh = () => {
    fetchTickets();
  };

  const formatTicketType = (type) => {
    return type.replace(/_/g, ' ').toLowerCase().replace(/\b\w/g, l => l.toUpperCase());
  };

  if (loading) {
    return <LoadingMessage>{t('loading_tickets')}</LoadingMessage>;
  }

  if (error) {
    return <ErrorMessage>{error}</ErrorMessage>;
  }

  return (
    <Container>
      <TitleSection>
        <Title>{t('available_tickets')}</Title>
        <RefreshButton onClick={handleRefresh} disabled={refreshing}>
          {refreshing ? 'Refreshing...' : 'Refresh Tickets'}
        </RefreshButton>
      </TitleSection>
      <TicketGrid>
        {tickets.map(ticket => (
          <TicketCard key={ticket.id}>
            <TicketName>{ticket.name}</TicketName>
            <TicketDescription>
              {ticket.description || t('no_description')}
            </TicketDescription>
            <TicketPrice>${ticket.price}</TicketPrice>
            <TicketInfo>
              <TicketType>{formatTicketType(ticket.type)}</TicketType>
              <AvailabilityBadge available={ticket.availableQuantity}>
                {ticket.availableQuantity > 0 
                  ? `${ticket.availableQuantity} ${t('available')}`
                  : t('sold_out')
                }
              </AvailabilityBadge>
            </TicketInfo>
          </TicketCard>
        ))}
      </TicketGrid>
    </Container>
  );
}

export default TicketList;