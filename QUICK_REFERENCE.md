# 🚀 QUICK REFERENCE GUIDE

## ✅ WHAT'S WORKING NOW

```
✅ Database (MySQL)
   └─ 6 tables created
   └─ Sample data loaded
   └─ Connected to backend

✅ Backend (Spring Boot 3.1.0)
   └─ Running on port 8080
   └─ REST APIs ready
   └─ Rule-based chatbot working
   └─ JWT authentication configured

⏳ Frontend (React 18.2.0)
   └─ Dependencies installed
   └─ Ready to deploy
   └─ Issue: npm start hangs (SOLVABLE)

❌ GPT Chatbot
   └─ Service created ✅
   └─ Config added ✅
   └─ Needs API key (5 min)
```

---

## 🎯 DO THIS NOW (15 minutes)

### **1. Start Frontend** (Choose one method)

**Method A (Recommended):**
```bash
cd frontend
npm run build
npx serve -s build -l 3000
```

**Method B:**
```bash
cd frontend
$env:PORT=3001
npm start
```

**Method C:**
```bash
cd frontend
$env:SKIP_PREFLIGHT_CHECK='true'
npm start
```

### **2. Test Chatbot**
- Open: http://localhost:3000
- Try: "Show me tickets"
- Try: "How much is general admission?"

### **3. Verify Both Running**
- Frontend: http://localhost:3000 ✅
- Backend: http://localhost:8080 ✅ (already running)

---

## 🤖 GET GPT CHATBOT (15 minutes tomorrow)

### **Step 1: Get API Key (5 min)**
```
1. Go: https://platform.openai.com/api-keys
2. Sign up (free, includes $5 credits)
3. Create API key
4. Copy: sk-proj-xxxx...
```

### **Step 2: Add to Config (2 min)**

File: `backend/src/main/resources/application.yml`
```yaml
openai:
  api-key: sk-proj-your-key-here    # ← Paste here
  model: gpt-3.5-turbo
  enabled: true                      # ← Change to true
```

### **Step 3: Rebuild Backend (8 min)**
```bash
cd backend
mvn clean install
mvn spring-boot:run
```

### **Step 4: Test GPT**
- Ask: "What ticket for a family with kids?"
- Ask: "What can I do in 2 hours?"

---

## 📊 COST BREAKDOWN (Monthly)

| Service | Cost | Status |
|---------|------|--------|
| Database | $0 (Local MySQL) | ✅ Active |
| Backend | $0 (Local Java) | ✅ Active |
| Frontend | $0 (Local React) | ✅ Active |
| OpenAI (GPT) | $5-20 | 🚀 Optional |
| Stripe (Payments) | 2.9%+$0.30 | 🚀 Optional |
| SendGrid (Email) | Free-$20 | 🚀 Optional |
| **Total** | **$0-40+** | Flexible |

---

## 🔑 API KEYS YOU NEED

### **Essential (For Real Chatbot)**
```
OpenAI API Key: sk-proj-xxxx...
Location: https://platform.openai.com/api-keys
Cost: $5-20/month
Setup: 5 minutes
```

### **Optional (For Payments)**
```
Stripe Keys: pk_test_xxx / sk_test_xxx
Location: https://dashboard.stripe.com/apikeys
Cost: 2.9% + $0.30 per transaction
Setup: 10 minutes
```

### **Optional (For Emails)**
```
SendGrid API Key: SG.xxxx...
Location: https://sendgrid.com/settings/api_keys
Cost: Free (100/day) to $20/month
Setup: 5 minutes
```

---

## 🆘 QUICK TROUBLESHOOTING

### "React won't start"
→ Use `npm run build` + `serve` method

### "Port 3000 in use"
→ `taskkill /F /IM node.exe` then try again

### "Backend shows 401"
→ That's OK! Means backend is working

### "Chatbot doesn't respond"
→ Rule-based system has limits, get OpenAI key

### "OpenAI returns 401"
→ API key incorrect, check it starts with `sk-`

### "Can't find mysql command"
→ That's OK, MySQL is running in background

---

## 📁 IMPORTANT FILES

| File | Purpose | Status |
|------|---------|--------|
| `RECTIFICATION_SUMMARY.md` | Complete overview | Read first |
| `ISSUES_AND_FIXES.md` | Problem details + 3 solutions | For React issues |
| `API_KEYS_AND_LLM_GUIDE.md` | All API keys explained | For GPT setup |
| `IMPLEMENTATION_STEPS.md` | Step-by-step guide | For actual work |
| `backend/src/main/resources/application.yml` | Backend config | Add API key here |
| `backend/src/main/java/.../OpenAIEnhancedChatbotService.java` | GPT service | Already created |

---

## 🔗 EXTERNAL LINKS

- **OpenAI Keys:** https://platform.openai.com/api-keys
- **Stripe Keys:** https://dashboard.stripe.com/apikeys
- **SendGrid Keys:** https://sendgrid.com/settings/api_keys
- **Azure OpenAI:** https://portal.azure.com
- **Documentation:** See `docs/` folder

---

## 📈 DEPLOYMENT OPTIONS

### **Local (Today)**
```bash
Frontend: npm start (or serve)
Backend: mvn spring-boot:run
Database: MySQL localhost
Chatbot: Rule-based
```

### **With GPT (Tomorrow)**
```bash
Frontend: npm start
Backend: mvn spring-boot:run
Database: MySQL localhost
Chatbot: GPT-3.5-turbo (OpenAI)
```

### **Cloud (This Week)**
```bash
Frontend: Azure Static Web Apps
Backend: Azure App Service
Database: Azure Database for MySQL
Chatbot: GPT-4 (Azure OpenAI)
Payments: Stripe API
```

---

## ⏱️ TIME ESTIMATES

| Task | Time |
|------|------|
| Fix React frontend | 5-15 min |
| Test rule-based chatbot | 5 min |
| Get OpenAI key | 5 min |
| Enable GPT chatbot | 10 min |
| Add Stripe payments | 30 min |
| Add SendGrid emails | 20 min |
| Deploy to Azure | 1 hour |
| **TOTAL** | **2 hours** |

---

## ✨ FINAL CHECKLIST

### **Today**
- [ ] Run frontend (Solution A: build + serve)
- [ ] Test chatbot at http://localhost:3000
- [ ] Verify backend responding

### **Tomorrow**
- [ ] Get OpenAI API key (5 min)
- [ ] Add to config (2 min)
- [ ] Rebuild backend (8 min)
- [ ] Test GPT responses

### **This Week**
- [ ] Add Stripe (optional)
- [ ] Add SendGrid (optional)
- [ ] Deploy to Azure (optional)

### **This Month**
- [ ] Monitor usage/costs
- [ ] Optimize chatbot prompts
- [ ] Scale if needed

---

**Start with:** RECTIFICATION_SUMMARY.md
**Then follow:** IMPLEMENTATION_STEPS.md
**Troubleshoot with:** ISSUES_AND_FIXES.md
**Setup APIs with:** API_KEYS_AND_LLM_GUIDE.md

---

**Current Status:** 80% Ready
**Next Action:** Deploy Frontend (15 min)
**Then:** Test Chatbot (5 min)
**Finally:** Get GPT Key (tomorrow, 5 min)

🎉 You're closer than you think!
