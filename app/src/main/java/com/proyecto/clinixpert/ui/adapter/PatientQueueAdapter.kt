package com.proyecto.clinixpert.ui.adapter

import android.annotation.SuppressLint
import android.content.Intent
import android.net.Uri
import android.os.Build
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.*
import androidx.annotation.RequiresApi
import androidx.recyclerview.widget.RecyclerView
import com.proyecto.clinixpert.model.DoctorAppointment
import com.proyecto.clinixpert.R
import com.proyecto.clinixpert.utils.Logger
import java.text.SimpleDateFormat
import java.time.LocalDateTime
import java.time.format.DateTimeFormatter
import java.util.Date

class PatientQueueAdapter(
    private val userID: String,
    val listener: (DoctorAppointment) -> Unit,
) : RecyclerView.Adapter<PatientQueueAdapter.DoctorAppointmentViewHolder>() {

    private var appointmentList: ArrayList<DoctorAppointment> = ArrayList()

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): DoctorAppointmentViewHolder {
        val itemView =
            LayoutInflater.from(parent.context).inflate(R.layout.appointment_list, parent, false)
        return DoctorAppointmentViewHolder(itemView)
    }

    @RequiresApi(Build.VERSION_CODES.O)
    @SuppressLint("SetTextI18n", "SimpleDateFormat")
    override fun onBindViewHolder(holder: DoctorAppointmentViewHolder, position: Int) {
        val currentItem = appointmentList[position]

        // 🔹 Mostrar nombre del paciente con teléfono si existe
        if (currentItem.PatientPhone.isNullOrEmpty()) {
            holder.name.text = currentItem.PatientName
        } else {
            holder.name.text = "${currentItem.PatientName} (${currentItem.PatientPhone})"
        }

        val userAndDoctorAreSamePerson = currentItem.DoctorUID == userID

        Logger.debugLog("Usuario actual: $userID y DoctorID: ${currentItem.DoctorUID} son la misma persona: $userAndDoctorAreSamePerson")

        // 🔹 Mostrar botón de calificación solo si la cita ya pasó
        if (currentItem.DoctorUID == userID) {
            val datesList: List<Date?> = getDates(currentItem.Date, currentItem.Time)
            /** Índice 0 = fecha actual, Índice 1 = fecha de la cita */

            Logger.debugLog("Fecha y hora actual: ${datesList[0]}")
            Logger.debugLog("Fecha y hora de la cita: ${datesList[1]}")
            datesList[1]?.let {
                val isBefore = it.before(datesList[0])
                if (isBefore) {
                    Logger.debugLog("✅ La cita ya finalizó — mostrando botón de calificación")
                    holder.rate.visibility = View.VISIBLE
                } else {
                    Logger.debugLog("⏳ La cita aún no ocurre — ocultando botón de calificación")
                    holder.rate.visibility = View.GONE
                }
            }
        }

        // 🔹 Mostrar enfermedad y condición
        holder.disease.text = "${currentItem.Disease} - ${currentItem.PatientCondition}"

        // 🔹 Abrir receta al hacer clic en el ícono de descarga
        holder.button.setOnClickListener {
            val intent =
                Intent(Intent.ACTION_VIEW, Uri.parse(currentItem.Prescription.toString().trim()))
            intent.flags = Intent.FLAG_ACTIVITY_NEW_TASK
            holder.button.context.startActivity(intent)
        }

        // 🔹 Listener para calificar al paciente
        holder.rate.setOnClickListener {
            listener(currentItem)
        }
    }

    @SuppressLint("SimpleDateFormat")
    @RequiresApi(Build.VERSION_CODES.O)
    private fun getDates(date: String?, time: String?): List<Date?> {
        val currentDateTime = LocalDateTime.now()
        val format = SimpleDateFormat("dd-MM-yyyy HH:mm")
        val formatter = DateTimeFormatter.ofPattern("dd-MM-yyyy HH:mm")
        val formattedDateTime = currentDateTime.format(formatter)
        val dateNow = format.parse(formattedDateTime)
        val appointmentDateTime = "$date ${time?.substring(0, 5)}"
        val dateAppointment = format.parse(appointmentDateTime)
        return listOf(dateNow, dateAppointment)
    }

    override fun getItemCount() = appointmentList.size

    class DoctorAppointmentViewHolder(itemView: View) : RecyclerView.ViewHolder(itemView) {
        val name: TextView = itemView.findViewById(R.id.nameDisplay)
        val disease: TextView = itemView.findViewById(R.id.diseaseDisplay)
        val button: ImageView = itemView.findViewById(R.id.downloadPrescription)
        val rate: ImageView = itemView.findViewById(R.id.rateUser)
    }

    @SuppressLint("NotifyDataSetChanged")
    fun setData(appointmentList: ArrayList<DoctorAppointment>) {
        this.appointmentList.clear()
        this.appointmentList = appointmentList
        notifyDataSetChanged()
    }
}
