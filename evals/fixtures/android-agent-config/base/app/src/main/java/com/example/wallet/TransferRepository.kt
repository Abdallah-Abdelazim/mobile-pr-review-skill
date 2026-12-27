package com.example.wallet

interface TransferRepository {
    suspend fun sentTodayCents(userId: String): Long
    suspend fun send(userId: String, toUserId: String, amountCents: Long)
}
