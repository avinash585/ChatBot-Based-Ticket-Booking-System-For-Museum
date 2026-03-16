# FIX CHATBOT - SIMPLE STEPS

## THE PROBLEM
Your chatbot shows "Sorry, I encountered an error" because the database is EMPTY. No tickets, no museums = chatbot can't respond.

## THE SOLUTION - 3 SIMPLE STEPS

### STEP 1: Open the Complete Setup File
1. In MySQL Workbench, click **File** → **Open SQL Script**
2. Navigate to your project folder
3. Open: `database/complete-setup.sql`

### STEP 2: Execute the Script
1. Click the **lightning bolt** icon ⚡ (or press Ctrl+Shift+Enter)
2. Wait 5-10 seconds for it to complete
3. You should see messages like:
   - "Users loaded: 2"
   - "Tickets loaded: 8"
   - "Museums loaded: 50"
   - "DATABASE SETUP COMPLETE!"

### STEP 3: Test the Chatbot
1. Go to your browser: http://localhost:3002
2. Refresh the page (F5)
3. Try these messages in the chatbot:
   - "hello"
   - "show me tickets"
   - "museums in Delhi"
   - "book a ticket"

## WHAT THE SCRIPT DOES
✅ Creates all database tables (users, tickets, museums, bookings, chat)
✅ Loads 2 sample users (admin and demo_user)
✅ Loads 8 different ticket types
✅ Loads 50 Indian museums with shows and facilities
✅ Verifies everything loaded correctly

## EXPECTED CHATBOT RESPONSES

**When you type "hello":**
- Chatbot: "Hello! Welcome to the Museum Ticketing System..."

**When you type "show me tickets":**
- Chatbot: Lists all 8 ticket types with prices

**When you type "museums in Delhi":**
- Chatbot: Lists all Delhi museums (National Museum, National Science Centre, etc.)

**When you type "book a ticket":**
- Chatbot: "I can help you book tickets! Please select a ticket type..."

## IF IT STILL DOESN'T WORK

1. Check backend is running:
   - Open http://localhost:8080/api/tickets
   - Should show JSON with ticket data

2. Check database connection:
   - In MySQL Workbench: `SELECT COUNT(*) FROM tickets;`
   - Should return: 8

3. Check browser console:
   - Press F12 in browser
   - Look for any red error messages

## YOUR SYSTEM STATUS
- ✅ Backend: Running on port 8080
- ✅ Frontend: Running on port 3002
- ✅ Database: Connected (but was empty)
- ⚠️ Groq AI: Disabled (using rule-based chatbot)

After running the SQL script, your chatbot will work perfectly!
