package com.example.order

enum class OrderStatus { PENDING, CONFIRMED, PREPARING, DELIVERED, CANCELLED }

data class Order(val id: String, val status: OrderStatus, val totalCents: Long)
