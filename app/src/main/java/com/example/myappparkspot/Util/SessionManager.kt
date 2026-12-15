package com.example.myappparkspot.Util

import com.example.myappparkspot.domain.model.User
import com.example.myappparkspot.domain.model.UserRole

object SessionManager {

    private var currentUser: User? = null

    fun login(user: User) {
        currentUser = user
    }

    fun logout() {
        currentUser = null
    }

    fun getCurrentUser(): User? {
        return currentUser
    }

    fun isLoggedIn(): Boolean {
        return currentUser != null
    }

    fun isAdmin(): Boolean {
        return currentUser?.role == UserRole.ADMIN
    }
}
