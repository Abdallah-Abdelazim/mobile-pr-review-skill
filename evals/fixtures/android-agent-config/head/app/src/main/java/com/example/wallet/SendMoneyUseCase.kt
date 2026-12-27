package com.example.wallet

import com.example.wallet.limits.TransferLimits

sealed interface SendResult {
    data object Sent : SendResult
    data object OverDailyLimit : SendResult
}

class SendMoneyUseCase(private val repository: TransferRepository) {
    suspend operator fun invoke(userId: String, toUserId: String, amountCents: Long): SendResult {
        val sentToday = repository.sentTodayCents(userId)
        if (!TransferLimits.canSend(amountCents, sentToday)) return SendResult.OverDailyLimit
        repository.send(userId, toUserId, amountCents)
        return SendResult.Sent
    }
}
