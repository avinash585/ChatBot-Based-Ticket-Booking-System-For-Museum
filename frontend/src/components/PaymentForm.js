import React, { useState } from 'react';
import styled from 'styled-components';
import axios from 'axios';
import { useTranslation } from 'react-i18next';

const PaymentContainer = styled.div`
  max-width: 500px;
  margin: 2rem auto;
  background: white;
  border-radius: 15px;
  padding: 2rem;
  box-shadow: 0 10px 30px rgba(0, 0, 0, 0.2);
`;

const Title = styled.h2`
  color: #333;
  text-align: center;
  margin-bottom: 2rem;
`;

const FormGroup = styled.div`
  margin-bottom: 1.5rem;
`;

const Label = styled.label`
  display: block;
  margin-bottom: 0.5rem;
  color: #333;
  font-weight: bold;
`;

const Input = styled.input`
  width: 100%;
  padding: 0.75rem;
  border: 1px solid #ddd;
  border-radius: 8px;
  font-size: 1rem;
  
  &:focus {
    outline: none;
    border-color: #667eea;
  }
`;

const CardRow = styled.div`
  display: grid;
  grid-template-columns: 1fr 1fr;
  gap: 1rem;
`;

const PaymentButton = styled.button`
  width: 100%;
  padding: 1rem;
  background: #28a745;
  color: white;
  border: none;
  border-radius: 8px;
  font-size: 1.1rem;
  font-weight: bold;
  cursor: pointer;
  margin-top: 1rem;
  
  &:hover {
    background: #218838;
  }
  
  &:disabled {
    background: #ccc;
    cursor: not-allowed;
  }
`;

const BookingSummary = styled.div`
  background: #f8f9fa;
  padding: 1rem;
  border-radius: 8px;
  margin-bottom: 2rem;
`;

const SummaryRow = styled.div`
  display: flex;
  justify-content: space-between;
  margin-bottom: 0.5rem;
  
  &:last-child {
    font-weight: bold;
    font-size: 1.1rem;
    border-top: 1px solid #ddd;
    padding-top: 0.5rem;
    margin-top: 1rem;
  }
`;

const SuccessMessage = styled.div`
  background: #d4edda;
  color: #155724;
  padding: 1rem;
  border-radius: 8px;
  margin-bottom: 1rem;
  text-align: center;
`;

const ErrorMessage = styled.div`
  background: #f8d7da;
  color: #721c24;
  padding: 1rem;
  border-radius: 8px;
  margin-bottom: 1rem;
  text-align: center;
`;

const SecurityNote = styled.div`
  background: #e3f2fd;
  color: #1565c0;
  padding: 1rem;
  border-radius: 8px;
  margin-bottom: 1rem;
  font-size: 0.9rem;
  text-align: center;
`;

function PaymentForm({ booking, onPaymentSuccess, onCancel }) {
  const [paymentData, setPaymentData] = useState({
    cardNumber: '',
    expiryMonth: '',
    expiryYear: '',
    cvv: '',
    cardHolderName: ''
  });
  const [loading, setLoading] = useState(false);
  const [success, setSuccess] = useState(false);
  const [error, setError] = useState(null);
  const { t } = useTranslation();

  const handleInputChange = (e) => {
    const { name, value } = e.target;
    setPaymentData(prev => ({
      ...prev,
      [name]: value
    }));
  };

  const formatCardNumber = (value) => {
    // Remove all non-digit characters
    const v = value.replace(/\s+/g, '').replace(/[^0-9]/gi, '');
    // Add spaces every 4 digits
    const matches = v.match(/\d{4,16}/g);
    const match = matches && matches[0] || '';
    const parts = [];
    for (let i = 0, len = match.length; i < len; i += 4) {
      parts.push(match.substring(i, i + 4));
    }
    if (parts.length) {
      return parts.join(' ');
    } else {
      return v;
    }
  };

  const handleCardNumberChange = (e) => {
    const formatted = formatCardNumber(e.target.value);
    setPaymentData(prev => ({
      ...prev,
      cardNumber: formatted
    }));
  };

  const handleSubmit = async (e) => {
    e.preventDefault();
    setLoading(true);
    setError(null);

    try {
      const response = await axios.post(`/api/bookings/${booking.id}/payment`, {
        ...paymentData,
        cardNumber: paymentData.cardNumber.replace(/\s/g, '')
      });

      setSuccess(true);
      setTimeout(() => {
        onPaymentSuccess(response.data);
      }, 2000);
    } catch (err) {
      setError('Payment failed. Please check your card details and try again.');
    } finally {
      setLoading(false);
    }
  };

  if (success) {
    return (
      <PaymentContainer>
        <SuccessMessage>
          <h3>Payment Successful!</h3>
          <p>Your booking has been confirmed.</p>
          <p>Booking Reference: <strong>{booking.bookingReference}</strong></p>
        </SuccessMessage>
      </PaymentContainer>
    );
  }

  return (
    <PaymentContainer>
      <Title>Complete Payment</Title>
      
      <BookingSummary>
        <h4>Booking Summary</h4>
        {booking.bookingItems?.map((item, index) => (
          <SummaryRow key={index}>
            <span>{item.ticket.name} x {item.quantity}</span>
            <span>${item.totalPrice.toFixed(2)}</span>
          </SummaryRow>
        ))}
        <SummaryRow>
          <span>Total Amount</span>
          <span>${booking.totalAmount.toFixed(2)}</span>
        </SummaryRow>
      </BookingSummary>

      <SecurityNote>
        🔒 This is a demo payment form. In production, use PCI DSS compliant payment processors.
      </SecurityNote>

      {error && <ErrorMessage>{error}</ErrorMessage>}

      <form onSubmit={handleSubmit}>
        <FormGroup>
          <Label>Card Holder Name</Label>
          <Input
            type="text"
            name="cardHolderName"
            value={paymentData.cardHolderName}
            onChange={handleInputChange}
            required
          />
        </FormGroup>

        <FormGroup>
          <Label>Card Number</Label>
          <Input
            type="text"
            name="cardNumber"
            value={paymentData.cardNumber}
            onChange={handleCardNumberChange}
            placeholder="1234 5678 9012 3456"
            maxLength="19"
            required
          />
        </FormGroup>

        <CardRow>
          <FormGroup>
            <Label>Expiry Month</Label>
            <Input
              type="text"
              name="expiryMonth"
              value={paymentData.expiryMonth}
              onChange={handleInputChange}
              placeholder="MM"
              maxLength="2"
              required
            />
          </FormGroup>

          <FormGroup>
            <Label>Expiry Year</Label>
            <Input
              type="text"
              name="expiryYear"
              value={paymentData.expiryYear}
              onChange={handleInputChange}
              placeholder="YY"
              maxLength="2"
              required
            />
          </FormGroup>
        </CardRow>

        <FormGroup>
          <Label>CVV</Label>
          <Input
            type="text"
            name="cvv"
            value={paymentData.cvv}
            onChange={handleInputChange}
            placeholder="123"
            maxLength="4"
            required
          />
        </FormGroup>

        <PaymentButton type="submit" disabled={loading}>
          {loading ? 'Processing...' : `Pay $${booking.totalAmount.toFixed(2)}`}
        </PaymentButton>

        <PaymentButton 
          type="button" 
          onClick={onCancel}
          style={{ background: '#6c757d', marginTop: '0.5rem' }}
        >
          Cancel
        </PaymentButton>
      </form>
    </PaymentContainer>
  );
}

export default PaymentForm;