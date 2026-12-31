import { config } from "../config";

const serviceUrls = {
  auth: config.authUrl,
  product: config.productUrl,
  order: config.orderUrl,
  payment: config.paymentUrl,
};

export async function apiRequest(service, endpoint, options = {}) {
  const baseUrl = serviceUrls[service];
  if (!baseUrl) throw new Error(`Unknown API service: ${service}`);

  const token = localStorage.getItem("token");
  const headers = {
    ...(options.body ? { "Content-Type": "application/json" } : {}),
    ...(token ? { Authorization: `Bearer ${token}` } : {}),
    ...options.headers,
  };

  let response;
  try {
    response = await fetch(`${baseUrl}${endpoint}`, { ...options, headers });
  } catch {
    throw new Error(`Cannot reach ${service} service at ${baseUrl}. Is Docker Compose running, and is CORS configured?`);
  }

  const raw = await response.text();
  let data = null;
  if (raw) {
    try { data = JSON.parse(raw); } catch { data = raw; }
  }
  if (!response.ok) {
    const message = data?.message || data?.error || (typeof data === "string" ? data : null);
    throw new Error(message || `Request failed with HTTP ${response.status}`);
  }
  return data;
}

export function getArray(payload) {
  if (Array.isArray(payload)) return payload;
  if (Array.isArray(payload?.content)) return payload.content;
  if (Array.isArray(payload?.products)) return payload.products;
  if (Array.isArray(payload?.orders)) return payload.orders;
  if (Array.isArray(payload?.data)) return payload.data;
  return [];
}
