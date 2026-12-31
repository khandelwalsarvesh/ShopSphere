# ShopSphere React frontend

React + Vite storefront for the existing Java/Spring Boot e-commerce microservices.
Uses the browser's native `fetch()` API; Axios is intentionally not included.

## Requirements

- Node.js 20.19+ or 22.12+
- Your backend Docker Compose stack running and exposing ports 8080–8083
- Razorpay TEST key ID for checkout testing

## Run

```powershell
cd D:\Ecommerce-Microservices
# Extract this folder as: D:\Ecommerce-Microservices\frontend
cd frontend
Copy-Item .env.example .env
npm install
npm run dev
```

Open http://localhost:5173.

## Important backend integration notes

The frontend uses these default endpoint assumptions:
- `POST /api/auth/register`
- `POST /api/auth/login`
- `GET /api/products`
- `POST /api/orders` with `{ "items": [{ "productId": 7, "quantity": 1 }] }`
- `GET /api/orders/my-orders`
- `POST /api/payments/create` with `{ "orderId": 123 }`
- `POST /api/payments/verify` with Razorpay checkout fields

The order-create payload matches the backend DTO format already used in this project.
The other endpoint paths and request/response field names may differ from your controller/DTO implementation. They are configurable in `.env`; adjust them to match your backend before testing those flows.

### Razorpay

The browser uses Razorpay Checkout. Put only your Razorpay **test key ID** in `VITE_RAZORPAY_KEY_ID`.
Never put `RAZORPAY_KEY_SECRET` in frontend code or a `VITE_` variable. The secret must remain in the payment-service container environment.

Payment create response is expected to include:
- `razorpayOrderId` (or `orderId` if your backend returns that field)
- `paymentId` (optional)
- `amount` (optional; otherwise the order total is used in paise)
- `currency` (optional; defaults to INR)

The verification endpoint is assumed to accept:
`razorpayOrderId`, `razorpayPaymentId`, `razorpaySignature`, and `paymentId`.
Confirm the exact DTO and route in your PaymentController. The backend must verify the signature using its secret.

## CORS

Because the frontend runs on `http://localhost:5173` and APIs run on ports 8080–8083, each backend service must allow this origin. Configure Spring Security/CORS appropriately; do not use `*` with credentials in production.

## Authentication

This starter stores the JWT in `localStorage` for simplicity and attaches it as `Authorization: Bearer <token>`.
For production, consider secure HttpOnly cookies and a stricter token/session design.

## Build

```powershell
npm run lint
npm run build
```
