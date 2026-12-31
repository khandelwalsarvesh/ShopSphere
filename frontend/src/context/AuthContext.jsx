import { createContext, useContext, useMemo, useState } from "react";
import * as authService from "../services/authService";

const AuthContext = createContext(null);

function readUser() {
  try { return JSON.parse(localStorage.getItem("user") || "null"); }
  catch { return null; }
}

export function AuthProvider({ children }) {
  const [token, setToken] = useState(() => localStorage.getItem("token"));
  const [user, setUser] = useState(readUser);

  async function signIn(credentials) {
    const result = await authService.login(credentials);
    const nextUser = result.user || result.customer || {
      name: result.name,
      email: result.email || credentials.email,
      role: result.role || "CUSTOMER",
    };
    localStorage.setItem("token", result.token);
    localStorage.setItem("user", JSON.stringify(nextUser));
    setToken(result.token);
    setUser(nextUser);
    return result;
  }

  async function signUp(details) {
    return authService.register(details);
  }

  function signOut() {
    localStorage.removeItem("token");
    localStorage.removeItem("user");
    setToken(null);
    setUser(null);
  }

  const value = useMemo(() => ({
    token, user, isAuthenticated: Boolean(token), signIn, signUp, signOut,
  }), [token, user]);

  return <AuthContext.Provider value={value}>{children}</AuthContext.Provider>;
}

export function useAuth() {
  const value = useContext(AuthContext);
  if (!value) throw new Error("useAuth must be used inside AuthProvider");
  return value;
}
