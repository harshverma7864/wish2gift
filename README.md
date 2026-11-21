# 🎁 GiftWish Portal

A modern gift registry platform for Indian weddings and celebrations. Let guests contribute to gifts you actually want!

## ✨ Features

- **Cash Fund** - Guests contribute any amount to bigger goals (honeymoon, home renovation)
- **Hindi Support** - Full bilingual support (English + हिंदी)
- **UPI Payments** - Razorpay integration with UPI, cards, net banking
- **Fee Transparency** - Clear breakdown of platform (2.5%) + gateway (2%) + GST (18%)
- **WhatsApp Sharing** - One-click share for Indian families
- **Email Notifications** - Bilingual email templates

## 🏗️ Architecture

```
┌─────────────────┐     ┌─────────────────┐
│   Frontend      │────▶│   API Gateway   │
│   (Angular 18)  │     │   (Spring)      │
└─────────────────┘     └────────┬────────┘
                                 │
        ┌────────────────────────┼────────────────────────┐
        │                        │                        │
        ▼                        ▼                        ▼
┌───────────────┐    ┌───────────────┐    ┌───────────────┐
│ User Service  │    │ Event Service │    │ Gift Service  │
└───────────────┘    └───────────────┘    └───────────────┘
        │                        │                        │
        ▼                        ▼                        ▼
┌───────────────┐    ┌───────────────┐    ┌───────────────┐
│Payment Service│    │Notif. Service │    │  PostgreSQL   │
└───────────────┘    └───────────────┘    └───────────────┘
```

## 🚀 Quick Start with Docker

### Prerequisites
- Docker Desktop installed
- Git

### Run the Application

1. **Clone and navigate:**
   ```bash
   cd giftshop
   ```

2. **Create environment file:**
   ```bash
   cp .env.example .env
   # Edit .env with your Razorpay keys
   ```

3. **Start everything:**
   ```bash
   docker-compose up -d
   ```

4. **Access the application:**
   - Frontend: http://localhost:4200
   - API Gateway: http://localhost:8080
   - Grafana: http://localhost:3000 (admin/admin123)
   - Prometheus: http://localhost:9090

### Stop the Application
```bash
docker-compose down
```

### View Logs
```bash
# All services
docker-compose logs -f

# Specific service
docker-compose logs -f payment-service
```

## 🛠️ Development Setup

### Backend (Java 17 + Spring Boot 3.2)

```bash
cd backend
mvn clean install
mvn spring-boot:run -pl user-service
```

### Frontend (Angular 18)

```bash
cd frontend
npm install
npm start
```

## 📁 Project Structure

```
giftshop/
├── backend/
│   ├── common/              # Shared DTOs, utilities
│   ├── user-service/        # Authentication, user management
│   ├── event-service/       # Events, wishlist, RSVP
│   ├── gift-service/        # Cash funds, contributions
│   ├── payment-service/     # Razorpay integration
│   ├── notification-service/# Email notifications
│   └── api-gateway/         # Route management
├── frontend/
│   └── src/
│       ├── app/
│       │   ├── core/        # Services, interceptors
│       │   ├── pages/       # Page components
│       │   └── shared/      # Reusable components
│       └── assets/
│           └── i18n/        # Translation files (en.json, hi.json)
├── docker/
│   ├── init-db.sql          # Database initialization
│   └── prometheus.yml       # Monitoring config
└── docker-compose.yml
```

## 🔐 Environment Variables

| Variable | Description | Default |
|----------|-------------|---------|
| RAZORPAY_KEY_ID | Razorpay API Key | - |
| RAZORPAY_KEY_SECRET | Razorpay Secret | - |
| SMTP_HOST | Email server | smtp.gmail.com |
| SMTP_USERNAME | Email username | - |
| SMTP_PASSWORD | Email password | - |

## 💳 Razorpay Setup

1. Create account at https://razorpay.com
2. Get test/live API keys from Dashboard > Settings > API Keys
3. Add keys to `.env` file
4. For webhooks, configure endpoint: `https://yourdomain.com/api/v1/payments/webhook`

## 📊 Monitoring

- **Prometheus**: Metrics collection at http://localhost:9090
- **Grafana**: Dashboards at http://localhost:3000
  - Default login: admin / admin123
  - Pre-configured datasource for Prometheus

## 🌐 API Endpoints

### Events
- `POST /api/v1/events` - Create event
- `GET /api/v1/events/{id}` - Get event details
- `POST /api/v1/events/{id}/rsvp` - Submit RSVP

### Payments
- `POST /api/v1/payments/create-order` - Create payment order
- `POST /api/v1/payments/verify` - Verify payment
- `POST /api/v1/payments/webhook` - Razorpay webhook

### Users
- `POST /api/v1/auth/register` - Register user
- `POST /api/v1/auth/login` - Login

## 🤝 Contributing

1. Fork the repository
2. Create feature branch (`git checkout -b feature/amazing`)
3. Commit changes (`git commit -m 'Add amazing feature'`)
4. Push to branch (`git push origin feature/amazing`)
5. Open Pull Request

## 📄 License

MIT License - feel free to use for your own projects!

---

Made with ❤️ for Indian celebrations 🇮🇳
