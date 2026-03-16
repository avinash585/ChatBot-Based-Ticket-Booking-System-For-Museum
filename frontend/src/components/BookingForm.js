import React, { useState, useEffect } from 'react';
import styled from 'styled-components';
import axios from 'axios';
import { useTranslation } from 'react-i18next';
import PaymentForm from './PaymentForm';

const Container = styled.div`
  max-width: 800px;
  margin: 0 auto;
  background: linear-gradient(135deg, #e8f5e9 0%, #c8e6c9 100%);
  border-radius: 20px;
  padding: 2rem;
  box-shadow: 0 10px 30px rgba(0, 0, 0, 0.15);
  border: 2px solid rgba(139, 195, 74, 0.3);
  position: relative;
  z-index: 1;
`;

const Title = styled.h1`
  color: #2d5016;
  text-align: center;
  margin-bottom: 2rem;
  font-weight: 600;
  font-size: 2rem;
`;

const Section = styled.div`
  margin-bottom: 2rem;
`;

const SectionTitle = styled.h3`
  color: #2d5016;
  margin-bottom: 1rem;
  border-bottom: 2px solid rgba(139, 195, 74, 0.3);
  padding-bottom: 0.5rem;
  font-weight: 600;
`;

const FormGroup = styled.div`
  margin-bottom: 1rem;
`;

const Label = styled.label`
  display: block;
  margin-bottom: 0.5rem;
  color: #2d5016;
  font-weight: 600;
`;

const Input = styled.input`
  width: 100%;
  padding: 0.75rem;
  border: 2px solid rgba(139, 195, 74, 0.3);
  border-radius: 12px;
  font-size: 1rem;
  background: white;
  
  &:focus {
    outline: none;
    border-color: #8fbc8f;
    box-shadow: 0 0 0 3px rgba(139, 195, 74, 0.1);
  }
`;

const TicketSelector = styled.div`
  display: flex;
  justify-content: space-between;
  align-items: center;
  padding: 1rem;
  border: 2px solid rgba(139, 195, 74, 0.3);
  border-radius: 12px;
  margin-bottom: 1rem;
  background: rgba(255, 255, 255, 0.7);
  transition: all 0.3s ease;
  
  &:hover {
    border-color: rgba(139, 195, 74, 0.5);
    box-shadow: 0 4px 12px rgba(0, 0, 0, 0.1);
  }
`;

const TicketInfo = styled.div`
  flex: 1;
`;

const TicketName = styled.div`
  font-weight: 600;
  color: #2d5016;
`;

const TicketPrice = styled.div`
  color: #66bb6a;
  font-size: 1.1rem;
  font-weight: 600;
`;

const QuantitySelector = styled.div`
  display: flex;
  align-items: center;
  gap: 0.5rem;
`;

const QuantityButton = styled.button`
  width: 30px;
  height: 30px;
  border: 2px solid rgba(139, 195, 74, 0.3);
  background: white;
  border-radius: 8px;
  cursor: pointer;
  color: #2d5016;
  font-weight: 600;
  transition: all 0.3s ease;
  
  &:hover {
    background: #8fbc8f;
    color: white;
    border-color: #8fbc8f;
  }
  
  &:disabled {
    opacity: 0.5;
    cursor: not-allowed;
  }
`;

const QuantityInput = styled.input`
  width: 60px;
  text-align: center;
  padding: 0.25rem;
  border: 1px solid #ddd;
  border-radius: 4px;
`;

const TotalSection = styled.div`
  background: rgba(248, 249, 250, 0.8);
  padding: 1rem;
  border-radius: 12px;
  margin-bottom: 1rem;
  border: 2px solid rgba(139, 195, 74, 0.3);
`;

const TotalAmount = styled.div`
  font-size: 1.5rem;
  font-weight: bold;
  color: #2d5016;
  text-align: center;
`;

const ButtonGroup = styled.div`
  display: flex;
  gap: 1rem;
  margin-top: 1rem;
`;

const BookButton = styled.button`
  flex: 1;
  padding: 1rem;
  background: linear-gradient(135deg, #8fbc8f 0%, #6b9b6b 100%);
  color: white;
  border: none;
  border-radius: 25px;
  font-size: 1.1rem;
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

const ClearButton = styled.button`
  flex: 1;
  padding: 1rem;
  background: linear-gradient(135deg, #ffcdd2 0%, #ef9a9a 100%);
  color: #c62828;
  border: none;
  border-radius: 25px;
  font-size: 1.1rem;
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
`;

const SuccessMessage = styled.div`
  background: linear-gradient(135deg, #c8e6c9 0%, #a5d6a7 100%);
  color: #2d5016;
  padding: 1rem;
  border-radius: 12px;
  margin-bottom: 1rem;
  text-align: center;
  font-weight: 600;
  border: 2px solid rgba(139, 195, 74, 0.3);
`;

const ErrorMessage = styled.div`
  background: linear-gradient(135deg, #ffcdd2 0%, #ef9a9a 100%);
  color: #c62828;
  padding: 1rem;
  border-radius: 12px;
  margin-bottom: 1rem;
  text-align: center;
  font-weight: 600;
  border: 2px solid rgba(244, 67, 54, 0.3);
`;

const BookingConfirmation = styled.div`
  background: linear-gradient(135deg, #e8f5e9 0%, #c8e6c9 100%);
  border-radius: 20px;
  padding: 2rem;
  box-shadow: 0 10px 30px rgba(0, 0, 0, 0.15);
  border: 2px solid rgba(139, 195, 74, 0.3);
`;

const ConfirmationTitle = styled.h2`
  color: #2d5016;
  text-align: center;
  margin-bottom: 1.5rem;
  font-size: 1.8rem;
  font-weight: 600;
`;

const BookingReference = styled.div`
  background: rgba(255, 255, 255, 0.8);
  padding: 1.5rem;
  border-radius: 15px;
  margin-bottom: 1.5rem;
  text-align: center;
  border: 2px solid rgba(139, 195, 74, 0.3);
`;

const ReferenceLabel = styled.div`
  color: #4a6741;
  font-size: 0.9rem;
  margin-bottom: 0.5rem;
  font-weight: 500;
`;

const ReferenceNumber = styled.div`
  color: #2d5016;
  font-size: 1.5rem;
  font-weight: bold;
  letter-spacing: 2px;
`;

const BookingDetails = styled.div`
  background: rgba(255, 255, 255, 0.8);
  padding: 1.5rem;
  border-radius: 15px;
  margin-bottom: 1.5rem;
  border: 2px solid rgba(139, 195, 74, 0.3);
`;

const DetailRow = styled.div`
  display: flex;
  justify-content: space-between;
  padding: 0.75rem 0;
  border-bottom: 1px solid rgba(139, 195, 74, 0.2);
  
  &:last-child {
    border-bottom: none;
  }
`;

const DetailLabel = styled.span`
  color: #4a6741;
  font-weight: 500;
`;

const DetailValue = styled.span`
  color: #2d5016;
  font-weight: 600;
`;

const BookedTicketsList = styled.div`
  background: rgba(255, 255, 255, 0.8);
  padding: 1.5rem;
  border-radius: 15px;
  margin-bottom: 1.5rem;
  border: 2px solid rgba(139, 195, 74, 0.3);
`;

const BookedTicketItem = styled.div`
  display: flex;
  justify-content: space-between;
  align-items: center;
  padding: 1rem;
  margin-bottom: 0.75rem;
  background: linear-gradient(135deg, #f1f8e9 0%, #dcedc8 100%);
  border-radius: 12px;
  border: 1px solid rgba(139, 195, 74, 0.3);
  
  &:last-child {
    margin-bottom: 0;
  }
`;

const TicketItemName = styled.div`
  color: #2d5016;
  font-weight: 600;
  font-size: 1rem;
`;

const TicketItemDetails = styled.div`
  display: flex;
  gap: 1rem;
  align-items: center;
`;

const TicketItemQuantity = styled.div`
  color: #4a6741;
  font-size: 0.9rem;
`;

const TicketItemPrice = styled.div`
  color: #66bb6a;
  font-weight: 600;
  font-size: 1.1rem;
`;

const TotalAmountDisplay = styled.div`
  background: linear-gradient(135deg, #8fbc8f 0%, #6b9b6b 100%);
  color: white;
  padding: 1.5rem;
  border-radius: 15px;
  text-align: center;
  margin-bottom: 1.5rem;
  box-shadow: 0 4px 12px rgba(0, 0, 0, 0.15);
`;

const TotalLabel = styled.div`
  font-size: 1rem;
  margin-bottom: 0.5rem;
  opacity: 0.9;
`;

const TotalValue = styled.div`
  font-size: 2rem;
  font-weight: bold;
`;

const BackButton = styled.button`
  width: 100%;
  padding: 1rem;
  background: linear-gradient(135deg, #8fbc8f 0%, #6b9b6b 100%);
  color: white;
  border: none;
  border-radius: 25px;
  font-size: 1.1rem;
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
`;

function BookingForm() {
  const [tickets, setTickets] = useState([]);
  const [selectedTickets, setSelectedTickets] = useState({});
  const [customerDetails, setCustomerDetails] = useState({
    name: '',
    email: '',
    phone: '',
    visitDate: ''
  });
  const [loading, setLoading] = useState(false);
  const [success, setSuccess] = useState(null);
  const [error, setError] = useState(null);
  const [currentBooking, setCurrentBooking] = useState(null);
  const [showPayment, setShowPayment] = useState(false);
  const [showConfirmation, setShowConfirmation] = useState(false);
  const [completedBooking, setCompletedBooking] = useState(null);
  const { t } = useTranslation();

  useEffect(() => {
    const fetchTickets = async () => {
      try {
        const response = await axios.get('/api/tickets/available');
        setTickets(response.data);
      } catch (err) {
        setError(t('error_loading_tickets'));
      }
    };
    
    fetchTickets();
  }, [t]);

  const updateQuantity = (ticketId, quantity) => {
    setSelectedTickets(prev => ({
      ...prev,
      [ticketId]: Math.max(0, quantity)
    }));
  };

  const calculateTotal = () => {
    return tickets.reduce((total, ticket) => {
      const quantity = selectedTickets[ticket.id] || 0;
      return total + (ticket.price * quantity);
    }, 0);
  };

  const handleSubmit = async (e) => {
    e.preventDefault();
    setLoading(true);
    setError(null);
    setSuccess(null);

    try {
      const bookingRequests = Object.entries(selectedTickets)
        .filter(([_, quantity]) => quantity > 0)
        .map(([ticketId, quantity]) => ({
          ticketId: parseInt(ticketId),
          quantity
        }));

      if (bookingRequests.length === 0) {
        setError('Please select at least one ticket');
        setLoading(false);
        return;
      }

      const response = await axios.post('/api/bookings', {
        bookingRequests,
        visitDate: customerDetails.visitDate,
        customerName: customerDetails.name,
        customerEmail: customerDetails.email,
        customerPhone: customerDetails.phone
      });

      setCurrentBooking(response.data);
      setShowPayment(true);
    } catch (err) {
      setError(t('booking_error'));
    } finally {
      setLoading(false);
    }
  };

  const handlePaymentSuccess = (updatedBooking) => {
    setSuccess(`${t('booking_success')} ${updatedBooking.bookingReference}`);
    setShowPayment(false);
    setCurrentBooking(null);
    setCompletedBooking(updatedBooking);
    setShowConfirmation(true);
    // Refresh ticket list to show updated quantities
    fetchTicketsData();
  };

  const handlePaymentCancel = () => {
    setShowPayment(false);
    setCurrentBooking(null);
  };

  const handleClearForm = () => {
    setSelectedTickets({});
    setCustomerDetails({ name: '', email: '', phone: '', visitDate: '' });
    setSuccess(null);
    setError(null);
    setShowConfirmation(false);
    setCompletedBooking(null);
    // Refresh ticket list to show current quantities
    fetchTicketsData();
  };

  const handleBackToBooking = () => {
    setShowConfirmation(false);
    setCompletedBooking(null);
    setSelectedTickets({});
    setCustomerDetails({ name: '', email: '', phone: '', visitDate: '' });
    setSuccess(null);
    setError(null);
    fetchTicketsData();
  };

  const fetchTicketsData = async () => {
    try {
      const response = await axios.get('/api/tickets/available');
      setTickets(response.data);
    } catch (err) {
      setError(t('error_loading_tickets'));
    }
  };

  if (showPayment && currentBooking) {
    return (
      <PaymentForm
        booking={currentBooking}
        onPaymentSuccess={handlePaymentSuccess}
        onCancel={handlePaymentCancel}
      />
    );
  }

  if (showConfirmation && completedBooking) {
    return (
      <Container>
        <BookingConfirmation>
          <ConfirmationTitle>🎉 Booking Confirmed!</ConfirmationTitle>
          
          <BookingReference>
            <ReferenceLabel>Booking Reference Number</ReferenceLabel>
            <ReferenceNumber>{completedBooking.bookingReference}</ReferenceNumber>
          </BookingReference>

          <BookingDetails>
            <SectionTitle>Customer Details</SectionTitle>
            <DetailRow>
              <DetailLabel>Name:</DetailLabel>
              <DetailValue>{completedBooking.customerName}</DetailValue>
            </DetailRow>
            <DetailRow>
              <DetailLabel>Email:</DetailLabel>
              <DetailValue>{completedBooking.customerEmail}</DetailValue>
            </DetailRow>
            <DetailRow>
              <DetailLabel>Phone:</DetailLabel>
              <DetailValue>{completedBooking.customerPhone}</DetailValue>
            </DetailRow>
            <DetailRow>
              <DetailLabel>Visit Date:</DetailLabel>
              <DetailValue>{new Date(completedBooking.visitDate).toLocaleDateString()}</DetailValue>
            </DetailRow>
            <DetailRow>
              <DetailLabel>Booking Date:</DetailLabel>
              <DetailValue>{new Date(completedBooking.bookingDate).toLocaleString()}</DetailValue>
            </DetailRow>
            <DetailRow>
              <DetailLabel>Status:</DetailLabel>
              <DetailValue style={{ color: '#66bb6a' }}>{completedBooking.status}</DetailValue>
            </DetailRow>
          </BookingDetails>

          <BookedTicketsList>
            <SectionTitle>Booked Tickets</SectionTitle>
            {completedBooking.bookingItems?.map((item, index) => (
              <BookedTicketItem key={index}>
                <TicketItemName>{item.ticket?.name || 'Ticket'}</TicketItemName>
                <TicketItemDetails>
                  <TicketItemQuantity>Qty: {item.quantity}</TicketItemQuantity>
                  <TicketItemPrice>${item.totalPrice?.toFixed(2)}</TicketItemPrice>
                </TicketItemDetails>
              </BookedTicketItem>
            ))}
          </BookedTicketsList>

          <TotalAmountDisplay>
            <TotalLabel>Total Amount Paid</TotalLabel>
            <TotalValue>${completedBooking.totalAmount?.toFixed(2)}</TotalValue>
          </TotalAmountDisplay>

          <SuccessMessage>
            ✅ Payment completed successfully! A confirmation email has been sent to {completedBooking.customerEmail}
          </SuccessMessage>

          <BackButton onClick={handleBackToBooking}>
            Make Another Booking
          </BackButton>
        </BookingConfirmation>
      </Container>
    );
  }

  return (
    <Container>
      <Title>{t('booking_form')}</Title>
      
      {success && <SuccessMessage>{success}</SuccessMessage>}
      {error && <ErrorMessage>{error}</ErrorMessage>}
      
      <form onSubmit={handleSubmit}>
        <Section>
          <SectionTitle>{t('customer_details')}</SectionTitle>
          
          <FormGroup>
            <Label>{t('full_name')}</Label>
            <Input
              type="text"
              value={customerDetails.name}
              onChange={(e) => setCustomerDetails(prev => ({ ...prev, name: e.target.value }))}
              required
            />
          </FormGroup>
          
          <FormGroup>
            <Label>{t('email')}</Label>
            <Input
              type="email"
              value={customerDetails.email}
              onChange={(e) => setCustomerDetails(prev => ({ ...prev, email: e.target.value }))}
              required
            />
          </FormGroup>
          
          <FormGroup>
            <Label>{t('phone')}</Label>
            <Input
              type="tel"
              value={customerDetails.phone}
              onChange={(e) => setCustomerDetails(prev => ({ ...prev, phone: e.target.value }))}
              required
            />
          </FormGroup>
          
          <FormGroup>
            <Label>{t('visit_date')}</Label>
            <Input
              type="date"
              value={customerDetails.visitDate}
              onChange={(e) => setCustomerDetails(prev => ({ ...prev, visitDate: e.target.value }))}
              min={new Date().toISOString().split('T')[0]}
              required
            />
          </FormGroup>
        </Section>
        
        <Section>
          <SectionTitle>{t('select_tickets')}</SectionTitle>
          
          {tickets.map(ticket => (
            <TicketSelector key={ticket.id}>
              <TicketInfo>
                <TicketName>{ticket.name}</TicketName>
                <TicketPrice>${ticket.price}</TicketPrice>
              </TicketInfo>
              
              <QuantitySelector>
                <QuantityButton
                  type="button"
                  onClick={() => updateQuantity(ticket.id, (selectedTickets[ticket.id] || 0) - 1)}
                  disabled={(selectedTickets[ticket.id] || 0) <= 0}
                >
                  -
                </QuantityButton>
                
                <QuantityInput
                  type="number"
                  min="0"
                  max={ticket.availableQuantity}
                  value={selectedTickets[ticket.id] || 0}
                  onChange={(e) => updateQuantity(ticket.id, parseInt(e.target.value) || 0)}
                />
                
                <QuantityButton
                  type="button"
                  onClick={() => updateQuantity(ticket.id, (selectedTickets[ticket.id] || 0) + 1)}
                  disabled={(selectedTickets[ticket.id] || 0) >= ticket.availableQuantity}
                >
                  +
                </QuantityButton>
              </QuantitySelector>
            </TicketSelector>
          ))}
        </Section>
        
        <TotalSection>
          <TotalAmount>
            {t('total_amount')}: ${calculateTotal().toFixed(2)}
          </TotalAmount>
        </TotalSection>
        
        <ButtonGroup>
          <BookButton type="submit" disabled={loading || calculateTotal() === 0}>
            {loading ? 'Processing...' : t('book_now')}
          </BookButton>
          <ClearButton type="button" onClick={handleClearForm}>
            Clear Form
          </ClearButton>
        </ButtonGroup>
      </form>
    </Container>
  );
}

export default BookingForm;