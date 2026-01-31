# 💰 Expense Chatbot

AI-powered expense tracking and financial planning application.

## Tech Stack
- **Backend**: Spring Boot 3.4.x + Spring AI + Ollama
- **Frontend**: React 18 + Vite
- **Database**: H2 (dev) / PostgreSQL (prod)

## Prerequisites
- Java 21
- Maven 3.8+
- Ollama running locally

## Quick Start

```bash
# Install Ollama
curl -fsSL https://ollama.com/install.sh | sh
ollama pull llama3.2

# Build everything
mvn clean install

# Run backend
cd backend && mvn spring-boot:run

# Run frontend (new terminal)
cd frontend && npm install && npm run dev