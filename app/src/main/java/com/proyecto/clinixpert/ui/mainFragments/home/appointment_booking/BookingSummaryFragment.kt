package com.proyecto.clinixpert.ui.mainFragments.home.appointment_booking

import android.annotation.SuppressLint
import android.os.Bundle
import androidx.fragment.app.Fragment
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.navigation.fragment.findNavController
import androidx.navigation.fragment.navArgs
import com.proyecto.clinixpert.databinding.FragmentBookingSummaryBinding

class BookingSummaryFragment : Fragment() {

    private lateinit var _binding: FragmentBookingSummaryBinding
    private val binding get() = _binding
    private val args: BookingSummaryFragmentArgs by navArgs()

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentBookingSummaryBinding.inflate(inflater, container, false)

        initView()

        return binding.root
    }

    @SuppressLint("SetTextI18n")
    private fun initView() {
        binding.apply {
            summaryDoctorName.text = "👨‍⚕️ Nombre del doctor: ${args.summary.doctorName}"
            summaryDoctorSpeciality.text = "💼 Especialidad: ${args.summary.doctorSpeciality}"
            summaryDate.text = "📅 Fecha de la cita: ${args.summary.appointmentDate}"
            summaryTime.text = "⏰ Hora de la cita: ${args.summary.appointmentTime}"

            // Botón para volver al inicio
            btnHome.setOnClickListener {
                findNavController().popBackStack()
            }
        }
    }
}
