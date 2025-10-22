package com.proyecto.clinixpert.ui.introduction

import android.content.Intent
import androidx.appcompat.app.AppCompatActivity
import android.os.Bundle
import com.proyecto.clinixpert.ui.HomeActivity
import com.proyecto.clinixpert.R
import com.proyecto.clinixpert.ui.auth.signInScreen.SignInScreen
import com.proyecto.clinixpert.utils.Logger
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.FirebaseUser
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

class Splashscreen : AppCompatActivity() {

    private lateinit var auth: FirebaseAuth

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_splashscreen)

        supportActionBar?.hide()
        auth = FirebaseAuth.getInstance(); //Inicia Firebase Auth
        val currentUser: FirebaseUser? = auth.currentUser //Obtiene el usuario actual
        Logger.debugLog("Usuario actual: $currentUser")

        if (currentUser == null) sendUserToLoginActivity() //Si el usuario no ha iniciado sesión enviarlo a Actividad de Incorporación
        else {
            //Si el usuario inició sesión la última vez
            CoroutineScope(Dispatchers.Main).launch {
                //Si el usuario ha iniciado sesión enviarlo a Actividad de inicio
                delay(2000L)
                val loginIntent =
                   Intent(
                        this@Splashscreen,
                        HomeActivity::class.java
                    ) //Si el correo electrónico del usuario está verificado
                loginIntent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK)
                startActivity(loginIntent)
                finish()
            }
        }
    }

    private fun sendUserToLoginActivity() {
        CoroutineScope(Dispatchers.Main).launch {
            delay(2000L)
            val loginIntent = Intent(
                this@Splashscreen,
                SignInScreen::class.java
            )
            loginIntent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK)
            startActivity(loginIntent)
            finish()
        }
    }

}