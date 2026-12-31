import { Link } from "react-router-dom";
import { useCart } from "../context/CartContext";

export default function Cart() {
  const { items, total, updateQuantity, removeItem } = useCart();
  if (!items.length) return <div className="empty-state large"><h1>Your cart is waiting</h1><p className="muted">Add a few products to get started.</p><Link className="button button-primary" to="/products">Browse products</Link></div>;

  return <section className="section"><div className="eyebrow">Your selections</div><h1>Shopping cart</h1>
    <div className="cart-layout"><div className="cart-list">
      {items.map((item) => {
        const id = item.id ?? item.productId;
        return <article className="cart-row" key={id}>
          <div className="cart-thumb">{item.imageUrl || item.image ? <img src={item.imageUrl || item.image} alt="" /> : "✦"}</div>
          <div className="cart-product"><strong>{item.name || item.productName || item.title || `Product ${id}`}</strong><small className="muted">₹{Number(item.price || 0).toLocaleString("en-IN")} each</small></div>
          <div className="quantity"><button onClick={() => updateQuantity(id, item.quantity - 1)} aria-label="Decrease quantity">−</button><span>{item.quantity}</span><button onClick={() => updateQuantity(id, item.quantity + 1)} aria-label="Increase quantity">+</button></div>
          <strong>₹{(Number(item.price || 0) * item.quantity).toLocaleString("en-IN")}</strong>
          <button className="remove-link" onClick={() => removeItem(id)}>Remove</button>
        </article>;
      })}
    </div><aside className="summary-card"><h2>Order summary</h2><div className="summary-line"><span>Subtotal</span><strong>₹{total.toLocaleString("en-IN")}</strong></div><div className="summary-line"><span>Shipping</span><span>Calculated at checkout</span></div><div className="summary-total"><span>Total</span><strong>₹{total.toLocaleString("en-IN")}</strong></div><Link className="button button-primary button-full" to="/checkout">Continue to checkout</Link></aside></div>
  </section>;
}
