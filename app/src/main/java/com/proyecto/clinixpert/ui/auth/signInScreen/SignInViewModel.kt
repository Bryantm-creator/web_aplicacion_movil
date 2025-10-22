package com.proyecto.clinixpert.ui.auth.signInScreen

import android.app.Application
import android.content.SharedPreferences
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.viewModelScope
import com.proyecto.clinixpert.base.BaseViewModel
import com.proyecto.clinixpert.model.User
import com.proyecto.clinixpert.utils.Constants
import com.proyecto.clinixpert.utils.Logger
import com.proyecto.clinixpert.utils.SharedPrefsExtension.saveUserToSharedPrefs
import com.proyecto.clinixpert.utils.Validator.Companion.isValidEmail
import com.proyecto.clinixpert.utils.Validator.Companion.isValidPassword
import com.google.firebase.database.FirebaseDatabase
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch


class SignInViewModel(application: Application) : BaseViewModel(application) {
    private val email = MutableLiveData<String>()
    private val password = MutableLiveData<String>()
    var enableLoginButton = MutableLiveData<Boolean>()
    var userIDLiveData = MutableLiveData<String>()
    var userLiveData = MutableLiveData<User>()
    var errorLiveData = MutableLiveData<String>()
    var sharedPreferenceLiveData = MutableLiveData<Boolean>()
    private val signInRepository: SignInRepository = SignInRepository()

    fun setEmail(email: String) {
        this.email.value = email
        updateButtonState()
    }

    fun setPassword(password: String) {
        this.password.value = password
        updateButtonState()
    }

    fun login() = viewModelScope.launch(Dispatchers.IO) {

        val emailInput = email.value
        val passwordInput = password.value

        if (emailInput.isNullOrEmpty() || emailInput.isValidEmail().not()) {
            errorLiveData.postValue("Por favor, ingrese un correo electrónico válido")
            return@launch
        }

        if (passwordInput.isNullOrEmpty() || passwordInput.isValidPassword().not()) {
            errorLiveData.postValue("Por favor, ingrese una contraseña válida")
            return@launch
        }

        val user = signInRepository.loginUser(emailInput, passwordInput)

        if (user == null) {
            errorLiveData.postValue("Por favor revise sus datos")
            return@launch
        } else {
            userIDLiveData.postValue(user.uid)
        }
    }

    fun getUserFromFirebase() = viewModelScope.launch(Dispatchers.IO) {
        FirebaseDatabase.getInstance().reference.child(Constants.Users).child(userIDLiveData.value!!)
            .get().addOnSuccessListener {

                try {

                    val user = User(
                        UID = it.child("uid").value.toString().trim(),
                        Name = it.child("name").value.toString().trim(),
                        Age = it.child("age").value.toString().trim().toInt(),
                        Email = it.child("email").value.toString().trim(),
                        Phone = it.child("phone").value.toString().trim(),
                        isDoctor = it.child("doctor").value.toString().trim(),
                        Specialist = it.child("specialist").value.toString().trim(),
                        Gender = it.child("gender").value.toString().trim(),
                        Address = it.child("address").value.toString().trim(),
                        Stats = it.child("stats").value.toString().trim(),
                        Prescription = it.child("prescription").value.toString().trim(),
                    )

                    userLiveData.postValue(user)
                } catch (e: Exception) {
                    Logger.debugLog("Error: ${e.message} y edad es ${it.child("age").value.toString().trim()}")
                    errorLiveData.postValue(e.message.toString())
                }

            }.addOnFailureListener {
                errorLiveData.postValue(it.message.toString())
            }
    }

    fun saveInSharedPreference(sharedPreferences: SharedPreferences) {
        val user = userLiveData.value
        sharedPreferences.saveUserToSharedPrefs(user!!)
        sharedPreferenceLiveData.postValue(true)
    }

    private fun updateButtonState() {
        val requiredField =
            email.value.isNullOrEmpty() || password.value.isNullOrEmpty()
        enableLoginButton.value = requiredField.not()
    }
}