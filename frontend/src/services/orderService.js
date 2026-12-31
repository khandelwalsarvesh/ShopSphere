
import { config } from "../config";
import { apiRequest } from "./api";

export function createOrder(items) {
  return apiRequest("order", config.ordersPath, {
    method: "POST",
    body: JSON.stringify({ items }),
  });
}

export function fetchMyOrders() {
  return apiRequest("order", config.myOrdersPath);
}

// Wait until Saga confirms the order.
export async function waitForOrderConfirmation(orderId) {
  const maxAttempts = 15;
  const delayMs = 1000;

  for (let attempt = 0; attempt < maxAttempts; attempt++) {
    const orders = await fetchMyOrders();

    const currentOrder = orders.find(
      (item) => Number(item.orderId) === Number(orderId)
    );

    if (currentOrder?.status === "CONFIRMED") {
      return currentOrder;
    }

    await new Promise((resolve) => setTimeout(resolve, delayMs));
  }

  throw new Error(
    `Payment verified, but order #${orderId} confirmation is taking longer than expected. Please check My Orders shortly.`
  );
}