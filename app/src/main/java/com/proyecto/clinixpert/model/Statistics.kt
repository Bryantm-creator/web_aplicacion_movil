package com.proyecto.clinixpert.model

import android.os.Parcelable
import kotlinx.parcelize.Parcelize

// Permite enviar objetos entre Activities o Fragments fácilmente
@Parcelize
data class HealthData(
    var name: String? = null,          // Nombre del paciente o registro
    var tests: List<TestResult>? = null, // Lista de resultados médicos
    var healthId: String? = null       // ID único del historial o registro
) : Parcelable {

    // Metodo opcional que ordena los resultados por fecha (comentado)
    // fun getSortedTests(): List<TestResult> {
    //     return tests?.sortedBy { it.dateTime } ?: emptyList()
    // }
}

// Representa un resultado médico individual (ej. análisis o examen)
@Parcelize
data class TestResult(
    var result: String? = null,   // Resultado del examen (ej. "Normal", "Alto")
    var dateTime: String? = null  // Fecha y hora del resultado
) : Parcelable
