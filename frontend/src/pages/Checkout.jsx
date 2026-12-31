
import { useState } from "react";
import { Link, useNavigate } from "react-router-dom";
import { useCart } from "../context/CartContext";
import { createOrder, waitForOrderConfirmation } from "../services/orderService";
import { config } from "../config";
import {
  createPayment,
  loadRazorpay,
  verifyPayment,
} from "../services/paymentService";
import Alert from "../components/Alert";

export default function Checkout() {
  const { items, total, clearCart } = useCart();
  const navigate = useNavigate();

  const [error, setError] = useState("");
  const [busy, setBusy] = useState(false);
  const [confirming, setConfirming] = useState(false);
  const [paymentVerified, setPaymentVerified] = useState(false);
  const [order, setOrder] = useState(null);

  async function placeOrder() {
    setError("");
    setBusy(true);

    try {
      const created = await createOrder(
        items.map((item) => ({
          productId: item.id ?? item.productId,
          quantity: item.quantity,
        }))
      );

      setOrder(created);
    } catch (err) {
      const message = err.message || "";

      const stockMatch = message.match(
        /Insufficient stock for product ID:\s*(\d+)/i
      );

      if (stockMatch) {
        const productId = Number(stockMatch[1]);

        const product = items.find(
          (item) => Number(item.id ?? item.productId) === productId
        );

        const productName =
          product?.name ||
          product?.productName ||
          product?.title ||
          "This product";

        setError(
          `Sorry, ${productName} is currently out of stock. Please remove it from your cart or choose another product.`
        );
      } else {
        setError(message);
      }
    } finally {
      setBusy(false);
    }
  }

  async function completeOrderConfirmation(orderId) {
    setConfirming(true);
    setError("");

    try {
      await waitForOrderConfirmation(orderId);

      clearCart();

      navigate("/orders", {
        state: {
          notice: `Payment verified and order #${orderId} confirmed successfully.`,
        },
      });
    } catch (err) {
      setError(err.message);
    } finally {
      setConfirming(false);
    }
  }

  async function payNow() {
    if (!order || paymentVerified) return;

    if (!config.razorpayKeyId) {
      setError(
        "Add your Razorpay TEST key ID to frontend/.env as VITE_RAZORPAY_KEY_ID, then restart Vite."
      );
      return;
    }

    setError("");
    setBusy(true);

    try {
      const loaded = await loadRazorpay();

      if (!loaded) {
        throw new Error(
          "Could not load Razorpay Checkout. Check your internet connection."
        );
      }

      const payment = await createPayment(order.orderId);

      const razorpayOrderId =
        payment.razorpayOrderId || payment.razorpay_order_id;

      if (!razorpayOrderId) {
        throw new Error(
          "Payment response has no razorpayOrderId. Check your PaymentController response."
        );
      }

      const options = {
        key: config.razorpayKeyId,
        amount:
          payment.amount ||
          Math.round(Number(order.totalAmount || total) * 100),
        currency: payment.currency || "INR",
        name: "ShopSphere",
        description: `Payment for order #${order.orderId}`,
        order_id: razorpayOrderId,

        handler: async (response) => {
          try {
            setError("");

            await verifyPayment({
              paymentId: payment.paymentId,
              razorpayOrderId: response.razorpay_order_id,
              razorpayPaymentId: response.razorpay_payment_id,
              razorpaySignature: response.razorpay_signature,
            });

            // Payment succeeded. Now wait for backend order confirmation.
            setPaymentVerified(true);

            await completeOrderConfirmation(order.orderId);
          } catch (err) {
            setError(
              `Payment was completed at checkout, but backend verification failed: ${err.message}`
            );
          }
        },

        prefill: {
          name: "",
          email: "",
        },

        theme: {
          color: "#6d5dfc",
        },

        modal: {
          ondismiss: () =>
            setError(
              "Checkout was closed. Your order may still be pending payment."
            ),
        },
      };

      const checkout = new window.Razorpay(options);

      checkout.on("payment.failed", (response) => {
        setError(
          response.error?.description || "Payment failed."
        );
      });

      checkout.open();
    } catch (err) {
      setError(err.message);
    } finally {
      setBusy(false);
    }
  }

  if (!items.length && !order) {
    return (
      <div className="empty-state">
        <h2>Your cart is empty</h2>
        <Link to="/products" className="text-link">
          Browse products
        </Link>
      </div>
    );
  }

  return (
    <section className="checkout-wrap">
      <div className="checkout-main">
        <div className="eyebrow">Almost yours</div>
        <h1>Checkout</h1>

        <Alert>{error}</Alert>

        {!order ? (
          <>
            <div className="summary-card">
              <h2>Review your items</h2>

              {items.map((item) => (
                <div
                  className="summary-line"
                  key={item.id ?? item.productId}
                >
                  <span>
                    {item.name || item.productName || item.title} ×{" "}
                    {item.quantity}
                  </span>

                  <strong>
                    ₹
                    {(
                      Number(item.price || 0) * item.quantity
                    ).toLocaleString("en-IN")}
                  </strong>
                </div>
              ))}

              <div className="summary-total">
                <span>Total</span>
                <strong>₹{total.toLocaleString("en-IN")}</strong>
              </div>
            </div>

            <button
              className="button button-primary"
              disabled={busy}
              onClick={placeOrder}
            >
              {busy ? "Creating order…" : "Place order"}
            </button>
          </>
        ) : paymentVerified ? (
          <div className="success-panel" role="status" aria-live="polite">
            <div className="success-icon">
              {confirming ? "⏳" : "✓"}
            </div>

            <h2>
              {confirming
                ? "Confirming your order..."
                : "Payment Successful!"}
            </h2>

            <p>
              Payment for order #{order.orderId} has been verified.
            </p>

            <p>
              {confirming
                ? "Please wait while we confirm your order. This may take a few moments. Do not refresh or close this page."
                : "Your order is awaiting backend confirmation. You can check its status again below."}
            </p>

            <div className="summary-total">
              <span>Amount paid</span>
              <strong>
                ₹
                {Number(order.totalAmount || total).toLocaleString(
                  "en-IN"
                )}
              </strong>
            </div>

            {confirming && <p>⏳ Processing your order...</p>}

            {!confirming && (
              <button
                className="button button-primary"
                onClick={() =>
                  completeOrderConfirmation(order.orderId)
                }
              >
                Check order status
              </button>
            )}
          </div>
        ) : (
          <>
            <div className="success-panel">
              <div className="success-icon">✓</div>

              <h2>Order #{order.orderId} created</h2>

              <p>
                Your order is pending payment. Complete checkout to
                confirm it.
              </p>

              <div className="summary-total">
                <span>Amount</span>
                <strong>
                  ₹
                  {Number(order.totalAmount || total).toLocaleString(
                    "en-IN"
                  )}
                </strong>
              </div>
            </div>

            <button
              className="button button-primary"
              disabled={busy}
              onClick={payNow}
            >
              {busy ? "Preparing payment…" : "Pay securely with Razorpay"}
            </button>
          </>
        )}
      </div>
    </section>
  );
}