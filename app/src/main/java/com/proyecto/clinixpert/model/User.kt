package com.proyecto.clinixpert.model

import android.os.Parcelable
import kotlinx.parcelize.Parcelize

// Clase que representa los datos principales de un usuario (paciente o doctor)
@Parcelize
data class User(
    var Name: String? = null,
    var Email: String? = null,
    var Phone: String? = null,
    var UID: String? = null,
    // Indica si el usuario es doctor o no
    var isDoctor: String = Doctor.IS_NOT_DOCTOR.toItemString(),
    var Age: Int = 0,
    var Gender: String? = null,
    var Address: String? = null,
    // Especialidad del doctor (si aplica)
    var Specialist: String? = null,
    // Datos de estadísticas del usuario
    var Stats: String? = "0:0:0:0:0?0:0:0:0:0?0:0:0:0:0?0:0:0:0:0",
    // Receta médica asociada al usuario
    var Prescription: String? = null,
    // Promedio total de calificaciones del doctor
    var totalRating: Float = 5F,
    // Lista de calificaciones recibidas
    var ratings: List<Rating> = emptyList()
) : Parcelable

// Enum para identificar si el usuario es doctor o paciente
enum class Doctor {
    IS_DOCTOR,
    IS_NOT_DOCTOR;

    companion object {
        // Devuelve el tipo Doctor o Paciente según el texto recibido
        fun isDoctor(isDoctor: String): Doctor {
            return if (isDoctor == IS_DOCTOR.toDisplayString())
                IS_DOCTOR
            else
                IS_NOT_DOCTOR
        }

        // Devuelve un texto legible: "Doctor" o "Paciente"
        fun isDoctorString(isDoctor: String): String {
            return if (isDoctor == IS_DOCTOR.toDisplayString())
                "Doctor"
            else
                "Paciente"
        }
    }

    // Comprueba si el usuario actual es doctor
    fun isUserDoctor(): Boolean {
        return this.toItemString() == IS_DOCTOR.toItemString()
    }

    // Texto que se muestra al usuario
    fun toDisplayString(): String {
        return if (this == IS_DOCTOR) {
            "Sí, soy doctor"
        } else "No, no soy doctor"
    }

    // Texto interno usado en el código
    fun toItemString(): String {
        return if (this == IS_DOCTOR) {
            "Doctor"
        } else "Paciente"
    }
}

// Enum con las especialidades médicas disponibles
enum class Specialist {
    CARDIOLOGIST,
    DENTIST,
    ENT_SPECIALIST,
    OBSTETRICIAN_GYNAECOLOGIST,
    ORTHOPAEDIC_SURGEON,
    PSYCHIATRIST,
    RADIOLOGIST,
    PULMONOLOGIST,
    NEUROLOGIST,
    ALLERGISTS,
    GASTROENTEROLOGISTS;

    companion object {
        // Convierte texto en tipo de especialidad
        fun fromString(value: String): Specialist? {
            return values().find { it.name.equals(value, ignoreCase = true) }
        }
    }

    // Devuelve el nombre en español de cada especialidad
    fun toItemString(): String {
        return when (this) {
            CARDIOLOGIST -> "Cardiólogo"
            DENTIST -> "Dentista"
            ENT_SPECIALIST -> "Especialista en ORL"
            OBSTETRICIAN_GYNAECOLOGIST -> "Obstetra/Ginecólogo"
            ORTHOPAEDIC_SURGEON -> "Cirujano ortopédico"
            PSYCHIATRIST -> "Psiquiatra"
            RADIOLOGIST -> "Radiólogo"
            PULMONOLOGIST -> "Neumólogo"
            NEUROLOGIST -> "Neurólogo"
            ALLERGISTS -> "Alergólogo"
            GASTROENTEROLOGISTS -> "Gastroenterólogo"
        }
    }
}

// Enum para el género del usuario
enum class Gender(gender: String) {
    MALE("male"),
    FEMALE("female"),
    OTHER("other");

    companion object {
        // Convierte texto mostrado al tipo Gender
        fun getGenderToGender(gender: String): Gender {
            return when (gender) {
                MALE.toDisplayString() -> MALE
                FEMALE.toDisplayString() -> FEMALE
                else -> OTHER
            }
        }

        // Convierte texto mostrado a texto simple ("male", "female", "other")
        fun getGenderToString(gender: String): String {
            return when (gender) {
                MALE.toDisplayString() -> "male"
                FEMALE.toDisplayString() -> "female"
                else -> "other"
            }
        }
    }

    // Texto que se muestra en pantalla
    fun toDisplayString(): String {
        return when (this) {
            MALE -> "Masculino"
            FEMALE -> "Femenino"
            else -> "Otro"
        }
    }

    // Texto interno usado en la base de datos
    fun toItemString(): String {
        return when (this) {
            MALE -> "male"
            FEMALE -> "female"
            else -> "other"
        }
    }
}

// Clase que representa una calificación o reseña hecha a un doctor
@Parcelize
data class Rating(
    val patientId: String,   // ID del paciente que califica
    val doctorId: String,    // ID del doctor calificado
    val rating: Float,       // Puntuación otorgada
    val review: String,      // Comentario o reseña
    val timestamp: String,   // Fecha y hora de la reseña
    val patientName: String, // Nombre del paciente que calificó
) : Parcelable
