package com.proyecto.clinixpert.ui.mainFragments.home.appointment_booking

import android.app.Application
import android.content.SharedPreferences
import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.viewModelScope
import com.proyecto.clinixpert.base.BaseViewModel
import com.proyecto.clinixpert.model.Summary
import com.proyecto.clinixpert.model.User
import com.proyecto.clinixpert.utils.Constants
import com.proyecto.clinixpert.utils.Logger
import com.proyecto.clinixpert.utils.SharedPrefsExtension.getUserFromSharedPrefs
import com.proyecto.clinixpert.utils.Utils
import com.google.firebase.database.FirebaseDatabase
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.async
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.util.Calendar
import android.widget.Toast
import kotlinx.coroutines.MainScope

class AppointmentBookingViewModel(application: Application) : BaseViewModel(application) {

    private lateinit var mapOfDiseasesList: HashMap<String, ArrayList<String>>
    private lateinit var diseaseValue: HashMap<String, Float>
    var appointmentDate = MutableLiveData<String>()
    var appointmentTime = MutableLiveData<String>()
    var appointmentDisease = MutableLiveData<String>()
    var appointmentCondition = MutableLiveData<String>()
    var appointmentEnableButtonSlider = MutableLiveData<Boolean>()

    var fireStatusMutableLiveData = MutableLiveData<Boolean>()
    private val _navigateToBookingSummary = MutableLiveData<Summary>()

    private var userLiveData = MutableLiveData<User>()
    val navigateToBookingSummary: LiveData<Summary> get() = _navigateToBookingSummary

    fun setAppointmentDate(date: String) {
        appointmentDate.value = date
        updateButtonState()
    }

    fun setAppointmentTime(time: String) {
        appointmentTime.value = time
        updateButtonState()
    }

    fun setAppointmentDisease(disease: String) {
        appointmentDisease.value = disease
        updateButtonState()
    }

    fun setAppointmentCondition(condition: String) {
        appointmentCondition.value = condition
        updateButtonState()
    }

    fun bookAppointment(
        doctorType: String?,
        doctorUid: String,
        doctorName: String,
        doctorEmail: String,
        doctorPhone: String,
        conditionValue: HashMap<String, Float>
    ) = viewModelScope.launch {

        try {
            val totalPoint: Int

            val rightNow = Calendar.getInstance()
            val currentHourIn24Format: Int = rightNow.get(Calendar.HOUR_OF_DAY)
            val firstComeFirstServe = 1 + (0.1 * ((currentHourIn24Format / 10) + 1))

            Logger.debugLog("Orden por llegada: $firstComeFirstServe")
            Logger.debugLog("Valor de enfermedad: ${diseaseValue[appointmentDisease.value]}")
            Logger.debugLog("Valor de condición: ${conditionValue[appointmentCondition.value]}")
            Logger.debugLog("Hora actual en formato 24h: $currentHourIn24Format")

            // ✅ Evita errores si los valores son nulos
            val disease = diseaseValue[appointmentDisease.value] ?: 1.0f
            val condition = conditionValue[appointmentCondition.value] ?: 1.0f

            Logger.debugLog("Enfermedad seleccionada: ${appointmentDisease.value} -> $disease")
            Logger.debugLog("Condición seleccionada: ${appointmentCondition.value} -> $condition")

            val temp = disease + condition
            totalPoint = (temp * firstComeFirstServe).toInt()

            Logger.debugLog("Puntaje total: $totalPoint")

            // Datos de la cita que se guardarán en Firebase
            val appointmentD: HashMap<String, String> = HashMap()
            appointmentD["PatientName"] = userLiveData.value?.Name.toString()
            appointmentD["PatientPhone"] = userLiveData.value?.Phone.toString()
            appointmentD["Time"] = appointmentTime.value.toString()
            appointmentD["Date"] = appointmentDate.value.toString()
            appointmentD["Disease"] = appointmentDisease.value.toString()
            appointmentD["PatientCondition"] = appointmentCondition.value.toString()
            appointmentD["Prescription"] = userLiveData.value?.Prescription.toString()
            appointmentD["TotalPoints"] = totalPoint.toString().trim()
            appointmentD["DoctorUID"] = doctorUid
            appointmentD["PatientID"] = userLiveData.value?.UID.toString()

            val appointmentP: HashMap<String, String> = HashMap()
            appointmentP["DoctorUID"] = doctorUid
            appointmentP["DoctorName"] = doctorName
            appointmentP["DoctorPhone"] = doctorPhone
            appointmentP["Date"] = appointmentDate.value.toString()
            appointmentP["Time"] = appointmentTime.value.toString()
            appointmentP["Disease"] = appointmentDisease.value.toString()
            appointmentP["PatientCondition"] = appointmentCondition.value.toString()
            appointmentP["Prescription"] = userLiveData.value?.Prescription.toString()
            appointmentP["PatientID"] = userLiveData.value?.UID.toString()

            val summary = Summary(
                doctorName = doctorName,
                doctorSpeciality = doctorType.toString(),
                doctorEmail = doctorEmail,
                doctorPhone = doctorPhone,
                appointmentDate = appointmentDate.value.toString(),
                appointmentTime = appointmentTime.value.toString(),
                disease = appointmentDisease.value.toString(),
                painLevel = appointmentCondition.value.toString(),
                totalPoint = totalPoint
            )
            _navigateToBookingSummary.value = summary

            Logger.debugLog("Resumen: $summary")
            Logger.debugLog("Datos del doctor: $appointmentD")
            Logger.debugLog("Datos del paciente: $appointmentP")

            // ✅ Mostrar en pantalla los datos de la cita al usuario
            MainScope().launch {
                Toast.makeText(
                    getApplication(),
                    "✅ Cita registrada correctamente:\n📅 Fecha: ${appointmentDate.value}\n⏰ Hora: ${appointmentTime.value}\n👨‍⚕️ Doctor: $doctorName",
                    Toast.LENGTH_LONG
                ).show()
            }

            // 🔹 Guardar datos en Firebase
            val firebaseUploadJob = viewModelScope.launch {

                val appointmentDBUserDoctor = viewModelScope.async(Dispatchers.IO) {
                    updateUserDoctorAppointment(
                        doctorUid,
                        userLiveData.value?.UID.toString(),
                        appointmentD
                    )
                }

                val appointmentDBPatient = viewModelScope.async(Dispatchers.IO) {
                    updateUserPatientAppointment(
                        userLiveData.value?.UID.toString(),
                        doctorUid,
                        appointmentP
                    )
                }

                fireStatusMutableLiveData.postValue(
                    appointmentDBUserDoctor.await() && appointmentDBPatient.await()
                )
            }

            firebaseUploadJob.join()

        } catch (e: Exception) {
            Logger.debugLog("Excepción: ${e.message}")
        }
    }

    private suspend fun updateUserPatientAppointment(
        userId: String,
        doctorUid: String,
        appointmentP: HashMap<String, String>
    ): Boolean {

        var res = true
        return withContext(Dispatchers.IO) {
            FirebaseDatabase.getInstance().getReference("Users").child(userId)
                .child("PatientsAppointments").child(appointmentP["Date"]!!).child(doctorUid)
                .setValue(appointmentP)
                .addOnSuccessListener {
                    Logger.debugLog("✅ Cita del paciente actualizada correctamente")
                }.addOnFailureListener {
                    Logger.debugLog("❌ Error al actualizar la cita del paciente")
                    res = false
                }
            res
        }
    }

    private suspend fun updateUserDoctorAppointment(
        doctorUid: String,
        userId: String,
        appointmentD: HashMap<String, String>
    ): Boolean {

        var result = true
        return withContext(Dispatchers.IO) {
            FirebaseDatabase.getInstance().getReference(Constants.Users).child(doctorUid)
                .child("DoctorsAppointments").child(appointmentD["Date"]!!).child(userId)
                .setValue(appointmentD)
                .addOnSuccessListener {
                    Logger.debugLog("✅ Cita del doctor actualizada correctamente")
                }.addOnFailureListener {
                    Logger.debugLog("❌ Error al actualizar la cita del doctor")
                    result = false
                }
            result
        }
    }

    fun initializeSpecializationWithDiseasesLists() {
        mapOfDiseasesList = Utils.initializeSpecializationWithDiseasesLists()
    }

    fun setDiseaseValues(diseaseValue: HashMap<String, Float>) {
        this.diseaseValue = diseaseValue
    }

    fun getDataFromSharedPref(sharedPreference: SharedPreferences) {
        userLiveData.value = sharedPreference.getUserFromSharedPrefs()
    }

    private fun updateButtonState() {
        val requiredField =
            appointmentDate.value.isNullOrEmpty()
                    || appointmentTime.value.isNullOrEmpty()
                    || appointmentDisease.value.isNullOrEmpty()
                    || appointmentCondition.value.isNullOrEmpty()
        appointmentEnableButtonSlider.value = requiredField.not()
    }
}
