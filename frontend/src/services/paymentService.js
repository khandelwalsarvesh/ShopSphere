import { config } from "../config";
import { apiRequest } from "./api";

export function createPayment(orderId) {
  return apiRequest("payment", config.paymentCreatePath, {
    method: "POST",
    body: JSON.stringify({ orderId }),
  });
}

export function verifyPayment(payload) {
  return apiRequest("payment", config.paymentVerifyPath, {
    method: "POST",
    body: JSON.stringify(payload),
  });
}

export function loadRazorpay() {
  return new Promise((resolve) => {
    if (window.Razorpay) return resolve(true);
    const script = document.createElement("script");
    script.src = "https://checkout.razorpay.com/v1/checkout.js";
    script.onload = () => resolve(true);
    script.onerror = () => resolve(false);
    document.body.appendChild(script);
  });
}
