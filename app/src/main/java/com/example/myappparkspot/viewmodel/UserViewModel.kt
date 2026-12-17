package com.example.myappparkspot.viewmodel

import androidx.lifecycle.ViewModel
import com.example.myappparkspot.data.memory.UserMemoryManager
import com.example.myappparkspot.domain.model.User

class UserViewModel(
    private val repository: UserMemoryManager
) : ViewModel() {

    fun login(username: String, password: String): User {

        if (username.isBlank() || password.isBlank()) {
            throw Exception("Please complete all required fields.")
        }

        val user = repository.login(username, password)

        if (user == null) {
            throw Exception("Invalid username or password.")
        }

        return user
    }
}
