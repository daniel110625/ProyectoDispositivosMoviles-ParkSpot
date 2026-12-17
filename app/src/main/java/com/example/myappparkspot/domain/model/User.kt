package com.example.myappparkspot.domain.model

data class User(
    val id: Int,
    val name: String,
    val username: String,
    val password: String,
    val role: UserRole
)
