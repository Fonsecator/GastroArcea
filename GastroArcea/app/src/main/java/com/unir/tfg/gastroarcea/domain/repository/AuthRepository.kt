package com.unir.tfg.gastroarcea.domain.repository

import com.unir.tfg.gastroarcea.data.ds.AuthDS

interface AuthRepositoryInterface {
    suspend fun login(email: String, password: String): Boolean
    suspend fun registrar(email: String, password: String, name: String): Boolean
    suspend fun logout(): Boolean
    suspend fun getCurrentUser(): String?
}

public class AuthRepository (private val authDS: AuthDS = AuthDS()
) : AuthRepositoryInterface {

    override suspend fun login(email: String, password: String): Boolean {
        return authDS.login(email, password)
    }

    override suspend fun registrar(email: String, password: String, name: String): Boolean {
        return authDS.registrar(email, password, name)
    }
    override suspend fun logout(): Boolean {
        return authDS.logout()
    }
    override suspend fun getCurrentUser(): String? {
        return authDS.getCurrentUser()
    }
}
