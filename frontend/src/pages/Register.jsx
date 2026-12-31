import { useState } from "react";
import { Link, useNavigate } from "react-router-dom";
import { useAuth } from "../context/AuthContext";
import Alert from "../components/Alert";

export default function Register() {
  const { signUp } = useAuth();
  const navigate = useNavigate();
  const [form, setForm] = useState({ name: "", email: "", password: "" });
  const [error, setError] = useState("");
  const [message, setMessage] = useState("");
  const [busy, setBusy] = useState(false);

  function change(e) { setForm((current) => ({ ...current, [e.target.name]: e.target.value })); }
  async function handleSubmit(e) {
    e.preventDefault(); setError(""); setMessage(""); setBusy(true);
    try {
      await signUp(form);
      setMessage("Account created. You can now sign in.");
      setTimeout(() => navigate("/login"), 900);
    } catch (err) { setError(err.message); }
    finally { setBusy(false); }
  }

  return <section className="auth-wrap"><form className="form-card" onSubmit={handleSubmit}>
    <div className="eyebrow">Join ShopSphere</div><h1>Create account</h1><p className="muted">A few details and you're ready to shop.</p>
    <Alert>{error}</Alert><Alert type="success">{message}</Alert>
    <label>Full name<input name="name" autoComplete="name" required value={form.name} onChange={change} /></label>
    <label>Email<input name="email" type="email" autoComplete="email" required value={form.email} onChange={change} /></label>
    <label>Password<input name="password" type="password" autoComplete="new-password" minLength="8" required value={form.password} onChange={change} /></label>
    <button className="button button-primary button-full" disabled={busy}>{busy ? "Creating…" : "Create account"}</button>
    <p className="form-note">Already registered? <Link to="/login">Sign in</Link></p>
  </form></section>;
}
