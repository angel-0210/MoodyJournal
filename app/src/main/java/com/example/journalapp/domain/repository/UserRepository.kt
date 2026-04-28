package com.example.journalapp.domain.repository

import com.example.journalapp.data.local.entity.Users

interface UserRepository {
    suspend fun registerUser(name: String, email: String, password: String): Result<Unit>
    suspend fun loginUser(email: String, password: String): Result<Users>
    suspend fun getUserByEmail(email: String): Users?
    suspend fun updateUserLogoutStatus(username: String, loggedOut: Boolean)
}