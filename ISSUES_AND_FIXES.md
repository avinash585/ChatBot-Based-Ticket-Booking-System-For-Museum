# 🔧 MUSEUM TICKETING SYSTEM - ISSUES & RECTIFICATION STEPS

## ✅ COMPLETED STEPS

### **STEP 1: Database ✅ FIXED**
- **Issue:** Tables not initialized
- **Status:** ✅ All 6 tables created in `museum_ticketing` database
- **Tables:** users, tickets, bookings, booking_items, chat_conversations, chat_messages

### **STEP 2: Backend ✅ FIXED**  
- **Issue:** Spring Boot 3.1.0 not running
- **Status:** ✅ Running on port 8080 (Java process PID: 29532)
- **Endpoint:** http://localhost:8080/api
- **Database:** Connected and operational

---

## ⚠️ CURRENT ISSUES & SOLUTIONS

### **ISSUE 1: React Frontend Hangs on Windows**

**Problem:** `npm start` stalls and never reaches port 3000

**Root Cause:** 
- react-scripts v5.0.1 has compatibility issues with Windows 11
- Webpack compilation timeout

**Solution A: Kill and Use Alternative Port**
```powershell
# Kill any hanging npm processes
taskkill /F /IM node.exe

# Set port and try again
$env:PORT=3001
cd "C:\Users\avina\Downloads\Chatbot based Ticket Booking System\frontend"
npm start
```

**Solution B: Use Build + Serve (Recommended)**
```powershell
cd "C:\Users\avina\Downloads\Chatbot based Ticket Booking System\frontend"
npm run build
npx serve -s build -l 3000
```

**Solution C: Use React Dev Server with Workaround**
```powershell
$env:SKIP_PREFLIGHT_CHECK='true'
$env:DANGEROUSLY_DISABLE_HOST_CHECK='true'
$env:WDS_SOCKET_HOST='localhost'
$env:WDS_SOCKET_PORT='3000'
npm start
```

---

## 🤖 LLM & API KEYS REQUIRED FOR GPT-LIKE CHATBOT

### **Current Status: Rule-Based Chatbot (NOT AI)**
Your system currently uses **pattern matching** - NOT true AI:
```
User: "show me tickets"
→ Regex detects "ticket" keyword
→ Returns hardcoded list from database
✗ Not intelligent conversation
✗ Fails on synonyms ("show me passes", "what tickets exist?")
✗ No natural language understanding
```

### **TO MAKE IT REAL GPT-LIKE, YOU NEED:**

#### **Option 1: OpenAI GPT-4/GPT-3.5 Turbo ⭐ RECOMMENDED**

**Cost:** $5-20/month (for moderate chatbot usage)

**What You Get:**
- Natural language understanding
- Context-aware responses
- Can handle variations in user input
- Intelligent booking recommendations

**API Key Required:** `sk-...` from https://platform.openai.com/api-keys

**How to Get:**
1. Create account at https://platform.openai.com
2. Go to API keys section
3. Create new secret key
4. Copy and save securely

**Add to application.yml:**
```yaml
openai:
  api-key: sk_xxxxxxxxxxxx
  model: gpt-3.5-turbo  # or gpt-4
  temperature: 0.7
```

**Example Behavior:**
```
User: "I want to book 2 tickets for tomorrow"
GPT Response: "Great! I found 2 general admission tickets available for tomorrow at $15 each ($30 total). They include access to all permanent exhibitions and the planetarium. Would you like to proceed with the booking?"
```

#### **Option 2: Google Gemini API**

**Cost:** Free tier (60 req/min), then $0.005 per 1K tokens

**API Key:** https://ai.google.dev

**Why Choose:**
- Free tier is generous
- Excellent for non-critical features
- Google's latest AI model

---

#### **Option 3: Azure OpenAI (Enterprise)**

**Cost:** Pay-as-you-go ($0.001-0.003 per 1K tokens)

**Keys Required:**
- API Key
- Endpoint URL
- Deployment name

**Why Choose:**
- Runs in your Azure region
- GDPR compliant
- Enterprise support

---

#### **Option 4: Local LLM (Offline, Free)**

**Tool:** Ollama or Hugging Face Transformers

**Cost:** Free (runs locally)

**Why Choose:**
- No API costs
- Data stays private
- Works offline
- Slower response (2-5 sec vs 0.5 sec for GPT)

**How to Run:**
```powershell
# Install Ollama from https://ollama.ai
ollama pull mistral

# Then in your Java app:
# http://localhost:11434/api/generate
```

---

### **Other API Keys You'll Need (Optional but Recommended)**

#### **1. Payment Gateway** (for real ticket purchases)

Choose ONE:
- **Stripe**: `sk_test_...` from https://dashboard.stripe.com/apikeys
- **PayPal**: Business account API credentials
- **Razorpay**: Key + Secret from https://dashboard.razorpay.com/
- **Square**: Access Token from https://developer.squareup.com/

**Current Status:** Mock payment (fake processing only)

#### **2. Email Service** (for booking confirmations)

- **SendGrid**: API Key from https://sendgrid.com
- **Mailgun**: API Key from https://mailgun.com
- **AWS SES**: Access Key + Secret

**Current Status:** Email sending not implemented

---

## 🚀 IMPLEMENTATION ROADMAP

### **Quick Start (Rule-Based, TODAY):**
1. Fix React frontend startup ← **YOU ARE HERE**
2. Access chatbot at http://localhost:3000
3. Test with: "show me tickets", "book 2 general tickets"

### **Upgrade to GPT (TOMORROW, 30 mins):**
1. Get OpenAI API key (free trial: $5)
2. Create `OpenAIEnhancedChatbotService.java`
3. Update `ChatbotController.java` to use OpenAI
4. Update `application.yml` with API key
5. Test: "I want to visit tomorrow, which tickets are best?"

---

## 📋 STEP-BY-STEP CHECKLIST

### **TODAY: Get Frontend Running**
- [ ] Kill hanging node processes: `taskkill /F /IM node.exe`
- [ ] Try Solution B (build + serve): More reliable on Windows
- [ ] Verify frontend loads: http://localhost:3000
- [ ] Test chatbot with sample messages

### **TOMORROW: Add Real Chatbot**
- [ ] Create OpenAI account (2 min)
- [ ] Get API key (30 sec)
- [ ] Implement GPT integration in backend (15 min)
- [ ] Test: Ask "What's the best ticket for a full museum experience?"

### **LATER: Production Setup**
- [ ] Add payment gateway (Stripe recommended)
- [ ] Add email notifications
- [ ] Set up error logging (Sentry)
- [ ] Deploy to cloud (Azure App Service + MySQL)

---

## 📞 TROUBLESHOOTING

### "React won't start"
→ Use Solution B (npm run build + serve)

### "Backend shows 401 Unauthorized"
→ Normal! Frontend will handle authentication. This proves backend is working.

### "Chatbot doesn't understand my questions"
→ Rule-based system has limited understanding. Upgrade to GPT.

### "Port 3000 already in use"
→ `taskkill /F /IM node.exe` then try again

### "Cannot find mysql command"
→ MySQL is installed but not in PATH. It's working fine (database initialized).

---

## 🎯 RECOMMENDED NEXT STEPS

**Priority 1 (Today):**
- Get React frontend working
- Verify backend + database connection

**Priority 2 (Tomorrow):**
- Get OpenAI API key ($5 one-time)
- Integrate GPT into chatbot service

**Priority 3 (This Week):**
- Add payment gateway for real bookings
- Set up email notifications

---

**Questions?** Check `docs/API_DOCUMENTATION.md` and `docs/LLM_INTEGRATION_GUIDE.md`
