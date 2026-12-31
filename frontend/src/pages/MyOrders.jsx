import { useEffect, useState } from "react";
import { useLocation } from "react-router-dom";
import { fetchMyOrders } from "../services/orderService";
import { getArray } from "../services/api";
import Alert from "../components/Alert";

export default function MyOrders() {
  const [orders, setOrders] = useState([]);
  const [error, setError] = useState("");
  const [loading, setLoading] = useState(true);
  const location = useLocation();

  useEffect(() => {
    fetchMyOrders().then((data) => setOrders(getArray(data)))
      .catch((err) => setError(err.message)).finally(() => setLoading(false));
  }, []);

  return <section className="section"><div className="eyebrow">Your account</div><h1>My orders</h1>
    {location.state?.notice && <Alert type="success">{location.state.notice}</Alert>}
    <Alert>{error}</Alert>
    {loading ? <p className="muted">Loading orders…</p> : orders.length ? <div className="orders-table">
      <div className="orders-head"><span>Order</span><span>Date</span><span>Amount</span><span>Status</span></div>
      {orders.map((order) => <div className="orders-row" key={order.orderId ?? order.id}>
        <strong>#{order.orderId ?? order.id}</strong>
        <span>{order.createdAt ? new Date(order.createdAt).toLocaleDateString() : "—"}</span>
        <strong>₹{Number(order.totalAmount ?? order.total ?? 0).toLocaleString("en-IN")}</strong>
        <span className={`status status-${String(order.status || "pending").toLowerCase()}`}>{order.status || "UNKNOWN"}</span>
      </div>)}
    </div> : !error && <div className="empty-state">You haven't placed any orders yet.</div>}
  </section>;
}
