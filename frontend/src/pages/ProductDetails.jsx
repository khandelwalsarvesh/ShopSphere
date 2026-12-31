import { useEffect, useState } from "react";
import { Link, useParams } from "react-router-dom";
import { fetchProduct } from "../services/productService";
import { useCart } from "../context/CartContext";
import Alert from "../components/Alert";
import { productName } from "../components/ProductCard";

export default function ProductDetails() {
  const { id } = useParams();
  const { addItem } = useCart();
  const [product, setProduct] = useState(null);
  const [error, setError] = useState("");
  useEffect(() => { fetchProduct(id).then(setProduct).catch((e) => setError(e.message)); }, [id]);

  if (error) return <Alert>{error}</Alert>;
  if (!product) return <p className="muted">Loading product…</p>;
  return (
    <section className="detail-layout">
      <div className="detail-art">{product.imageUrl || product.image ? <img src={product.imageUrl || product.image} alt={productName(product)} /> : "✦"}</div>
      <div className="detail-copy">
        <div className="eyebrow">{product.category || "Product"}</div>
        <h1>{productName(product)}</h1>
        <div className="detail-price">₹{Number(product.price || 0).toLocaleString("en-IN")}</div>
        <p className="muted">{product.description || "A great addition to your everyday essentials."}</p>
        <p className="small muted">{product.stock != null ? `${product.stock} available` : ""}</p>
        <button className="button button-primary" disabled={product.stock === 0} onClick={() => addItem(product)}>Add to cart</button>
        <p><Link className="text-link" to="/products">← Back to products</Link></p>
      </div>
    </section>
  );
}
