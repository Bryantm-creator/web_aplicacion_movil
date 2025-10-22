package com.proyecto.clinixpert.ui.mainFragments.home

import android.app.Application
import android.content.SharedPreferences
import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.viewModelScope
import com.proyecto.clinixpert.base.BaseViewModel
import com.proyecto.clinixpert.model.Doctor
import com.proyecto.clinixpert.model.User
import com.proyecto.clinixpert.utils.Constants
import com.proyecto.clinixpert.utils.Logger
import com.proyecto.clinixpert.utils.SharedPrefsExtension.getUserFromSharedPrefs
import com.google.firebase.database.DataSnapshot
import com.google.firebase.database.DatabaseError
import com.google.firebase.database.FirebaseDatabase
import com.google.firebase.database.ValueEventListener
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch

class HomeViewModel(application: Application) : BaseViewModel(application) {

    private val _searchedDoctor: MutableLiveData<String> by lazy { MutableLiveData() }
    val searchedDoctor: LiveData<String> = _searchedDoctor
    var totalRating: MutableLiveData<Float> = MutableLiveData()
    var user: MutableLiveData<User> = MutableLiveData()
    var doctorList = MutableLiveData<List<User>>()
    private var doctorListTemp: MutableList<User> = mutableListOf()

    init {
        totalRating.value = 5.0f
    }

    // 🔹 Obtiene los datos del usuario guardados en las preferencias
    fun getDataFromSharedPreference(sharedPreference: SharedPreferences) =
        viewModelScope.launch(Dispatchers.IO) {
            val userObj = sharedPreference.getUserFromSharedPrefs()
            user.postValue(userObj)
        }

    // 🔹 Obtiene el puntaje o calificación total del usuario desde Firebase
    fun getTotalRating() = viewModelScope.launch(Dispatchers.IO) {
        FirebaseDatabase.getInstance().reference.child(Constants.Users).child(user.value?.UID!!)
            .addValueEventListener(object : ValueEventListener {
                override fun onDataChange(snapshot: DataSnapshot) {
                    if (snapshot.child("totalRating").exists()) {
                        totalRating.value =
                            snapshot.child("totalRating").value.toString().toFloat()
                    }
                }

                override fun onCancelled(error: DatabaseError) {
                    Logger.debugLog("❌ Error al obtener la calificación total: ${error.message}")
                }
            })
    }

    // 🔹 Obtiene la lista de doctores registrados desde Firebase
    fun getDoctorList() {
        FirebaseDatabase.getInstance().reference.child(Constants.Users)
            .addValueEventListener(object : ValueEventListener {
                override fun onDataChange(snapshot: DataSnapshot) {
                    snapshot.children.forEach {
                        it?.let {
                            if (it.child("doctor").value.toString()
                                    .trim() == Doctor.IS_DOCTOR.toItemString()
                            ) {
                                addAsDoctor(it)
                            }
                        }
                    }
                }

                override fun onCancelled(error: DatabaseError) {
                    Logger.debugLog("❌ Error al obtener la lista de doctores: ${error.message}")
                }
            })
        doctorList.value = doctorListTemp
        doctorListTemp = mutableListOf()
    }

    // 🔹 Convierte un registro de Firebase en un objeto de tipo Doctor (User)
    private fun addAsDoctor(it: DataSnapshot) {
        try {
            val doctorItem = User(
                UID = it.child("uid").value.toString().trim(),
                Name = it.child("name").value.toString().trim(),
                Age = it.child("age").value.toString().toInt(),
                Email = it.child("email").value.toString().trim(),
                Phone = it.child("phone").value.toString().trim(),
                isDoctor = it.child("isDoctor").value.toString().trim(),
                Specialist = it.child("specialist").value.toString().trim(),
                Gender = it.child("gender").value.toString().trim(),
                Address = it.child("address").value.toString().trim(),
                Stats = it.child("stats").value.toString().trim(),
                Prescription = it.child("prescription").value.toString().trim(),
            )
            doctorListTemp.add(doctorItem)
            doctorList.value = doctorListTemp
        } catch (e: Exception) {
            Logger.debugLog("⚠️ Error al agregar el doctor: ${e.message}. Snapshot: $it")
        }
    }

    // 🔹 Actualiza el nombre del doctor que el usuario está buscando
    fun searchDoctor(doctorName: String) {
        _searchedDoctor.value = doctorName
    }
}
