package com.example.elddriver.data.api

data class SyncResponse(
    val synced: List<String>,
    val duplicates: List<String> = emptyList()
)
