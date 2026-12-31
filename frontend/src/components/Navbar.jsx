import { Link, NavLink, useNavigate } from "react-router-dom";
import { useAuth } from "../context/AuthContext";
import { useCart } from "../context/CartContext";

export default function Navbar() {
  const { user, isAuthenticated, signOut } = useAuth();
  const { count } = useCart();
  const navigate = useNavigate();

  function logout() {
    signOut();
    navigate("/");
  }

  return (
    <header className="site-header">
      <div className="container nav-inner">
        <Link className="brand" to="/">Shop<span>Sphere</span></Link>
        <nav className="nav-links">
          <NavLink to="/products">Products</NavLink>
          <NavLink to="/orders">My orders</NavLink>
          <NavLink to="/cart">Cart <span className="cart-count">{count}</span></NavLink>
        </nav>
        <div className="nav-account">
          {isAuthenticated ? (
            <>
              <span className="welcome">Hi, {user?.name || "Customer"}</span>
              <button className="button button-quiet button-small" onClick={logout}>Logout</button>
            </>
          ) : (
            <>
              <Link className="button button-quiet button-small" to="/login">Login</Link>
              <Link className="button button-primary button-small" to="/register">Create account</Link>
            </>
          )}
        </div>
      </div>
    </header>
  );
}
