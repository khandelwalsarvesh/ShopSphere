import { createContext, useContext, useMemo, useState } from "react";

const CartContext = createContext(null);

export function CartProvider({ children }) {
  const [items, setItems] = useState([]);

  function addItem(product) {
    const id = product.id ?? product.productId;
    setItems((current) => {
      const found = current.find((item) => (item.id ?? item.productId) === id);
      if (found) return current.map((item) => (item.id ?? item.productId) === id
        ? { ...item, quantity: item.quantity + 1 } : item);
      return [...current, { ...product, quantity: 1 }];
    });
  }

  function updateQuantity(id, quantity) {
    if (quantity < 1) return removeItem(id);
    setItems((current) => current.map((item) => (item.id ?? item.productId) === id ? { ...item, quantity } : item));
  }

  function removeItem(id) {
    setItems((current) => current.filter((item) => (item.id ?? item.productId) !== id));
  }

  function clearCart() { setItems([]); }

  const total = items.reduce((sum, item) => sum + Number(item.price || 0) * item.quantity, 0);
  const count = items.reduce((sum, item) => sum + item.quantity, 0);
  const value = useMemo(() => ({ items, total, count, addItem, updateQuantity, removeItem, clearCart }), [items, total, count]);

  return <CartContext.Provider value={value}>{children}</CartContext.Provider>;
}

export function useCart() {
  const value = useContext(CartContext);
  if (!value) throw new Error("useCart must be used inside CartProvider");
  return value;
}
