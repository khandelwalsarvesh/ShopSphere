
import { Link } from "react-router-dom";
import { useCart } from "../context/CartContext";

export function productId(product) {
  return product.id ?? product.productId;
}

export function productName(product) {
  return product.name ?? product.productName ?? product.title ?? `Product ${productId(product)}`;
}

export default function ProductCard({ product }) {
  const { items, addItem, updateQuantity } = useCart();

  const id = productId(product);
  const name = productName(product);

  const cartItem = items.find(
    (item) => (item.id ?? item.productId) === id
  );

  const quantity = cartItem?.quantity || 0;
  const stock = product.stock == null ? Infinity : Number(product.stock);

  function increaseQuantity() {
    if (quantity < stock) {
      addItem(product);
    }
  }

  function decreaseQuantity() {
    updateQuantity(id, quantity - 1);
  }

  return (
    <article className="product-card">
      <Link to={`/products/${id}`} className="product-art">
        {product.imageUrl || product.image ? (
          <img src={product.imageUrl || product.image} alt={name} />
        ) : (
          <span className="product-placeholder">✦</span>
        )}
      </Link>

      <div className="product-info">
        <div className="muted small">
          {product.category || "Featured"}
        </div>

        <Link to={`/products/${id}`} className="product-name">
          {name}
        </Link>

        <div className="product-bottom">
          <strong>
            ₹{Number(product.price || 0).toLocaleString("en-IN")}
          </strong>

          {quantity === 0 ? (
            <button
              className="button button-primary button-small"
              onClick={increaseQuantity}
              disabled={stock <= 0}
            >
              {stock <= 0 ? "Out of stock" : "Add"}
            </button>
          ) : (
            <div className="quantity-control">
              <button
                className="button button-small"
                onClick={decreaseQuantity}
              >
                −
              </button>

              <strong>{quantity}</strong>

              <button
                className="button button-primary button-small"
                onClick={increaseQuantity}
                disabled={quantity >= stock}
              >
                +
              </button>
            </div>
          )}
        </div>

        {product.stock != null && (
          <div className="muted small">
            {product.stock > 0
              ? `${product.stock} in stock`
              : "Out of stock"}
          </div>
        )}
      </div>
    </article>
  );
}