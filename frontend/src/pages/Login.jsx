import { useState } from "react";
import { Link, useLocation, useNavigate } from "react-router-dom";
import { useAuth } from "../context/AuthContext";
import Alert from "../components/Alert";

export default function Login() {
  const { signIn } = useAuth();
  const navigate = useNavigate();
  const location = useLocation();
  const [email, setEmail] = useState("");
  const [password, setPassword] = useState("");
  const [error, setError] = useState("");
  const [busy, setBusy] = useState(false);

  async function handleSubmit(e) {
    e.preventDefault(); setError(""); setBusy(true);
    try { await signIn({ email, password }); navigate(location.state?.from?.pathname || "/", { replace: true }); }
    catch (err) { setError(err.message); }
    finally { setBusy(false); }
  }

  return <section className="auth-wrap"><form className="form-card" onSubmit={handleSubmit}>
    <div className="eyebrow">Welcome back</div><h1>Sign in</h1><p className="muted">Log in to manage your orders and checkout.</p>
    <Alert>{error}</Alert>
    <label>Email<input type="email" autoComplete="email" required value={email} onChange={(e) => setEmail(e.target.value)} /></label>
    <label>Password<input type="password" autoComplete="current-password" required value={password} onChange={(e) => setPassword(e.target.value)} /></label>
    <button className="button button-primary button-full" disabled={busy}>{busy ? "Signing in…" : "Login"}</button>
    <p className="form-note">New here? <Link to="/register">Create an account</Link></p>
  </form></section>;
}
