package com.proyecto.clinixpert.utils

import android.annotation.SuppressLint
import android.app.Activity
import android.content.Context
import android.content.Intent
import android.net.Uri
import android.view.View
import android.widget.Toast
import androidx.core.content.ContextCompat.startActivity
import com.proyecto.clinixpert.R
import com.proyecto.clinixpert.model.Doctor
import com.proyecto.clinixpert.model.Gender
import com.proyecto.clinixpert.model.Specialist

object Utils {

    @SuppressLint("QueryPermissionsNeeded", "IntentReset")
    fun sendEmailToGmail(activity: Activity, subject: String?, body: String?, email: String?) {
        val emailIntent = Intent().apply {
            action = Intent.ACTION_SEND
            data = Uri.parse("mailto:")
            type = "text/plain"
            putExtra(Intent.EXTRA_EMAIL, arrayOf(email))
            putExtra(Intent.EXTRA_SUBJECT, subject)
            putExtra(Intent.EXTRA_TEXT, body)
        }
        if (emailIntent.resolveActivity(activity.packageManager) != null) {
            emailIntent.setPackage("com.google.android.gm")
            startActivity(activity, emailIntent, null)
        } else {
            Toast.makeText(
                activity,
                "No hay aplicación disponible para enviar correos.",
                Toast.LENGTH_SHORT
            ).show()
        }
    }

    fun containsLetters(phone: String, searchedData: String): Boolean {
        return phone.trim().lowercase().toStringWithoutSpaces().contains(
            searchedData.lowercase().trim().toStringWithoutSpaces()
        )
    }

    fun View.setNonDuplicateClickListener(listener: View.OnClickListener?) {
        setOnClickListener {
            var lastClickTime: Long = 0
            if (getTag(R.id.TAG_CLICK_TIME) != null) {
                lastClickTime = getTag(R.id.TAG_CLICK_TIME) as Long
            }
            val curTime = System.currentTimeMillis()
            if (curTime - lastClickTime > context.resources.getInteger(R.integer.duplicate_click_delay)) {
                listener?.onClick(this)
                setTag(R.id.TAG_CLICK_TIME, curTime)
            }
        }
    }

    fun View.show() {
        visibility = View.VISIBLE
    }

    fun View.hide() {
        visibility = View.GONE
    }

    fun View.invisible() {
        visibility = View.INVISIBLE
    }

    fun String.toStringWithoutSpaces(): String {
        val stringBuilder = StringBuilder()
        for (char in this.toCharArray())
            if (char.isDigit() or char.isLetter())
                stringBuilder.append(char)
        return stringBuilder.toString()
    }

    fun getListOfSpecialization(): List<String> {
        return listOf(
            "Alergólogo",
            "Anestesiólogo",
            "Cardiólogo",
            "Dentista",
            "Otorrinolaringólogo",
            "Gastroenterólogo",
            "Psiquiatra",
            "Radiólogo",
            "Neumólogo",
            "Neurólogo",
            "Ginecólogo",
            "Ortopedista",
            "Urólogo",
            "Reumatólogo"
        )
    }

    fun getListOfIsDoctor(): List<String> {
        return listOf(
            Doctor.IS_DOCTOR.toDisplayString(),
            Doctor.IS_NOT_DOCTOR.toDisplayString()
        )
    }

    fun getListOfGenders(): List<String> {
        return listOf(
            Gender.MALE.toDisplayString(),
            Gender.FEMALE.toDisplayString(),
            Gender.OTHER.toDisplayString()
        )
    }

    fun setDiseaseValues(context: Context): HashMap<String, Float> {
        val diseaseValue: HashMap<String, Float> = HashMap()

        // Cardiovasculares
        diseaseValue["Presión arterial alta"] = 6f
        diseaseValue["Colesterol alto"] = 5f
        diseaseValue["Angina de pecho"] = 4f
        diseaseValue["Trastornos del ritmo cardíaco"] = 5f
        diseaseValue["Fibrilación auricular"] = 4f

        // Dentales
        diseaseValue["Caries dental"] = 6f
        diseaseValue["Enfermedad de las encías"] = 5f
        diseaseValue["Dientes agrietados"] = 3f
        diseaseValue["Infección de raíz"] = 4f
        diseaseValue["Pérdida de dientes"] = 2f

        // Mentales
        diseaseValue["Depresión"] = 6f
        diseaseValue["Trastorno de ansiedad"] = 5f
        diseaseValue["Bipolaridad"] = 5f
        diseaseValue["Trastornos del sueño"] = 4f

        return diseaseValue
    }

    fun setConditionValue(context: Context): HashMap<String, Float> {
        val conditionValue: HashMap<String, Float> = HashMap()
        conditionValue["Dolor fuerte"] = 2.0f
        conditionValue["Dolor leve"] = 1.5f
        conditionValue["Sin dolor"] = 1.0f
        return conditionValue
    }

    fun initializeSpecializationWithDiseasesLists(): HashMap<String, ArrayList<String>> {
        val mapOfDiseasesList: HashMap<String, ArrayList<String>> = HashMap()

        val specialistsAndDiseases = listOf(
            "Alergólogo" to arrayOf(
                "No estoy seguro",
                "Asma",
                "Alergias en la piel",
                "Vómitos o diarrea",
                "Baja de presión",
                "Enrojecimiento o urticaria",
                "Dificultad para respirar",
                "Hinchazón de garganta o lengua"
            ),
            "Anestesiólogo" to arrayOf(
                "No estoy seguro",
                "Dolor de espalda o muscular",
                "Escalofríos por baja temperatura",
                "Dificultad al orinar",
                "Fatiga",
                "Dolor de cabeza",
                "Picazón",
                "Artritis infecciosa"
            ),
            "Cardiólogo" to arrayOf(
                "No estoy seguro",
                "Presión arterial alta",
                "Colesterol alto",
                "Angina de pecho",
                "Trastornos del ritmo cardíaco",
                "Fibrilación auricular"
            ),
            "Dentista" to arrayOf(
                "No estoy seguro",
                "Caries dental",
                "Enfermedad de las encías",
                "Diente fracturado",
                "Infección de raíz",
                "Pérdida de dientes"
            ),
            "Otorrinolaringólogo" to arrayOf(
                "No estoy seguro",
                "Problemas de audición",
                "Alergias",
                "Congestión nasal",
                "Infección de amígdalas",
                "Amígdalas agrandadas"
            ),
            "Gastroenterólogo" to arrayOf(
                "No estoy seguro",
                "Diarrea",
                "Intoxicación alimentaria",
                "Gases",
                "Síndrome del intestino irritable",
                "Pancreatitis",
                "Dolor de estómago"
            ),
            "Psiquiatra" to arrayOf(
                "No estoy seguro",
                "Depresión",
                "Trastorno de ansiedad",
                "Bipolaridad",
                "Trastornos del sueño"
            ),
            "Radiólogo" to arrayOf(
                "No estoy seguro",
                "Tumor cerebral",
                "Cáncer de mama",
                "Cálculos renales",
                "Cáncer de hígado",
                "Dolor de cuello"
            ),
            "Neumólogo" to arrayOf(
                "No estoy seguro",
                "Asma",
                "Dolor en el pecho",
                "COVID-19",
                "Hipertensión pulmonar",
                "Tuberculosis"
            ),
            "Neurólogo" to arrayOf(
                "No estoy seguro",
                "Lesión de médula espinal",
                "Alzheimer",
                "Esclerosis lateral amiotrófica",
                "Aneurisma cerebral"
            ),
            "Ginecólogo" to arrayOf(
                "No estoy seguro",
                "Sangrado durante el embarazo",
                "Infertilidad femenina",
                "Menopausia",
                "Cólicos menstruales",
                "Quistes ováricos"
            ),
            "Ortopedista" to arrayOf(
                "No estoy seguro",
                "Fractura de huesos",
                "Esguince muscular",
                "Dolor de espalda",
                "Lesiones de tendones o ligamentos"
            ),
            "Urólogo" to arrayOf(
                "No estoy seguro",
                "Cálculos renales",
                "Infección urinaria",
                "Retención urinaria",
                "Sangre en la orina",
                "Disfunción eréctil"
            ),
            "Reumatólogo" to arrayOf(
                "No estoy seguro",
                "Artritis reumatoide",
                "Lupus",
                "Vasculitis",
                "Esclerodermia"
            )
        )

        for ((specialization, diseases) in specialistsAndDiseases) {
            mapOfDiseasesList[specialization] = diseases.toList() as ArrayList<String>
        }

        return mapOfDiseasesList
    }

    fun makePhoneCall(activity: Activity, phone: String?) {
        val intent = Intent(Intent.ACTION_DIAL)
        intent.data = Uri.parse("tel:$phone")
        activity.startActivity(intent)
    }
}
