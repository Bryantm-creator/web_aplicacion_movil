package com.proyecto.clinixpert.base

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewmodel.CreationExtras
import com.proyecto.clinixpert.ui.auth.forgotPassword.ForgotPasswordViewModel
import com.proyecto.clinixpert.ui.auth.signInScreen.SignInViewModel
import com.proyecto.clinixpert.ui.auth.signUpScreen.SecondScreen.SignUpSecondViewModel
import com.proyecto.clinixpert.ui.auth.signUpScreen.firstScreen.SignUpFirstViewModel
import com.proyecto.clinixpert.ui.mainFragments.appointments.MyAppointmentsViewModel
import com.proyecto.clinixpert.ui.mainFragments.appointments.PatientQueueViewModel
import com.proyecto.clinixpert.ui.mainFragments.home.HomeViewModel
import com.proyecto.clinixpert.ui.mainFragments.home.appointment_booking.AppointmentBookingViewModel
import com.proyecto.clinixpert.ui.mainFragments.home.appointment_booking.DoctorDetailsViewModel
import com.proyecto.clinixpert.ui.mainFragments.settings.SettingsViewModel
import com.proyecto.clinixpert.ui.mainFragments.settings.profile.ProfileViewModel
import com.proyecto.clinixpert.ui.mainFragments.stats.AddStatsDataViewModel
import com.proyecto.clinixpert.ui.mainFragments.stats.StatisticsViewModel

class ViewModelFactory : ViewModelProvider.Factory {
    @Suppress("UNCHECKED_CAST")
    override fun <T : ViewModel> create(modelClass: Class<T>, extras: CreationExtras): T =
        with(modelClass) {

            //Obtener el objeto de aplicación desde extras
            val application = checkNotNull(extras[ViewModelProvider.AndroidViewModelFactory.APPLICATION_KEY])
            when {
                isAssignableFrom(HomeViewModel::class.java) -> {
                    HomeViewModel(application)
                }
                isAssignableFrom(SignUpFirstViewModel::class.java) -> {
                    SignUpFirstViewModel(application)
                }
                isAssignableFrom(SignUpSecondViewModel::class.java) -> {
                    SignUpSecondViewModel(application)
                }
                isAssignableFrom(SignInViewModel::class.java) -> {
                    SignInViewModel(application)
                }
                isAssignableFrom(ForgotPasswordViewModel::class.java) -> {
                    ForgotPasswordViewModel(application)
                }
                isAssignableFrom(AppointmentBookingViewModel::class.java) -> {
                    AppointmentBookingViewModel(application)
                }
                isAssignableFrom(DoctorDetailsViewModel::class.java) -> {
                    DoctorDetailsViewModel(application)
                }
                isAssignableFrom(MyAppointmentsViewModel::class.java) -> {
                    MyAppointmentsViewModel(application)
                }
                isAssignableFrom(PatientQueueViewModel::class.java) -> {
                    PatientQueueViewModel(application)
                }
                isAssignableFrom(SettingsViewModel::class.java) -> {
                    SettingsViewModel(application)
                }
                isAssignableFrom(ProfileViewModel::class.java) -> {
                    ProfileViewModel(application)
                }
                isAssignableFrom(AddStatsDataViewModel::class.java) -> {
                    AddStatsDataViewModel(application)
                }
                isAssignableFrom(StatisticsViewModel::class.java) -> {
                    StatisticsViewModel(application)
                }


                else -> throw IllegalArgumentException("Unknown ViewModel class")
            }
        } as T
}