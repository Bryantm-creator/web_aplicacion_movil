package com.proyecto.clinixpert.ui.auth.signInScreen

import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.FirebaseAuthInvalidUserException
import com.google.firebase.auth.FirebaseUser
import kotlinx.coroutines.tasks.await


class SignInRepository {
    suspend fun loginUser(email: String, password: String): FirebaseUser? {
        return try {
            val authResult = FirebaseAuth.getInstance().signInWithEmailAndPassword(email, password).await()
            authResult.user
        } catch (e: FirebaseAuthInvalidUserException) {
            null // Retorna null si no está registrado
        } catch (e: Exception) {
            null
        }
    }
}