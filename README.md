# ShopSphere – E-Commerce Microservices Platform

A full-stack e-commerce application built using **Java 17, Spring Boot, React, MySQL, Apache Kafka and Docker**.

ShopSphere follows a microservices architecture with separate services for authentication, product management, orders, payments, notifications and Saga orchestration.

The project demonstrates practical backend engineering concepts including JWT authentication, role-based authorization, internal service authentication, asynchronous event-driven communication, payment gateway integration and distributed workflow coordination.

---

## Features

- User registration and login with JWT authentication.
- Password hashing using BCrypt.
- Role-based access control for customers and administrators.
- Product catalog and inventory management.
- Shopping cart and checkout.
- Order creation and order history.
- Razorpay payment gateway integration (test mode).
- Dedicated Saga Orchestrator service.
- Kafka-based asynchronous order confirmation events.
- Email notifications using Mailtrap SMTP.
- Eureka service discovery.
- Dockerized backend services.
- React-based storefront.

---

## Technology Stack

| Area | Technologies |
|---|---|
| Backend | Java 17, Spring Boot |
| Security | Spring Security, JWT, BCrypt |
| Frontend | React 19, Vite |
| Database | MySQL 9.7 |
| Messaging | Apache Kafka 4.1.1 |
| Service Discovery | Netflix Eureka |
| Payment Gateway | Razorpay |
| Email | Mailtrap SMTP |
| Containerization | Docker, Docker Compose |
| Build Tools | Maven, npm |

---

## Architecture

ShopSphere is organized into independently deployable backend services.

| Service | Port | Responsibility |
|---|---:|---|
| Auth Service | 8080 | User registration, login and JWT authentication |
| Product Service | 8081 | Product catalog and inventory |
| Order Service | 8082 | Order creation and order management |
| Payment Service | 8083 | Razorpay payment processing and verification |
| Notification Service | 8084 | Email notifications |
| Saga Orchestrator | 8085 | Distributed order workflow coordination |
| Eureka Discovery Server | 8761 | Service registration and discovery |
| MySQL | 3307 | Persistent relational data |
| Kafka | 9092 | Asynchronous event messaging |
| React Frontend | 5173 | Customer storefront |

### High-level architecture

```mermaid
flowchart TB
    UI[React Frontend]

    AUTH[Auth Service]
    PRODUCT[Product Service]
    ORDER[Order Service]
    PAYMENT[Payment Service]
    SAGA[Saga Orchestrator]
    NOTIFY[Notification Service]

    EUREKA[Eureka Discovery Server]
    MYSQL[(MySQL)]
    KAFKA[(Apache Kafka)]
    RAZORPAY[Razorpay]
    MAIL[Mailtrap SMTP]

    UI --> AUTH
    UI --> PRODUCT
    UI --> ORDER
    UI --> PAYMENT

    AUTH --> MYSQL
    PRODUCT --> MYSQL
    ORDER --> MYSQL
    PAYMENT --> MYSQL
    SAGA --> MYSQL
    NOTIFY --> MYSQL

    ORDER <--> SAGA
    PAYMENT --> RAZORPAY
    ORDER --> KAFKA
    KAFKA --> NOTIFY
    NOTIFY --> MAIL

    AUTH -.-> EUREKA
    PRODUCT -.-> EUREKA
    ORDER -.-> EUREKA
    PAYMENT -.-> EUREKA
    SAGA -.-> EUREKA
    NOTIFY -.-> EUREKA
```

---

## Security Implementation

Security is implemented using Spring Security and JSON Web Tokens.

### 1. Password hashing

- Passwords are hashed using BCrypt.
- Plain-text passwords are not stored in the database.
- New registrations receive the `CUSTOMER` role by default.

### 2. JWT authentication

- Users authenticate using email and password.
- Auth Service generates a signed JWT after successful login.
- The token contains the user's email, role, issue time and expiration.
- Protected requests include the token in the Authorization header.

Example:

```http
Authorization: Bearer <JWT_TOKEN>
```

- Custom JWT authentication filters validate incoming tokens.
- Invalid or expired tokens do not establish an authenticated security context.
- The backend uses stateless session management.

### 3. Role-based authorization

Spring Security restricts access based on user roles.

| Role | Permissions |
|---|---|
| CUSTOMER | Customer-facing authenticated APIs |
| ADMIN | Administrative APIs and permitted customer operations |

### 4. Internal service authentication

ShopSphere uses a separate internal service token for trusted backend-to-backend communication.

This is different from JWT authentication.

**JWT token:**
- Represents an individual authenticated user.
- Carries user identity and role information.
- Used when a user accesses protected APIs.

**Internal service token:**
- Used to protect selected internal service operations.
- Configured through the `INTERNAL_SERVICE_TOKEN` environment variable.
- Kept on the backend and must never be exposed to the React frontend.
- Separates trusted service communication from normal customer requests.

### 5. CORS and CSRF

- CORS is configured for the local frontend origin: `http://localhost:5173`.
- CSRF protection is disabled for the stateless API configuration.
- Production deployment should use the actual frontend domain and review the security configuration.

### 6. Secrets management

Sensitive values are supplied using environment variables rather than hardcoded credentials.

Examples:

- JWT signing secret
- Internal service token
- Database credentials
- Razorpay secret
- Mailtrap SMTP credentials

Actual `.env` files must never be committed to GitHub.

---

## Razorpay Payment Gateway Integration

ShopSphere integrates **Razorpay** to process payments during checkout.

The integration uses Razorpay's test environment so developers can test the complete payment flow without processing real transactions.

### 1. Create a Razorpay account

1. Visit [Razorpay](https://razorpay.com/).
2. Create an account or sign in.
3. Open the Razorpay Dashboard.
4. Switch to **Test Mode**.
5. Navigate to **Account & Settings → API Keys**.
6. Generate a test API key pair.

You will receive:

- Key ID
- Key Secret

### 2. Configure Razorpay credentials

Add the credentials to `backend/.env`:

```env
RAZORPAY_KEY_ID=your_razorpay_test_key_id
RAZORPAY_KEY_SECRET=your_razorpay_test_key_secret
```

The backend Payment Service reads these environment variables.

For the React frontend, configure only the public Key ID in `frontend/.env`:

```env
VITE_RAZORPAY_KEY_ID=your_razorpay_test_key_id
```

**Security:**
- Never expose the Razorpay Key Secret in frontend code.
- Never commit actual Razorpay credentials to GitHub.
- Payment signature verification must happen on the backend.

### 3. Payment workflow

1. Customer places an order.
2. Order Service creates a pending order.
3. Frontend requests Payment Service to create a Razorpay order.
4. Payment Service uses the Razorpay credentials to communicate with Razorpay.
5. Razorpay Checkout opens in the browser.
6. Customer completes the test payment.
7. Frontend sends payment details to the backend verification endpoint.
8. Payment Service verifies the Razorpay payment signature using the server-side secret.
9. After successful verification, the order confirmation workflow proceeds.
10. Order Service publishes an order confirmation event to Kafka.

### 4. Testing payments

Use Razorpay's official test-mode payment credentials and test payment methods.

Documentation: [Razorpay Test Mode](https://razorpay.com/docs/payments/payments/test-card-upi-details/)

Do not use real customer card details when testing.

---

## Kafka Event-Driven Communication

Apache Kafka is used for asynchronous communication between services.

After successful order confirmation, Order Service publishes an order confirmation event to the `order-confirmed` topic.

Notification Service consumes the event independently and sends the customer an email.

### Example event

```json
{
  "orderId": 101,
  "customerEmail": "customer@example.com",
  "total": 5000,
  "status": "CONFIRMED",
  "confirmedAt": "2026-12-27T12:39:53"
}
```

### Benefits

- Reduces direct coupling between order processing and email delivery.
- Allows notification processing asynchronously.
- Supports independent scaling of consumers.
- Provides a foundation for retries and dead-letter queue handling.

---

## Mailtrap Email Notification Integration

ShopSphere uses **Mailtrap Email Sandbox / SMTP** to test transactional email notifications.

After successful order confirmation, Order Service publishes an event to Kafka. Notification Service consumes the event and sends an order confirmation email through Mailtrap SMTP.

### 1. Create a Mailtrap account

1. Visit [Mailtrap](https://mailtrap.io/).
2. Create an account or sign in.
3. Open your Email Testing or Email Sandbox configuration.
4. Select the SMTP integration settings.
5. Copy the SMTP username and password provided for your sandbox.

Use the SMTP credentials provided by Mailtrap, not your normal account login password.

### 2. Configure Mailtrap credentials

Add the SMTP credentials to `backend/.env`:

```env
MAILTRAP_USERNAME=your_mailtrap_smtp_username
MAILTRAP_PASSWORD=your_mailtrap_smtp_password
```

The Notification Service reads these environment variables to authenticate with Mailtrap SMTP.

Do not expose these credentials in the React frontend or commit them to GitHub.

### 3. Email notification workflow

1. Customer completes payment successfully.
2. Order Service confirms the order.
3. Order Service publishes an `order-confirmed` event to Kafka.
4. Notification Service listens to the Kafka topic.
5. Notification Service consumes the order confirmation event.
6. The service prepares an order confirmation email.
7. Mailtrap SMTP receives the email.
8. The email appears in your Mailtrap testing inbox.

This allows notification processing to happen asynchronously without making the customer wait for email delivery during checkout.

### 4. Testing email notifications

To test the integration:

1. Start Docker Desktop.
2. Start the backend services.
3. Make sure Kafka and Notification Service are running.
4. Start the frontend.
5. Register or log in as a customer.
6. Place an order and complete a successful Razorpay test payment.
7. Wait for the order confirmation event to be consumed.
8. Open your Mailtrap inbox and check for the notification.

Inspect Notification Service logs:

```powershell
docker compose logs -f notification-service
```

Inspect Order Service logs:

```powershell
docker compose logs -f order-service
```

### 5. Sandbox versus production email

Mailtrap Email Sandbox is intended for testing. Messages captured in the sandbox are not delivered to real customer inboxes.

For production email delivery, configure an appropriate transactional email delivery service and its production SMTP/API credentials.

---

## Saga Pattern

ShopSphere includes a dedicated Saga Orchestrator service for coordinating distributed order-related workflows.

The Saga pattern is useful when a business transaction involves multiple independent services and databases.

Instead of relying on one large distributed database transaction, a Saga coordinates individual operations across services.

### Why Saga?

An e-commerce transaction may involve:

- Order creation
- Inventory management
- Payment processing
- Order confirmation

A failure in one service can leave the overall workflow incomplete.

A Saga Orchestrator provides a central component for coordinating and tracking workflow execution.

### Current project implementation

- Dedicated Saga Orchestrator microservice.
- Persistent saga state.
- Saga processing and coordination components.

### Planned enhancement: Compensating transactions

Complete compensation and rollback handling is a future improvement.

Examples of planned compensating actions:

| Failure scenario | Planned compensation |
|---|---|
| Payment fails | Cancel or mark the pending order as failed |
| Inventory reservation succeeds but payment fails | Release reserved inventory |
| Order processing fails after payment | Initiate payment refund |
| Downstream service is unavailable | Retry with bounded attempts |
| Compensation itself fails | Persist failure state and support recovery |

These are roadmap items, not claims that all compensation operations are currently implemented.

---

## Project Structure

```text
ShopSphere/
│
├── backend/
│   ├── auth-service/
│   ├── product-service/
│   ├── order-service/
│   ├── payment-service/
│   ├── notification-service/
│   ├── saga-orchestrator/
│   ├── discovery-server/
│   ├── mysql/
│   ├── kafka/
│   ├── compose.yaml
│   └── .env.example
│
├── frontend/
│   ├── src/
│   ├── public/
│   ├── package.json
│   └── .env.example
│
├── start-shopsphere.ps1
├── .gitignore
└── README.md
```

---

## Getting Started

Follow these steps to run ShopSphere locally.

### Prerequisites

Install:

- Git
- Docker Desktop with Docker Compose
- Node.js 20.19+ or 22.12+
- npm

Java 17 and Maven are useful if you want to run or debug backend services outside Docker.

### 1. Clone the repository

```powershell
git clone <YOUR_GITHUB_REPOSITORY_URL>
cd ShopSphere
```

### 2. Configure backend environment variables

Copy the example file:

```powershell
Copy-Item .\backend\.env.example .\backend\.env
```

Edit `backend/.env` and configure your own values.

| Variable | Purpose |
|---|---|
| DB_PASSWORD | Password for the application database user |
| MYSQL_ROOT_PASSWORD | MySQL root password |
| JWT_SECRET | Base64-encoded JWT signing secret |
| INTERNAL_SERVICE_TOKEN | Internal service authentication token |
| RAZORPAY_KEY_ID | Razorpay test key ID |
| RAZORPAY_KEY_SECRET | Razorpay test key secret |
| MAILTRAP_USERNAME | Mailtrap SMTP username |
| MAILTRAP_PASSWORD | Mailtrap SMTP password |

Generate a strong JWT secret:

```powershell
$bytes = New-Object byte[] 32
$rng = [System.Security.Cryptography.RandomNumberGenerator]::Create()
$rng.GetBytes($bytes)
[Convert]::ToBase64String($bytes)
$rng.Dispose()
```

Use the generated value for `JWT_SECRET`.

Keep application database credentials and MySQL root credentials separate.

### 3. Configure frontend environment variables

Copy the frontend template:

```powershell
Copy-Item .\frontend\.env.example .\frontend\.env
```

Configure the public Razorpay test key:

```env
VITE_RAZORPAY_KEY_ID=your_razorpay_test_key_id
```

Never place `RAZORPAY_KEY_SECRET` or `INTERNAL_SERVICE_TOKEN` in the frontend environment.

### 4. Prepare the MySQL database

ShopSphere uses a MySQL Docker image based on the official MySQL image.

The application services connect using the `ecommerce_app` database user and the `DB_PASSWORD` environment variable. The MySQL root account uses `MYSQL_ROOT_PASSWORD`.

**Fresh installation note:** The current MySQL Dockerfile does not itself create the application user or provision the service databases. Those must be provisioned before the services can connect successfully.

Automatic MySQL initialization using SQL scripts under `backend/mysql/` is a planned setup improvement.

### 5. Create the Kafka data volume

The Compose configuration uses an external named volume for Kafka persistence.

Create it once:

```powershell
docker volume create ecommerce_kafka_data
```

Docker reuses the volume if it already exists.

### 6. Start the backend

Make sure Docker Desktop is running.

```powershell
cd backend
docker compose up -d --build
```

Check the running containers:

```powershell
docker compose ps
```

View service logs:

```powershell
docker compose logs -f order-service
```

### 7. Start the frontend

Open another PowerShell terminal:

```powershell
cd frontend
npm install
npm run dev
```

Open:

**http://localhost:5173**

### Optional: Use the startup script

From the project root:

```powershell
powershell -ExecutionPolicy Bypass -File .\start-shopsphere.ps1
```

The script starts the backend and opens a separate terminal for the React development server. Run `npm install` once before using it on a fresh clone.

---

## Useful URLs

| Component | URL |
|---|---|
| ShopSphere Frontend | http://localhost:5173 |
| Auth Service | http://localhost:8080 |
| Product Service | http://localhost:8081 |
| Order Service | http://localhost:8082 |
| Payment Service | http://localhost:8083 |
| Notification Service | http://localhost:8084 |
| Saga Orchestrator | http://localhost:8085 |
| Eureka Dashboard | http://localhost:8761 |

---

## Testing

### Frontend

Run linting:

```powershell
cd frontend
npm run lint
```

Create a production build:

```powershell
npm run build
```

### Backend

Run tests for an individual service:

```powershell
cd backend\order-service
.\mvnw.cmd test
```

Repeat for other services as required.

---

## Troubleshooting

### Backend services cannot connect to MySQL

- Verify that the MySQL container is running.
- Check that `DB_PASSWORD` matches the application database user's password.
- Check that the required application databases and `ecommerce_app` user exist.
- Inspect MySQL logs:

```powershell
docker compose logs mysql
```

### Payment verification fails

- Confirm that Razorpay is in Test Mode.
- Check that the Key ID and Key Secret belong to the same test-mode account.
- Verify that the backend environment variables are correct.
- Inspect Payment Service logs.

### Email notification is not received

- Confirm that Kafka and Notification Service are running.
- Verify Mailtrap SMTP credentials.
- Check whether the order confirmation event was published.
- Inspect Notification Service logs.
- Check the correct Mailtrap sandbox inbox.

### Frontend cannot communicate with backend

- Verify that all required backend containers are running.
- Check frontend API URLs.
- Confirm that the configured CORS origin matches the frontend URL.

---

## Future Roadmap

### 1. Admin Panel

Build a dedicated administrative dashboard with role-based access.

Planned capabilities:

- Admin login and dashboard.
- Product creation, editing and deletion.
- Inventory and stock management.
- Order monitoring and management.
- Payment and transaction monitoring.
- Customer management.
- Sales reports and order analytics.
- Low-stock alerts.

### 2. Distributed transaction reliability

- Implement complete Saga compensating transactions.
- Add inventory reservation and release operations.
- Integrate payment refunds into compensation workflows.
- Improve recovery of interrupted Saga executions.

### 3. Reliability and scalability

- Add retry policies with exponential backoff.
- Implement dead-letter queues for failed Kafka events.
- Improve idempotency across payment and order operations.
- Introduce the transactional outbox pattern.
- Improve service health checks and resilience.

### 4. Security

- Introduce refresh-token rotation.
- Improve token storage and session security.
- Add rate limiting and brute-force protection.
- Configure production CORS and HTTPS.
- Centralize secrets using a dedicated secrets manager.

### 5. Observability

- Add centralized logging.
- Integrate distributed tracing.
- Add metrics and health monitoring.
- Improve Saga execution monitoring.

### 6. Testing and deployment

- Expand JUnit and Mockito test coverage.
- Add integration and end-to-end tests.
- Introduce CI/CD using GitHub Actions.
- Add Kubernetes deployment manifests.

---

## Project Goals

ShopSphere is a practical portfolio project demonstrating:

- Java and Spring Boot backend development.
- Microservices architecture and service discovery.
- Secure REST API development.
- JWT and internal service authentication.
- Event-driven architecture using Kafka.
- Distributed workflow coordination using Saga.
- Payment gateway integration.
- Docker-based application deployment.
- Full-stack integration with React.

**Note:** This is a development and learning project. Production deployment requires additional security hardening, database initialization, monitoring, testing and infrastructure configuration.

---

## License

Add a `LICENSE` file if you choose to distribute this project under an open-source license such as MIT.