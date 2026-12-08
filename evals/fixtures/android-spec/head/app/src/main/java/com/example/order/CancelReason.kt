package com.example.order

enum class CancelReason { CHANGED_MIND, TOO_SLOW, WRONG_ITEMS, OTHER }

sealed interface CancelResult {
    data class Cancelled(val feeCents: Long) : CancelResult
    data object NotAllowed : CancelResult
}
