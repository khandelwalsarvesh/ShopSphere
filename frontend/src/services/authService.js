import { config } from "../config";
import { apiRequest } from "./api";

export async function login(credentials) {
  const result = await apiRequest("auth", config.loginPath, {
    method: "POST",
    body: JSON.stringify(credentials),
  });
  const token = result?.token || result?.accessToken || result?.jwt;
  if (!token) throw new Error("Login response did not contain a JWT token. Check your AuthController response DTO.");
  return { ...result, token };
}

export async function register(details) {
  return apiRequest("auth", config.registerPath, {
    method: "POST",
    body: JSON.stringify(details),
  });
}
