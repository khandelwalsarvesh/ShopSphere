const env = import.meta.env;

export const config = {
  authUrl: env.VITE_AUTH_API_URL || "http://localhost:8080",
  productUrl: env.VITE_PRODUCT_API_URL || "http://localhost:8081",
  orderUrl: env.VITE_ORDER_API_URL || "http://localhost:8082",
  paymentUrl: env.VITE_PAYMENT_API_URL || "http://localhost:8083",
  loginPath: env.VITE_AUTH_LOGIN_PATH || "/api/auth/login",
  registerPath: env.VITE_AUTH_REGISTER_PATH || "/api/auth/register",
  productsPath: env.VITE_PRODUCTS_PATH || "/api/products",
  ordersPath: env.VITE_ORDERS_PATH || "/api/orders",
  myOrdersPath: env.VITE_MY_ORDERS_PATH || "/api/orders/my-orders",
  paymentCreatePath: env.VITE_PAYMENT_CREATE_PATH || "/api/payments/create",
  paymentVerifyPath: env.VITE_PAYMENT_VERIFY_PATH || "/api/payments/verify",
  razorpayKeyId: env.VITE_RAZORPAY_KEY_ID || "",
};
