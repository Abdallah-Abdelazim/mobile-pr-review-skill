package com.example.order

class CancelOrderUseCase(
    private val repository: OrderRepository,
    private val analytics: Analytics,
) {
    suspend operator fun invoke(orderId: String, reason: CancelReason): CancelResult {
        val order = repository.get(orderId)
        if (order.status != OrderStatus.PENDING) return CancelResult.NotAllowed

        repository.updateStatus(orderId, OrderStatus.CANCELLED)
        analytics.track(
            "order_cancelled",
            mapOf("order_id" to orderId, "reason" to reason.name.lowercase()),
        )
        return CancelResult.Cancelled(feeCents = 0)
    }
}
