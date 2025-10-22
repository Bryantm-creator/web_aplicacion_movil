package com.proyecto.clinixpert.base

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.MutableLiveData

// ViewModel base que usan las demás pantallas del proyecto.
// Sirve para manejar estados generales, como mostrar u ocultar el progreso.
open class BaseViewModel(application: Application) : AndroidViewModel(application) {

    // Controla cuándo se muestra o se oculta un indicador de carga (loading)
    val progressLiveData: MutableLiveData<Boolean> by lazy { MutableLiveData() }
}
