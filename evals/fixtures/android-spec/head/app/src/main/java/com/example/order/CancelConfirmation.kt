package com.example.order

fun cancelConfirmationMessage(order: Order): String =
    "Cancel order ${order.id}? This can't be undone."

fun canShowCancel(order: Order): Boolean =
    order.status == OrderStatus.PENDING || order.status == OrderStatus.CONFIRMED
