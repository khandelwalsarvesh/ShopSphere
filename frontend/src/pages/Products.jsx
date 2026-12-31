import { useEffect, useState } from "react";
import ProductCard from "../components/ProductCard";
import Alert from "../components/Alert";
import { fetchProducts } from "../services/productService";
import { getArray } from "../services/api";

export default function Products() {
  const [products, setProducts] = useState([]);
  const [error, setError] = useState("");
  const [loading, setLoading] = useState(true);
  const [search, setSearch] = useState("");

  useEffect(() => {
    fetchProducts().then((data) => setProducts(getArray(data)))
      .catch((err) => setError(err.message)).finally(() => setLoading(false));
  }, []);

  const filtered = products.filter((p) => `${p.name || p.productName || p.title || ""} ${p.category || ""}`.toLowerCase().includes(search.toLowerCase()));

  return (
    <section className="section">
      <div className="section-heading"><div><div className="eyebrow">The collection</div><h1>All products</h1></div></div>
      <input className="search-input" value={search} onChange={(e) => setSearch(e.target.value)} placeholder="Search products or categories…" />
      <Alert>{error}</Alert>
      {loading ? <p className="muted">Loading products…</p> : filtered.length
        ? <div className="product-grid">{filtered.map((p) => <ProductCard key={p.id ?? p.productId} product={p} />)}</div>
        : <div className="empty-state">No matching products found.</div>}
    </section>
  );
}
