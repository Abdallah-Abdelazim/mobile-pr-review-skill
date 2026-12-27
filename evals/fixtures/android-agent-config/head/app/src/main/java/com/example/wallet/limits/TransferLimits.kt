package com.example.wallet.limits

object TransferLimits {
    const val DAILY_LIMIT_CENTS = 500_000L

    fun canSend(amountCents: Long, sentTodayCents: Long): Boolean =
        amountCents > 0 && amountCents <= DAILY_LIMIT_CENTS
}
