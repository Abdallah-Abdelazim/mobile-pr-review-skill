# ORDER-42: Customers can cancel an order

## Acceptance criteria
1. A customer can cancel an order while it is PENDING or CONFIRMED. Once it is PREPARING or later, cancelling is refused.
2. Cancelling a CONFIRMED order charges a 500-cent cancellation fee to the order's payment method. Cancelling a PENDING order is free.
3. When a fee applies, the confirmation message states it before the customer confirms.
4. Every cancellation is tracked as `order_cancelled` with `order_id` and `reason`.

## Out of scope
- Refunding the order total: the backend refunds automatically when an order becomes CANCELLED.
- Notifying the restaurant (ORDER-43).
