package com.proyecto.clinixpert.ui.mainFragments.home.appointment_booking

import android.app.Application
import com.proyecto.clinixpert.base.BaseViewModel
import com.proyecto.clinixpert.model.User

class DoctorDetailsViewModel(application: Application) : BaseViewModel(application) {

    private var doctor: User = User()

    fun initDoctor(doctorDetails: User) {
        doctor = doctorDetails
    }

    fun getDoctor(): User {
        return doctor
    }

}
