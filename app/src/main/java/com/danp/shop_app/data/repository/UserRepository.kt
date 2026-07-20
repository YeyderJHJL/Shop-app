package com.danp.shop_app.data.repository

import com.danp.shop_app.data.database.UserDao
import com.danp.shop_app.data.model.Role
import com.danp.shop_app.data.model.User
import com.danp.shop_app.data.network.ApiService
import com.danp.shop_app.data.network.LoginRequest
import com.danp.shop_app.data.network.RegisterRequest
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import java.util.UUID

interface UserRepository {
    val currentUserState: StateFlow<User?>
    suspend fun login(email: String, password: String): Result<User>
    suspend fun register(name: String, email: String, password: String): Result<User>
    fun logout()
}

class UserRepositoryImpl(
    private val userDao: UserDao,
    private val apiService: ApiService
) : UserRepository {

    private val _currentUserState = MutableStateFlow<User?>(null)
    override val currentUserState: StateFlow<User?> = _currentUserState.asStateFlow()

    init {
        // Pre-populate default users locally if empty (for offline fallback capability)
        CoroutineScope(Dispatchers.IO).launch {
            try {
                if (userDao.getUserByEmail("admin@shop.com") == null) {
                    userDao.insertUser(
                        User(
                            id = "admin-uuid-1234",
                            email = "admin@shop.com",
                            password = "password123",
                            name = "Admin Principal",
                            role = Role.ADMIN
                        )
                    )
                }
                if (userDao.getUserByEmail("client@shop.com") == null) {
                    userDao.insertUser(
                        User(
                            id = "client-uuid-5678",
                            email = "client@shop.com",
                            password = "password123",
                            name = "Yeyder JHJL",
                            role = Role.CLIENT
                        )
                    )
                }
            } catch (e: Exception) {
                e.printStackTrace()
            }
        }
    }

    override suspend fun login(email: String, password: String): Result<User> {
        val trimmedEmail = email.trim()
        return try {
            // 1. Try online login via Retrofit REST API
            val response = apiService.login(LoginRequest(trimmedEmail, password))
            if (response.isSuccessful && response.body() != null) {
                val user = response.body()!!
                // Cache user details locally in Room
                userDao.insertUser(user)
                _currentUserState.value = user
                Result.success(user)
            } else {
                // Server returned error (e.g. invalid credentials or role), fallback to local validation
                loginLocalFallback(trimmedEmail, password)
            }
        } catch (e: Exception) {
            // Connection failed or server offline, fallback to local offline DB validation
            loginLocalFallback(trimmedEmail, password)
        }
    }

    override suspend fun register(name: String, email: String, password: String): Result<User> {
        val trimmedEmail = email.trim()
        return try {
            // 1. Try online registration via Retrofit REST API
            val response = apiService.register(RegisterRequest(name, trimmedEmail, password))
            if (response.isSuccessful && response.body() != null) {
                val user = response.body()!!
                // Cache registered user details locally in Room
                userDao.insertUser(user)
                _currentUserState.value = user
                Result.success(user)
            } else {
                // Server returned error (e.g., email already exists on backend), fallback locally
                registerLocalFallback(name, trimmedEmail, password)
            }
        } catch (e: Exception) {
            // Connection failed or server offline, register locally in Room for offline demonstration
            registerLocalFallback(name, trimmedEmail, password)
        }
    }

    private suspend fun loginLocalFallback(email: String, password: String): Result<User> {
        val localUser = userDao.getUserByEmail(email)
        return if (localUser != null && localUser.password == password) {
            _currentUserState.value = localUser
            Result.success(localUser)
        } else {
            Result.failure(Exception("Credenciales incorrectas (Offline Mode)"))
        }
    }

    private suspend fun registerLocalFallback(name: String, email: String, password: String): Result<User> {
        val existingUser = userDao.getUserByEmail(email)
        if (existingUser != null) {
            return Result.failure(Exception("El correo ya está registrado (Offline Mode)"))
        }
        val newUser = User(
            id = UUID.randomUUID().toString(),
            email = email,
            password = password,
            name = name,
            role = Role.CLIENT
        )
        userDao.insertUser(newUser)
        _currentUserState.value = newUser
        return Result.success(newUser)
    }

    override fun logout() {
        _currentUserState.value = null
    }
}
