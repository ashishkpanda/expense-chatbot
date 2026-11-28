# 💰 Expense Chatbot

[![CI](https://github.com/ashishkpanda/expense-chatbot/actions/workflows/ci.yml/badge.svg)](https://github.com/ashishkpanda/expense-chatbot/actions/workflows/ci.yml)

AI-powered expense tracking and financial planning application built with Spring Boot backend and React frontend. Log expenses in plain language ("I spent $50 on lunch"), set budgets and track savings goals through chat, with an LLM answering questions from your own spending data.

## 🌐 Live demo

**https://expense-chatbot-frontend.onrender.com**

- Hosted on Render's free tier: the first load after ~15 minutes idle can take up to a minute while the services wake up.
- The AI replies need an LLM endpoint. Locally they run on Ollama (see Getting Started); on the hosted demo they work only when a model endpoint is configured.

## 📋 Tech Stack
- **Backend**: Spring Boot 4.0.2 + Spring AI + Ollama
- **Frontend**: React 19 + Vite + Redux Toolkit
- **UI Library**: @chatscope/chat-ui-kit-react
- **State Management**: Redux with Redux-Saga
- **HTTP Client**: Axios with interceptors
- **Database**: H2 (in-memory)
- **Build Tools**: Maven (backend), npm/Vite (frontend)
- **Monitoring**: Spring Boot Actuator

## ✨ Features

### Natural Language Expense Tracking
- **Chat-based Entry**: "I spent $50 on lunch" - automatically creates expense
- **Smart Category Detection**: Recognizes Food, Transportation, Entertainment, Utilities, Health
- **Manual Entry**: Quick action button with form for explicit expense creation

### Budget Management
- **Set Budgets via Chat**: "Set food budget to $500"
- **Visual Budget Tracking**: See spending vs. budget with progress bars
- **Monthly Budget Periods**: Automatic period management

### AI-Powered Insights
- **Context-Aware Responses**: AI knows your spending patterns
- **Financial Summaries**: Total expenses, recent transactions, category breakdowns
- **Smart Recommendations**: Based on your actual spending data

### Savings Goals
- **Track Multiple Goals**: Monitor progress toward financial targets
- **Progress Visualization**: See how close you are to each goal
- **Automatic Completion**: Goals auto-complete when targets are reached

### Health Monitoring
- **Ollama Service Status**: Monitor AI service availability at `/api/health`
- **Actuator Endpoints**: Full application metrics at `/actuator/health`
- **Component Health**: Database, disk space, liveness, readiness probes

## 🛠️ Prerequisites

### Required
- **Java 21** or higher
- **Maven 3.8+**
- **Node.js 16+** and npm 8+
- **Ollama** (for AI features)

## 🚀 Getting Started for New Joiners

### Step 1: Clone & Setup
```bash
git clone <your-repo-url>
cd expense-chatbot
```

### Step 2: Start Ollama (if using AI features)
```bash
ollama serve
```

### Step 3: Start Backend (Spring Boot)

In one terminal:
```bash
cd backend
mvn clean install
mvn spring-boot:run
```

Backend runs on: `http://localhost:8080`

### Step 4: Start Frontend (React + Vite)

In another terminal:
```bash
cd frontend
npm install
npm run dev
```

Frontend runs on: `http://localhost:5173`

### Step 5: Verify Everything is Running

1. Open your browser to `http://localhost:5173`
2. Check the chat interface loads
3. Try sending a message to verify backend connection
4. Check health endpoints:
   - Ollama health: `http://localhost:8080/api/health`
   - Actuator health: `http://localhost:8080/actuator/health`

## 🧪 Quick Testing Guide

### Test Natural Language Expense Entry
```
Chat: "I spent $50 on lunch"
Expected: ✅ Added! Food expense of $50.00 for 'lunch'. Total spent this month: $50.00
```

### Test Manual Expense Entry
1. Click "➕ Add Expense" button
2. Fill form: Description: "Coffee", Amount: 5.50, Category: Food
3. Click "Add Expense"
4. Success notification appears

### Test Budget Setting
```
Chat: "Set food budget to $500"
Expected: ✅ Budget set! Food category now has a $500.00 budget for this month.
```

### Test Expense Viewing
1. Click "📊 View Expenses" button
2. See table with all expenses and total

### Category Keywords
The system recognizes these keywords for automatic categorization:
- **Food**: lunch, dinner, breakfast, restaurant, cafe, groceries, pizza
- **Transportation**: taxi, uber, bus, train, gas, parking
- **Entertainment**: movie, cinema, game, concert, ticket
- **Utilities**: electricity, water, internet, rent, phone, bill
- **Health**: medicine, doctor, hospital, pharmacy, dental

## 📁 Project Structure

```
expense-chatbot/
├── backend/                    # Spring Boot application
│   ├── src/main/java/         # Java source code
│   │   └── com/home/sing/expense_chatbot_backend/
│   │      Endpoints
- `GET /api/budgets` - Get all budgets
- `POST /api/budgets` - Create a new budget
- `GET /api/budgets/{id}` - Get budget by ID
- `PUT /api/budgets/{id}` - Update a budget
- `DELETE /api/budgets/{id}` - Delete a budget

### Category Endpoints
- `GET /api/categories` - Get all categories
- `POST /api/categories` - Create a new category

### Savings Goal Endpoints
- `GET /api/savings-goals` - Get all savings goals
- `POST /api/savings-goals` - Create a new savings goal
- `PUT /api/savings-goals/{id}` - Update a savings goal
- `POST /api/savings-goals/{id}/contribute` - Add contribution
- `DELETE /api/savings-goals/{id}` - Delete a savings goal

### Health Endpoints
- `GET /api/health` - Ollama service health status
- `GET /actuator/health` - Application health (actuator)
- `GET /actuator/metrics` - Application metrics
- `GET /actuator/env` - Environment properties
│
└── frontend/                   # React + Vite application
    ├── src/
    │   ├── components/       # React components
    │   │   ├── chat/        # Chat components
    │   │   └── insights/    # Insights panel
    │   ├── redux/           # Redux state management
    │   ├── services/        # API service clients
    │   ├── styles/          # CSS stylesheets
    │   ├── App.jsx          # Root component
    │   └── main.jsx         # Entry point
    └── package.json         # npm dependencies
```

## 🔌 API Endpoints

### Chat Endpoints
- `POST /api/chat` - Send a chat message
- `GET /api/chat/history/{sessionId}` - Get chat history

###🏗️ Architecture

### Backend Components
- **Controllers**: REST API endpoints (Chat, Expense, Budget, Category, SavingsGoal, Health)
- **Services**: Business logic (AIService, ExpenseService, BudgetService, etc.)
- **Repositories**: JPA data access layer
- **Models**: JPA entities (Expense, Budget, Category, SavingsGoal, ChatMessage)
- **DTOs**: Request/Response objects for API communication
- **Config**: CORS, AI client, OpenAPI configuration
- **Health**: Custom Ollama health indicator

### Frontend Components
- **ChatContainer**: Main chat interface with quick actions
- **AddExpenseForm**: Modal form for manual expense entry
- **InsightsPanel**: Sidebar for expenses, budgets, goals, and analytics
- **NotificationCenter**: Toast notifications for user feedback

### Redux State Management
- **chatSlice**: Chat messages, session ID, typing indicator
- **expenseSlice**: Expenses, filters, loading states
- **notificationSlice**: Toast notifications
- **Sagas**: Async operations (chatSaga, expenseSaga)

### AI Integration
- **IntentParser**: Detects user intent (ADD_EXPENSE, SET_BUDGET, QUERY)
- **Category Detection**: Maps keywords to expense categories
- **Context Building**: Provides financial data to AI for informed responses


### Chat message not creating expense
- Check that category keyword is recognized (see Category Keywords above)
- Verify amount format: $50 or 50 (both work)
- Check backend logs for intent detection
- Ensure category exists in database

### Ollama not responding
```bash
ollama list                    # Verify Ollama is installed
ollama run llama3.2            # Test Ollama directly
curl http://localhost:11434    # Check if Ollama server is running
```

### Database issues
- Access H2 Console: `http://localhost:8080/h2-console`
- JDBC URL: `jdbc:h2:mem:expensedb`
- Username: `sa`
- Password: (leave empty)
### Budget, Category & Savings Endpoints
- `GET /api/budgets` - Get all budgets
- `POST /api/budgets` - Create a new budget
- `GET /api/categories` - Get all categories
- `POST /api/categories` - Create a new category
- `GET /api/savings-goals` - Get all savings goals
- `POST /api/savings-goals` - Create a new savings goal

## 🧠 Redux State Management

The frontend uses Redux Toolkit with Redux-Saga:

- **chatSlice**: Manages chat messages, session ID, typing indicator
- **expenseSlice**: Manages expenses, filters, and loading states
- **Sagas**: Handle async operations (chatSaga, expenseSaga)

## 🐛 Troubleshooting
🔧 Configuration

### Backend Configuration
Edit `backend/src/main/resources/application.properties`:

```properties
# Ollama AI
spring.ai.ollama.base-url=http://localhost:11434
spring.ai.ollama.chat.options.model=llama3.2

# Database
spring.datasource.url=jdbc:h2:mem:expensedb

# CORS
cors.allowed-origins=http://localhost:5173,http://localhost:3000

# Actuator
management.endpoints.web.exposure.include=health,info,metrics,env
management.endpoint.health.show-details=always
```

### Frontend Configuration
Edit `frontend/src/services/apiClient.js` to change API base URL if needed.

## 
### Backend won't start
```bash
lsof -i :8080              # Check if port is in use
mvn clean install -U       # Clean and rebuild
java -version              # Check Java version
```

### Frontend won't start
```bash
rm -rf node_modules package-lock.json
npm install
npm cache clean --force
```

### API calls failing
- Ensure backend is running on `http://localhost:8080`
- Check browser console (F12) for CORS errors
- Verify API URL in `src/services/apiClient.js`

## 📝 Development Workflow

### Frontend Changes
- Changes auto-reload via Vite HMR (Hot Module Replacement)
- Check browser console for errors

### Backend Changes
- Requires restarting `mvn spring-boot:run`

### Building for Production

```bash
# Backend
cd backend && mvn clean package

# Frontend
cd frontend && npm run build
```

## 🤝 Contributing

1. Create a feature branch: `git checkout -b feature/your-feature`
2. Commit changes: `git commit -am 'Add feature'`
3. Push and submit a pull request

## 📄 License

This project is licensed under the MIT License — see [LICENSE](LICENSE).
