# 🔑 API KEYS & LLM INTEGRATION GUIDE

## 📋 COMPLETE LIST OF REQUIRED API KEYS

### **TIER 1: CRITICAL (Required to Run)**
✅ Already have / ✓ Configured

- [ ] **MySQL Database Credentials** ✅
  - Username: `root`
  - Password: `Avinash@9005` (in application.yml)
  - Database: `museum_ticketing`

- [ ] **JWT Secret** ✅
  - Pre-configured: `mySecretKey123456789012345678901234567890`

---

### **TIER 2: ESSENTIAL (For Real GPT Chatbot)**
⏳ Need to provide

#### **Option A: OpenAI (GPT-3.5 Turbo / GPT-4) ⭐ RECOMMENDED**

| Property | Value |
|----------|-------|
| **Cost** | $5-20/month (pay-as-you-go) |
| **Speed** | 0.5-1 sec response time |
| **Quality** | Best natural language understanding |
| **Setup Time** | 5 minutes |

**HOW TO GET OpenAI API Key:**

1. Go to https://platform.openai.com/api-keys
2. Sign up (free account)
3. Click "Create new secret key"
4. Copy the key (starts with `sk-`)
5. Add to your system

**WHERE TO ADD THE KEY:**

**Method 1: Environment Variable (Recommended)**
```powershell
# Windows PowerShell
$env:OPENAI_API_KEY = "sk_your_key_here"

# Or set permanently:
[Environment]::SetEnvironmentVariable("OPENAI_API_KEY", "sk_your_key_here", "User")
```

**Method 2: Direct in application.yml**
```yaml
openai:
  api-key: sk_your_actual_key_here
  model: gpt-3.5-turbo
  enabled: true
```

**Method 3: .env file (using Spring Boot)**
Create `.env` in project root:
```
OPENAI_API_KEY=sk_your_key_here
```

**PRICING:**
- **GPT-3.5-Turbo:** $0.0015 per 1K input tokens, $0.002 per 1K output tokens
- **GPT-4:** $0.03 per 1K input tokens, $0.06 per 1K output tokens
- **Free trial:** $5 credit (expires in 3 months)

**EXAMPLE USAGE:**
Once configured, chatbot will respond:
```
User: "I want to visit the museum tomorrow. What ticket should I get?"

GPT Response: "Great choice! For a full museum experience tomorrow, I'd recommend:
- General Admission ($15) - includes all permanent exhibitions and planetarium
- Special Exhibition ticket ($25) - if you want our space exploration exhibit too

What time are you planning to visit? That helps me check availability."
```

---

#### **Option B: Google Gemini (Alternative)**

| Property | Value |
|----------|-------|
| **Cost** | Free tier (60 requests/min), then $0.005/1K tokens |
| **Speed** | 1-2 sec response time |
| **Quality** | Very good |
| **Setup Time** | 5 minutes |

**HOW TO GET:**
1. Visit https://ai.google.dev
2. Click "Get API Key"
3. Create new project
4. Copy API key (starts with `AIza`)

**WHERE TO ADD:**
```yaml
gemini:
  api-key: AIza_your_key_here
  enabled: false  # Set to true when ready
```

---

#### **Option C: Azure OpenAI (Enterprise)**

| Property | Value |
|----------|-------|
| **Cost** | $0.001-0.003 per 1K tokens |
| **Speed** | 0.5-1 sec |
| **Quality** | Same as OpenAI (Microsoft hosted) |
| **Setup Time** | 15 minutes |

**KEYS NEEDED:**
1. **API Key:** From Azure Portal
2. **Endpoint:** `https://your-resource.openai.azure.com/`
3. **Deployment Name:** The model you deployed

**HOW TO GET:**
1. Create Azure account (requires credit card)
2. Create "Cognitive Services" → "Language" → "OpenAI"
3. Go to "Keys and Endpoint"
4. Copy Key1 and Endpoint URL

**WHERE TO ADD:**
```yaml
azure-openai:
  api-key: xxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxx
  endpoint: https://your-resource.openai.azure.com/
  deployment-name: gpt-35-turbo
  enabled: false
```

---

#### **Option D: Local LLM (Offline, Free)**

| Property | Value |
|----------|-------|
| **Cost** | Free |
| **Speed** | 2-5 sec response time |
| **Quality** | Good for basic conversations |
| **Setup Time** | 10 minutes |

**RECOMMENDED TOOLS:**
- **Ollama** (Easiest): https://ollama.ai
- **LLaMA 2** (Free model)
- **Mistral** (Better quality)

**HOW TO SETUP:**
```powershell
# 1. Download Ollama from https://ollama.ai
# 2. Install and run

ollama pull mistral  # Downloads the model (~5GB)

# 3. It starts server on http://localhost:11434
```

**ENDPOINT:**
```yaml
local-llm:
  endpoint: http://localhost:11434/api/generate
  model: mistral
  enabled: false
```

**PROS:**
- No API costs
- Data stays private on your machine
- Works offline

**CONS:**
- Slower response (2-5 sec vs 0.5 sec)
- Requires 8GB+ RAM
- Lower quality responses

---

### **TIER 3: OPTIONAL (For Enhanced Features)**

#### **Payment Gateway** (For Real Ticket Purchases)

Choose ONE:

**Stripe** (Most Popular)
```yaml
stripe:
  public-key: pk_test_xxxxx
  secret-key: sk_test_xxxxx
  enabled: false
```
- Get keys from: https://dashboard.stripe.com/apikeys
- Free test mode, $0 setup fee
- 2.9% + $0.30 per transaction

**PayPal**
```yaml
paypal:
  client-id: xxxxx
  client-secret: xxxxx
  mode: sandbox  # or live
  enabled: false
```
- Sign up at: https://developer.paypal.com
- 2.9% + $0.30 per transaction

**Razorpay** (India-focused)
```yaml
razorpay:
  key-id: rzp_test_xxxxx
  key-secret: xxxxx
  enabled: false
```
- Get keys from: https://dashboard.razorpay.com
- 1.99% fees
- Supports Indian payments

---

#### **Email Service** (For Booking Confirmations)

**SendGrid** (Easiest)
```yaml
sendgrid:
  api-key: SG.xxxxxxxxxxxxxxxxxxxxxxxx
  from-email: bookings@museum.com
  enabled: false
```
- Free tier: 100 emails/day
- Get key from: https://sendgrid.com

**Mailgun**
```yaml
mailgun:
  api-key: key-xxxxxxxxxxxxxxxxxxxxxxxx
  domain: sandboxxx.mailgun.org
  enabled: false
```
- Free tier: 100 emails/month

---

## 🚀 QUICK START GUIDE

### **TODAY: Get Running WITHOUT AI**
```yaml
# application.yml - Current state
openai:
  enabled: false  # Using rule-based chatbot
```
- Chatbot uses pattern matching
- Limited but functional
- No API keys needed

### **TOMORROW: Add OpenAI GPT**

**Step 1:** Get API Key (5 min)
- Visit https://platform.openai.com/api-keys
- Create account
- Copy API key (e.g., `sk-proj-abc123...`)

**Step 2:** Add to application.yml
```yaml
openai:
  api-key: sk-proj-abc123...  # Paste your key here
  model: gpt-3.5-turbo
  enabled: true              # Enable GPT mode
```

**Step 3:** Rebuild backend
```powershell
cd backend
mvn clean install
mvn spring-boot:run
```

**Step 4:** Test chatbot
- Go to http://localhost:3000
- Ask: "What's the best ticket for a 2-hour museum visit?"
- ✅ GPT will give intelligent answer

---

## 🔐 SECURITY BEST PRACTICES

### **NEVER:**
- Commit API keys to Git
- Paste keys in public chat
- Share keys via email
- Use same key for dev + production

### **ALWAYS:**
- Use environment variables for production
- Rotate keys every 3 months
- Use separate keys for test and production
- Store in `.env` file (not in version control)

**Example .env file:**
```
OPENAI_API_KEY=sk_live_xxx
STRIPE_SECRET_KEY=sk_live_xxx
SENDGRID_API_KEY=SG.xxx
```

**Add to .gitignore:**
```
.env
.env.local
application-prod.yml
```

---

## 📊 COST COMPARISON

| Option | Monthly Cost | Quality | Speed | Setup |
|--------|------------|---------|-------|-------|
| **Rule-Based (Current)** | $0 | Low | Fast | ✅ Done |
| **OpenAI GPT-3.5** | $5-20 | Excellent | Fast | 5 min |
| **Google Gemini** | $0-5 | Very Good | Medium | 5 min |
| **Azure OpenAI** | $10-50 | Excellent | Fast | 15 min |
| **Local LLM** | $0 | Good | Slow | 10 min |

**Recommendation:** Start with **OpenAI GPT-3.5-Turbo**
- Best balance of cost and quality
- Free $5 trial included
- Most reliable

---

## ✅ INTEGRATION CHECKLIST

- [ ] **Database:** ✅ MySQL configured (Avinash@9005)
- [ ] **Backend:** ✅ Spring Boot running on :8080
- [ ] **Frontend:** ⏳ React starting (Solutions in ISSUES_AND_FIXES.md)
- [ ] **Rule-Based Chatbot:** ✅ Working without API key
- [ ] **OpenAI Integration:** 🚧 Service created, needs API key
- [ ] **Payment Gateway:** ⏳ Optional - Stripe/PayPal ready
- [ ] **Email Notifications:** ⏳ Optional - SendGrid ready

---

## 🆘 TROUBLESHOOTING

### "OpenAI API returns 401 Unauthorized"
→ Check API key is correct (should start with `sk-`)

### "Response time is too slow"
→ GPT-3.5-turbo typically 0.5-1 sec
→ If >5 sec, check network or use GPT-4 (faster on some queries)

### "I'm getting 'invalid_request_error'"
→ Check model name matches your account (gpt-3.5-turbo vs gpt-4)

### "Free trial expired, what now?"
→ Add credit card to OpenAI account
→ Or switch to Gemini (free tier) or local LLM

---

## 📞 SUPPORT RESOURCES

- **OpenAI:** https://help.openai.com
- **Azure OpenAI:** https://learn.microsoft.com/en-us/azure/ai-services/openai/
- **Google Gemini:** https://ai.google.dev/docs
- **Stripe:** https://stripe.com/docs
- **SendGrid:** https://docs.sendgrid.com

---

**Next Steps:**
1. ✅ Database working
2. ✅ Backend running
3. ⏳ Get React frontend working (see ISSUES_AND_FIXES.md)
4. 🚀 (Optional) Get OpenAI key and enable GPT mode
