package com.example.journalapp.data.repository

import com.example.journalapp.data.local.dao.UserDao
import com.example.journalapp.data.local.entity.Users
import com.example.journalapp.domain.repository.UserRepository
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class UserRepositoryImpl @Inject constructor(
    private val userDao: UserDao
) : UserRepository {

    override suspend fun registerUser(name: String, email: String, password: String): Result<Unit> {
        return try {
            val existingUser = userDao.getUserByEmail(email)
            if (existingUser != null) {
                Result.failure(Exception("Email already registered"))
            } else {
                val user = Users(
                    name = name,
                    username = email.substringBefore("@"),
                    email = email,
                    password = password,
                    loggedOut = false
                )
                userDao.insertUser(user)
                Result.success(Unit)
            }
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    override suspend fun loginUser(email: String, password: String): Result<Users> {
        return try {
            val user = userDao.getUserByEmail(email)
            if (user != null && user.password == password) {
                userDao.updateUserLogoutStatus(user.username, false)
                Result.success(user)
            } else {
                Result.failure(Exception("Invalid email or password"))
            }
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    override suspend fun getUserByEmail(email: String): Users? {
        return userDao.getUserByEmail(email)
    }

    override suspend fun updateUserLogoutStatus(username: String, loggedOut: Boolean) {
        userDao.updateUserLogoutStatus(username, loggedOut)
    }
}