package com.example.myapp016brestapi

data class JokeResponse(
    val error: Boolean,
    val category: String,
    val setup: String,
    val delivery: String
)