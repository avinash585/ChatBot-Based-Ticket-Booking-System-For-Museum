# 🔧 IMPLEMENTATION GUIDE - Step by Step

## PART 1: GET FRONTEND RUNNING (Do This Now)

### **Choose Your Solution:**

#### **🥇 SOLUTION A: Build + Production Serve (MOST RELIABLE)**
```powershell
# Run these commands in PowerShell
cd "C:\Users\avina\Downloads\Chatbot based Ticket Booking System"

# Build the React app (takes 2-3 minutes)
cd frontend
npm run build

# Serve the built app on port 3000
npx serve -s build -l 3000

# Wait for: 
#   ✔ Accepting connections at http://localhost:3000
```
Then open browser: **http://localhost:3000**

---

#### **🥈 SOLUTION B: Use Different Port**
```powershell
cd "C:\Users\avina\Downloads\Chatbot based Ticket Booking System\frontend"

# Set port to 3001 to avoid conflicts
$env:PORT=3001
npm start

# Wait for: starting dev server...
# Then open: http://localhost:3001
```

---

#### **🥉 SOLUTION C: Force Windows Mode**
```powershell
cd "C:\Users\avina\Downloads\Chatbot based Ticket Booking System\frontend"

# Disable preflight checks
$env:SKIP_PREFLIGHT_CHECK='true'
$env:DANGEROUSLY_DISABLE_HOST_CHECK='true'
$env:WDS_SOCKET_HOST='localhost'
$env:WDS_SOCKET_PORT='3000'

npm start

# Wait for: compiled successfully
```

---

## PART 2: TEST RULE-BASED CHATBOT (Now That It's Running)

**Go to:** http://localhost:3000

**Try these messages:**
1. "Show me available tickets"
2. "How much is general admission?"
3. "I want to book 2 tickets"
4. "Tell me about the museum"
5. "goodbye" (test language switching)

**Expected responses:** ✅ All should work with rule-based responses

---

## PART 3: UPGRADE TO GPT CHATBOT (Tomorrow, 15 min)

### **Step 1: Get OpenAI API Key**

1. Go to: https://platform.openai.com/api-keys
2. Sign up with email (free account)
3. Verify email
4. Click "Create new secret key"
5. Copy the key (looks like: `sk-proj-abc123xyz789...`)
6. **SAVE IT SAFELY** - You won't see it again

**Cost:** Free tier comes with $5 credits (expires in 3 months)

### **Step 2: Add API Key to Backend Config**

**Option A: Environment Variable (Recommended)**
```powershell
# Set environment variable
[Environment]::SetEnvironmentVariable(
    "OPENAI_API_KEY", 
    "sk-proj-your-actual-key-here", 
    "User"
)

# Verify it's set
$env:OPENAI_API_KEY
# Should output: sk-proj-your-actual-key-here
```

**Option B: Direct in application.yml**
File: `backend/src/main/resources/application.yml`
```yaml
openai:
  api-key: sk-proj-your-actual-key-here  # Replace with your key
  model: gpt-3.5-turbo
  enabled: true  # CHANGE FROM false TO true
```

### **Step 3: Rebuild Backend**
```powershell
cd "C:\Users\avina\Downloads\Chatbot based Ticket Booking System\backend"

# Clean and rebuild
mvn clean install

# Run backend
mvn spring-boot:run

# Wait for: Started MuseumTicketingApplication in X seconds
```

### **Step 4: Test GPT Chatbot**

**Go to:** http://localhost:3000

**Try these questions:**
1. "I want to visit the museum with my 10-year-old. What ticket should I buy?"
   
   **Expected GPT Response:**
   ```
   For a 10-year-old, I'd recommend:
   1. Science Workshop ($20) - Highly interactive and perfect for kids!
   2. General Admission ($15) - Includes planetarium which kids love
   
   If you want the full experience, get both. Should I help you with booking?
   ```

2. "What's the difference between general admission and the special exhibition?"
   
   **Expected GPT Response:**
   ```
   Great question! Here's the difference:
   
   General Admission ($15):
   - All permanent exhibitions
   - Planetarium shows
   - 3+ hours of content
   
   Special Exhibition ($25):
   - Everything in General Admission PLUS
   - Space Exploration exclusive exhibit
   - Premium seating for shows
   
   Total cost for both: $40
   Would you like to book these?
   ```

3. "Are students eligible for discounts?"
   
   **Expected GPT Response:**
   ```
   Yes! We offer student discounts:
   - Student Discount: $10 (with valid student ID)
   - Senior Citizens 65+: $12
   
   Do you need a student ticket? Just show your ID at the gate.
   ```

---

## PART 4: ADD PAYMENT PROCESSING (Optional, This Week)

### **If you want REAL ticket sales (not mock):**

**Option A: Stripe (Most Popular)**

1. Create account: https://stripe.com
2. Get test keys: https://dashboard.stripe.com/apikeys
3. Add to application.yml:
```yaml
payment:
  provider: stripe
  stripe:
    public-key: pk_test_xxxxx
    secret-key: sk_test_xxxxx
  enabled: true
```

**Option B: PayPal**

1. Create account: https://developer.paypal.com
2. Get credentials from dashboard
3. Add to application.yml:
```yaml
payment:
  provider: paypal
  paypal:
    client-id: xxxxx
    client-secret: xxxxx
    mode: sandbox
  enabled: true
```

### **Update PaymentService.java**

File: `backend/src/main/java/com/museum/ticketing/service/PaymentService.java`

Replace the `processPayment` method with actual gateway calls:
```java
// For Stripe integration
Stripe.apiKey = secretKey;
ChargeCreateParams params = ChargeCreateParams.builder()
    .setAmount(amount.longValue() * 100)  // Convert to cents
    .setCurrency("usd")
    .setSource(cardToken)
    .setDescription("Museum ticket booking")
    .build();

try {
    Charge charge = Charge.create(params);
    String transactionId = charge.getId();
    return new PaymentResult(true, transactionId, "Payment successful");
} catch (StripeException e) {
    return new PaymentResult(false, null, "Payment failed: " + e.getMessage());
}
```

---

## PART 5: ADD EMAIL NOTIFICATIONS (Optional, This Week)

### **If you want booking confirmations via email:**

**Option A: SendGrid (Easiest)**

1. Create account: https://sendgrid.com
2. Create API key: https://sendgrid.com/settings/api_keys
3. Add to application.yml:
```yaml
email:
  provider: sendgrid
  sendgrid:
    api-key: SG.xxxxxxxxxxxxxxxxxxxxxxxx
    from-email: bookings@yourmuseum.com
  enabled: true
```

### **Add EmailService.java**

Create file: `backend/src/main/java/com/museum/ticketing/service/EmailService.java`

```java
@Service
public class EmailService {
    
    @Value("${email.sendgrid.api-key}")
    private String sendGridApiKey;
    
    @Value("${email.sendgrid.from-email}")
    private String fromEmail;
    
    public void sendBookingConfirmation(String toEmail, String bookingReference, BigDecimal amount) {
        try {
            SendGrid sg = new SendGrid(sendGridApiKey);
            
            Mail mail = new Mail(
                new Email(fromEmail),
                "Booking Confirmation #" + bookingReference,
                new Email(toEmail),
                new Content("text/html", buildConfirmationEmail(bookingReference, amount))
            );
            
            Request request = new Request();
            request.setMethod(Method.POST);
            request.setEndpoint("mail/send");
            request.setBody(mail.build());
            
            Response response = sg.api(request);
            
            if (response.getStatusCode() >= 200 && response.getStatusCode() < 300) {
                System.out.println("Confirmation email sent to: " + toEmail);
            }
        } catch (IOException ex) {
            System.err.println("Failed to send email: " + ex.getMessage());
        }
    }
    
    private String buildConfirmationEmail(String bookingRef, BigDecimal amount) {
        return "<html><body>" +
               "<h1>Booking Confirmed!</h1>" +
               "<p>Reference: " + bookingRef + "</p>" +
               "<p>Amount: $" + amount + "</p>" +
               "<p>Your tickets will be available at the gate.</p>" +
               "</body></html>";
    }
}
```

---

## PART 6: DEPLOY TO CLOUD (Optional, Later)

### **Deploy to Azure (5 minutes)**

```powershell
# Install Azure CLI: https://docs.microsoft.com/en-us/cli/azure/install-azure-cli-windows

# Login to Azure
az login

# Create resource group
az group create --name museum-rg --location eastus

# Create App Service Plan
az appservice plan create --name museum-plan --resource-group museum-rg --sku B1 --is-linux

# Create Web App
az webapp create --resource-group museum-rg --plan museum-plan --name museum-ticketing-app --runtime "java|17-java17"

# Deploy backend
cd backend
mvn clean package
az webapp deployment source config-zip --resource-group museum-rg --name museum-ticketing-app --src target/*.jar

# Deploy frontend
cd ../frontend
npm run build
az storage blob upload-batch --account-name museumstorage --container-name app --source build/
```

---

## 📋 COMPLETE CHECKLIST

### **Phase 1: Get Running (Today, 1 hour)**
- [ ] Kill any stuck processes: `taskkill /F /IM node.exe`
- [ ] Run frontend with Solution A: `npm run build` + `serve`
- [ ] Verify both ports working:
  - [ ] http://localhost:3000 (Frontend)
  - [ ] http://localhost:8080/api (Backend)
- [ ] Test chatbot with sample messages

### **Phase 2: Add GPT (Tomorrow, 30 min)**
- [ ] Get OpenAI API key from https://platform.openai.com/api-keys
- [ ] Add to application.yml: `openai.api-key: sk_...`
- [ ] Rebuild backend: `mvn clean install && mvn spring-boot:run`
- [ ] Test GPT responses in chatbot

### **Phase 3: Add Payments (This Week, 1 hour)**
- [ ] Create Stripe/PayPal account
- [ ] Get API keys
- [ ] Update PaymentService.java with real gateway
- [ ] Test with mock card: `4242 4242 4242 4242`

### **Phase 4: Add Emails (This Week, 30 min)**
- [ ] Create SendGrid account
- [ ] Get API key
- [ ] Create EmailService.java
- [ ] Test booking confirmation email

### **Phase 5: Deploy (Weekend, 1-2 hours)**
- [ ] Create Azure account
- [ ] Deploy backend to App Service
- [ ] Deploy frontend to Static Web Apps
- [ ] Update API endpoints in frontend config
- [ ] Test end-to-end on Azure

---

## 🎯 EXPECTED FINAL RESULT

```
Museum Ticketing System
├── ✅ Frontend (React) - http://yourdomain.com
├── ✅ Backend (Spring Boot) - http://api.yourdomain.com
├── ✅ Chatbot (GPT-Powered) - Real AI conversations
├── ✅ Payments (Stripe) - Real ticket sales
├── ✅ Emails (SendGrid) - Booking confirmations
└── ✅ Database (MySQL) - Azure Database for MySQL
```

**You can:**
- 💬 Chat naturally with AI chatbot
- 🎫 Book real museum tickets
- 💳 Process credit card payments
- 📧 Send confirmation emails
- 📊 View analytics dashboard
- 🌍 Support 4 languages

---

**Status:** Ready to implement!
**Estimated Time:** 2 days to production
**Total API Cost:** $5 (OpenAI) + $10 (Stripe) + $10 (SendGrid) = $25/month
