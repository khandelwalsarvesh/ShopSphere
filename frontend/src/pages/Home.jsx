import { Link } from "react-router-dom";
import { useEffect, useState } from "react";
import ProductCard from "../components/ProductCard";
import Alert from "../components/Alert";
import { fetchProducts } from "../services/productService";
import { getArray } from "../services/api";

export default function Home() {
  const [products, setProducts] = useState([]);
  const [error, setError] = useState("");
  const [loading, setLoading] = useState(true);

  useEffect(() => {
    fetchProducts().then((data) => setProducts(getArray(data).slice(0, 4)))
      .catch((err) => setError(err.message)).finally(() => setLoading(false));
  }, []);

  return (
    <>
      <section className="hero">
        <div className="hero-copy">
          <div className="eyebrow">A smarter way to shop</div>
          <h1>Find your next<br /><span>favourite thing.</span></h1>
          <p>Discover products, checkout securely and track your orders in one place.</p>
          <Link className="button button-light" to="/products">Explore products <span aria-hidden="true">→</span></Link>
        </div>
        <div className="hero-orb"><div className="orb-inner">S</div><span className="orb-spark">✦</span></div>
      </section>
      <section className="section">
        <div className="section-heading"><div><div className="eyebrow">Curated for you</div><h2>Featured products</h2></div><Link to="/products" className="text-link">View all →</Link></div>
        <Alert>{error}</Alert>
        {loading ? <p className="muted">Loading products…</p> : products.length
          ? <div className="product-grid">{products.map((product) => <ProductCard key={product.id ?? product.productId} product={product} />)}</div>
          : !error && <div className="empty-state">No products found yet. Add products through your backend, then refresh.</div>}
      </section>
      <section className="benefit-strip">
        <div><span>↗</span><strong>Simple checkout</strong><small>Easy order placement</small></div>
        <div><span>◇</span><strong>Secure payments</strong><small>Razorpay integration</small></div>
        <div><span>◎</span><strong>Order updates</strong><small>Track your purchases</small></div>
      </section>
    </>
  );
}
