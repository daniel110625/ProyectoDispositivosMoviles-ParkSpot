package com.example.myappparkspot.data.memory

import com.example.myappparkspot.domain.model.User
import com.example.myappparkspot.domain.model.UserRole

class UserMemoryManager {

    private val userList = listOf(
        User(
            id = 1,
            name = "Administrator",
            username = "admin",
            password = "admin123",
            role = UserRole.ADMIN
        ),
        User(
            id = 2,
            name = "Customer",
            username = "customer",
            password = "customer123",
            role = UserRole.CUSTOMER
        )
    )

    fun login(username: String, password: String): User? {
        return userList.find {
            it.username == username &&
                    it.password == password
        }
    }
}
