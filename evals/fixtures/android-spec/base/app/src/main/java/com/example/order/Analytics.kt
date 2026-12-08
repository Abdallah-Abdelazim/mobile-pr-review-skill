package com.example.order

interface Analytics {
    fun track(event: String, params: Map<String, String> = emptyMap())
}
