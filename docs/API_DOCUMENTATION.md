# Museum Ticketing System API Documentation

## Base URL
```
http://localhost:8080/api
```

## Authentication
Currently, the API uses basic authentication for admin endpoints. User endpoints are publicly accessible for demo purposes.

## Endpoints

### Chatbot Endpoints

#### Send Message to Chatbot
```http
POST /chatbot/message
```

**Request Body:**
```json
{
  "sessionId": "string",
  "message": "string",
  "language": "string" // optional, defaults to "en"
}
```

**Response:**
```json
{
  "message": "string",
  "success": boolean,
  "timestamp": number
}
```

### Ticket Endpoints

#### Get All Active Tickets
```http
GET /tickets
```

**Response:**
```json
[
  {
    "id": number,
    "name": "string",
    "description": "string",
    "price": number,
    "type": "GENERAL_ENTRY|SPECIAL_EXHIBITION|GUIDED_TOUR|WORKSHOP|EVENT",
    "availableQuantity": number,
    "maxQuantityPerBooking": number,
    "validFrom": "datetime",
    "validUntil": "datetime",
    "active": boolean
  }
]
```

#### Get Available Tickets
```http
GET /tickets/available
```

#### Get Tickets by Type
```http
GET /tickets/type/{type}
```

#### Get Available Tickets for Date
```http
GET /tickets/available-for-date?date={ISO_DATE}
```

#### Get Ticket by ID
```http
GET /tickets/{id}
```

### Booking Endpoints

#### Create Booking
```http
POST /bookings
```

**Request Body:**
```json
{
  "bookingRequests": [
    {
      "ticketId": number,
      "quantity": number
    }
  ],
  "visitDate": "datetime",
  "customerName": "string",
  "customerEmail": "string",
  "customerPhone": "string"
}
```

**Response:**
```json
{
  "id": number,
  "bookingReference": "string",
  "totalAmount": number,
  "status": "PENDING|CONFIRMED|CANCELLED|COMPLETED",
  "paymentStatus": "PENDING|PROCESSING|COMPLETED|FAILED|REFUNDED",
  "bookingDate": "datetime",
  "visitDate": "datetime",
  "customerName": "string",
  "customerEmail": "string",
  "customerPhone": "string",
  "bookingItems": [
    {
      "ticket": {
        "id": number,
        "name": "string",
        "price": number
      },
      "quantity": number,
      "unitPrice": number,
      "totalPrice": number
    }
  ]
}
```

#### Process Payment
```http
POST /bookings/{bookingId}/payment
```

**Request Body:**
```json
{
  "cardNumber": "string",
  "expiryMonth": "string",
  "expiryYear": "string",
  "cvv": "string",
  "cardHolderName": "string"
}
```

#### Get Booking by Reference
```http
GET /bookings/reference/{reference}
```

#### Cancel Booking
```http
POST /bookings/{bookingId}/cancel
```

## Error Responses

All endpoints return appropriate HTTP status codes:

- `200 OK` - Success
- `400 Bad Request` - Invalid request data
- `404 Not Found` - Resource not found
- `500 Internal Server Error` - Server error

Error response format:
```json
{
  "error": "string",
  "message": "string",
  "timestamp": "datetime"
}
```

## Chatbot Intents

The chatbot recognizes the following intents:

- `greeting` - Hello, hi, good morning, etc.
- `ticket_inquiry` - Questions about available tickets
- `booking_request` - Requests to book tickets
- `price_inquiry` - Questions about ticket prices
- `availability_check` - Questions about ticket availability
- `help` - Requests for help or assistance
- `goodbye` - Farewell messages

## Supported Languages

- English (en)
- Spanish (es)
- French (fr)
- Hindi (hi)

## Rate Limiting

Currently, no rate limiting is implemented. In production, consider implementing rate limiting for API endpoints.

## WebSocket Support

The system supports WebSocket connections for real-time chat updates (implementation in progress).

## Payment Integration

The current implementation uses a mock payment service. In production, integrate with:

- Stripe
- PayPal
- Razorpay
- Square
- Other payment gateways as needed