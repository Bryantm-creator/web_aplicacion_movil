package com.proyecto.clinixpert.ui.mainFragments.appointments

import android.app.Application
import androidx.lifecycle.MutableLiveData
import com.proyecto.clinixpert.base.BaseViewModel
import com.proyecto.clinixpert.model.DoctorAppointment
import com.proyecto.clinixpert.model.Rating
import com.proyecto.clinixpert.utils.Constants
import com.proyecto.clinixpert.utils.Logger
import com.google.firebase.database.DataSnapshot
import com.google.firebase.database.DatabaseError
import com.google.firebase.database.FirebaseDatabase
import com.google.firebase.database.ValueEventListener


class PatientQueueViewModel(application: Application) : BaseViewModel(application) {

    val doctorUserID = MutableLiveData<String>()
    val selectedDate = MutableLiveData<String>()
    private val hideDateSelector = MutableLiveData<Boolean>()
    val patientsListLiveData = MutableLiveData<List<DoctorAppointment>>()


    fun setPassedData(
        doctorUserID: String,
        selectedDate: String,
        hideDateSelector: Boolean = false
    ) {
        this.doctorUserID.value = doctorUserID
        this.selectedDate.value = selectedDate
        this.hideDateSelector.value = hideDateSelector
    }

    fun getPatientsListFromFirebase() {
        val patientsList = mutableListOf<DoctorAppointment>()
        FirebaseDatabase.getInstance().getReference(Constants.Users).child(doctorUserID.value.toString())
            .child("DoctorsAppointments").child(selectedDate.value.toString()).orderByChild("TotalPoints")
            .addValueEventListener(object : ValueEventListener {
                override fun onDataChange(snapshot: DataSnapshot) {
                    if (snapshot.exists()) {
                        for (appointmentSnapshot in snapshot.children) {
                            val appointment =
                                appointmentSnapshot.getValue(DoctorAppointment::class.java)
                            Logger.debugLog("Cita: ${appointment!!}")

                            patientsList.add(appointment)
                            patientsList.sortWith(compareBy { it.TotalPoints })
                            patientsList.reverse()
                            Logger.debugLog("Lista de pacientes: $patientsList")
                        }
                        patientsListLiveData.postValue(patientsList as ArrayList<DoctorAppointment>?)
                    } else {
                        patientsListLiveData.postValue(patientsList as ArrayList<DoctorAppointment>?)
                        Logger.debugLog("No se encontraron citas para la fecha: ${selectedDate.value} y el doctor: ${doctorUserID.value}")
                    }
                }

                override fun onCancelled(error: DatabaseError) {}
            })
    }


    fun updateRating(rating: Rating) {
        try {
            FirebaseDatabase.getInstance()
                .getReference(Constants.Users).child(rating.patientId).get()
                .addOnSuccessListener { snapShot ->

                    var total = 0f
                    var size = 0

                    snapShot.child("ratings").children.forEach { ratingSnapshot ->
                        total += ratingSnapshot.child("rating").value.toString().toFloat()
                        size++
                    }

                    val totalRatingSize: Int = if (size == 0) 2 else size + 1

                    if (total == 0f)
                        total = 5f

                    val totalRatingGiven = total + rating.rating
                    val newRating = totalRatingGiven / totalRatingSize

                    Logger.debugLog("Total: $total")
                    Logger.debugLog("Cantidad: $size")
                    Logger.debugLog("Tamaño total de calificaciones: $totalRatingSize")
                    Logger.debugLog("Suma total de calificaciones: $totalRatingGiven")
                    Logger.debugLog("Nueva calificación: $newRating")

                    snapShot.child("totalRating").ref.setValue(newRating)
                    snapShot.child("ratings").ref.push().setValue(rating)
                }

            Logger.debugLog("Calificación: $rating")
        } catch (e: Exception) {
            Logger.debugLog("Error al calificar: $e")
        }
    }


}