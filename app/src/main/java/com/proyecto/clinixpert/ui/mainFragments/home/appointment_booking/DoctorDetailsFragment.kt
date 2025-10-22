package com.proyecto.clinixpert.ui.mainFragments.home.appointment_booking

import android.os.Bundle
import androidx.fragment.app.Fragment
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.fragment.app.viewModels
import androidx.navigation.fragment.findNavController
import androidx.navigation.fragment.navArgs
import com.proyecto.clinixpert.base.ViewModelFactory
import com.proyecto.clinixpert.databinding.FragmentDoctorDetailsBinding
import com.proyecto.clinixpert.model.User
import com.proyecto.clinixpert.utils.Logger
import com.proyecto.clinixpert.utils.Utils

class DoctorDetailsFragment : Fragment() {

    private var _binding: FragmentDoctorDetailsBinding? = null
    private val detailsViewModel by viewModels<DoctorDetailsViewModel> { ViewModelFactory() }
    private val binding get() = _binding!!
    private val args: DoctorDetailsFragmentArgs by navArgs()
    private var doctor: User = User()

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        // Infla el diseño del fragmento de detalles del doctor
        _binding = FragmentDoctorDetailsBinding.inflate(inflater, container, false)

        initDoctor()
        initViews()
        return binding.root
    }

    // Inicializa los datos del doctor enviados desde el fragmento anterior
    private fun initDoctor() {
        val doctorDetails = args.doctorDetails
        detailsViewModel.initDoctor(doctorDetails)
    }

    // Configura las vistas con la información del doctor
    private fun initViews() {
        binding.run {
            // Mostrar nombre y especialidad del doctor
            doctorName.text = detailsViewModel.getDoctor().Name
            doctorSpecialization.text = detailsViewModel.getDoctor().Specialist

            Logger.debugLog("Dirección del doctor: ${detailsViewModel.getDoctor().Address}")

            // Mostrar dirección si no es nula
            detailsViewModel.getDoctor().let {
                if (it.Address != "null")
                    doctorAddress.text = it.Address.toString()
            }

            // Botón para volver atrás
            back.setOnClickListener {
                findNavController().popBackStack()
            }

            // Botón para agendar una cita con el doctor
            bookAppointment.setOnClickListener {
                val action =
                    DoctorDetailsFragmentDirections.actionDoctorDetailsFragmentToAppointmentBookingFragment(
                        detailsViewModel.getDoctor()
                    )
                findNavController().navigate(action)
            }

            // Botón para enviar correo al doctor
            emailId.setOnClickListener {
                Utils.sendEmailToGmail(
                    activity = requireActivity(),
                    subject = "Consulta médica - CliniXpert",
                    body = "Estimado Dr. ${detailsViewModel.getDoctor().Name}, me gustaría agendar una cita.",
                    email = detailsViewModel.getDoctor().Email
                )
            }

            // Botón para realizar llamada al doctor
            phoneCall.setOnClickListener {
                Utils.makePhoneCall(
                    activity = requireActivity(),
                    phone = detailsViewModel.getDoctor().Phone
                )
            }
        }
        Logger.debugLog("Información completa del doctor: ${detailsViewModel.getDoctor()}")
    }
}
