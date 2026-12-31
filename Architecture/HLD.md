### Explanation of the sequence
1. Order creation
   
   React sends the order request to Order Service. The service validates product availability through Product Service and creates a PENDING order.

2. Razorpay payment creation
   
   Payment Service retrieves order details and creates a Razorpay order. The frontend opens Razorpay Checkout.

3. Payment verification
   
   After customer payment, the frontend sends the payment details to Payment Service. The backend verifies the Razorpay signature.

4. Order confirmation
   
   Payment Service calls Order Service. Order Service deducts inventory through Product Service and changes the order status to CONFIRMED.

5. Kafka event publishing
   
   After the order transaction commits, Order Service publishes an order-confirmed event. Payment Service also publishes a payment-succeeded event for the Saga workflow.

6. Email notification
   
   Notification Service consumes the order event and sends the confirmation email through Mailtrap SMTP.

   ### Order-to-Payment-to-Notification Workflow

ShopSphere implements an asynchronous, event-driven order notification workflow.

1. A customer places an order through the React frontend.
2. The Order Service validates product availability and creates a pending order.
3. The Payment Service creates a Razorpay payment order.
4. The customer completes payment using Razorpay Checkout.
5. The Payment Service verifies the payment signature on the backend.
6. The Order Service confirms the order and deducts inventory through the Product Service.
7. After the order transaction commits, the Order Service publishes an `order-confirmed` event to Apache Kafka.
8. The Notification Service consumes the event and sends an order confirmation email through Mailtrap SMTP.

The Payment Service also publishes a `payment-succeeded` event consumed by the Saga Orchestrator for workflow processing.

**Key design concepts demonstrated:**
- Synchronous REST communication between microservices.
- Secure payment signature verification.
- Event-driven asynchronous communication using Apache Kafka.
- Transaction-aware event publishing using `@TransactionalEventListener(phase = TransactionPhase.AFTER_COMMIT)`.
- Separation of order processing and notification responsibilities.
- Independent Kafka consumers for different business workflows.

The notification workflow is asynchronous, so email processing does not need to block the customer's order confirmation response.