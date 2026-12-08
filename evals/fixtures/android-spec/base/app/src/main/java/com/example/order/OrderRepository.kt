package com.example.order

interface OrderRepository {
    suspend fun get(id: String): Order
    suspend fun updateStatus(id: String, status: OrderStatus)

    /** Charges [cents] to the order's payment method. */
    suspend fun charge(id: String, cents: Long)
}
