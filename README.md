# 💰 Expense Chatbot

AI-powered expense tracking and financial planning application built with Spring Boot backend and React frontend.

## 📋 Tech Stack
- **Backend**: Spring Boot 3.4.x + Spring AI + Ollama
- **Frontend**: React 18 + Vite + Redux Toolkit
- **UI Library**: @chatscope/chat-ui-kit-react
- **State Management**: Redux with Redux-Saga
- **HTTP Client**: Axios with interceptors
- **Database**: H2 (dev) / PostgreSQL (prod)
- **Build Tools**: Maven (backend), npm/Vite (frontend)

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

## 📁 Project Structure

```
expense-chatbot/
├── backend/                    # Spring Boot application
│   ├── src/main/java/         # Java source code
│   │   └── com/home/sing/expense_chatbot_backend/
│   │       ├── controller/    # REST controllers
│   │       ├── service/       # Business logic
│   │       ├── repository/    # Database access
│   │       ├── model/         # Entity models
│   │       ├── dto/           # Data transfer objects
│   │       └── config/        # Configuration classes
│   └── pom.xml               # Maven dependencies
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

### Expense Endpoints
- `GET /api/expenses` - Get all expenses (with filters)
- `POST /api/expenses` - Create a new expense
- `GET /api/expenses/{id}` - Get expense by ID
- `PUT /api/expenses/{id}` - Update an expense
- `DELETE /api/expenses/{id}` - Delete an expense
- `GET /api/expenses/total` - Get total expenses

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

This project is licensed under the MIT License.
