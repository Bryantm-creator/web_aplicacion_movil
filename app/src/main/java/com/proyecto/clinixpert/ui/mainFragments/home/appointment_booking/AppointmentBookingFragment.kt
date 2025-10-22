package com.proyecto.clinixpert.ui.mainFragments.home.appointment_booking

import android.content.Context
import android.content.SharedPreferences
import android.os.Bundle
import androidx.fragment.app.Fragment
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ArrayAdapter
import androidx.core.widget.addTextChangedListener
import androidx.fragment.app.viewModels
import androidx.navigation.fragment.findNavController
import androidx.navigation.fragment.navArgs
import com.proyecto.clinixpert.R
import com.proyecto.clinixpert.base.ViewModelFactory
import com.proyecto.clinixpert.databinding.FragmentAppointmentBookingBinding
import com.proyecto.clinixpert.model.Summary
import com.proyecto.clinixpert.utils.Constants
import com.proyecto.clinixpert.utils.Utils
import com.google.android.material.datepicker.CalendarConstraints
import com.google.android.material.datepicker.DateValidatorPointForward
import com.google.android.material.datepicker.MaterialDatePicker
import com.ncorti.slidetoact.SlideToActView
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import android.widget.Toast
import java.util.Locale

class AppointmentBookingFragment : Fragment() {

    private var _binding: FragmentAppointmentBookingBinding? = null
    private val binding get() = _binding!!
    private val args: AppointmentBookingFragmentArgs by navArgs()
    private lateinit var sharedPreference: SharedPreferences
    private lateinit var diseasesList: HashMap<String, ArrayList<String>>

    private val appointmentViewModel by viewModels<AppointmentBookingViewModel> { ViewModelFactory() }

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentAppointmentBookingBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        initView()
        setupObservers()
        setupListeners()
    }

    private fun initView() {
        sharedPreference = requireContext().getSharedPreferences(Constants.UserData, Context.MODE_PRIVATE)
        appointmentViewModel.initializeSpecializationWithDiseasesLists()
        appointmentViewModel.setDiseaseValues(Utils.setDiseaseValues(requireContext()))
    }

    private fun setupObservers() {
        appointmentViewModel.run {
            getDataFromSharedPref(sharedPreference)
            fireStatusMutableLiveData.observe(
                viewLifecycleOwner
            ) { status ->
                if (status) {
                    navigateToBookingSummary(navigateToBookingSummary.value!!)
                }
            }
            appointmentEnableButtonSlider.observe(viewLifecycleOwner) { status ->
                binding.btnFinalbook.visibility = if (status) View.VISIBLE else View.GONE
            }
        }
    }

    private fun setupListeners() {
        binding.run {
            selectDate.setOnClickListener {
                handleDatePicker()
            }

            // 🔹 Protección contra valores nulos
            diseasesList = Utils.initializeSpecializationWithDiseasesLists()
            val doctorSpecialty = args.doctorDetails.Specialist
            val items = diseasesList[doctorSpecialty] ?: emptyList()

            if (items.isEmpty()) {
                Toast.makeText(requireContext(), "No hay enfermedades registradas para esta especialidad.", Toast.LENGTH_SHORT).show()
            } else {
                val adapter = ArrayAdapter(requireContext(), R.layout.list_items, items)
                diseaseDropdown.setAdapter(adapter)
            }

            diseaseDropdown.addTextChangedListener {
                appointmentViewModel.setAppointmentDisease(it.toString())
            }

            val situationItems = listOf("Dolor fuerte", "Dolor leve", "Nada de dolor")
            val situationAdapter = ArrayAdapter(requireContext(), R.layout.list_items, situationItems)
            situationDropdown.setAdapter(situationAdapter)
            situationDropdown.addTextChangedListener {
                appointmentViewModel.setAppointmentCondition(it.toString())
            }

            val timeItems = listOf(
                "9:00 a.m. - 11:00 a.m.", "11:00 a.m. - 1:00 p.m.",
                "5:00 p.m. - 7:00 p.m.", "7:00 p.m. - 10:00 p.m."
            )
            val timeAdapter = ArrayAdapter(requireContext(), R.layout.list_items, timeItems)
            timeDropdown.setAdapter(timeAdapter)
            timeDropdown.addTextChangedListener {
                appointmentViewModel.setAppointmentTime(it.toString())
            }

            btnFinalbook.onSlideCompleteListener =
                object : SlideToActView.OnSlideCompleteListener {
                    override fun onSlideComplete(view: SlideToActView) {
                        val doctorType = args.doctorDetails.Specialist

                        appointmentViewModel.bookAppointment(
                            doctorType,
                            args.doctorDetails.UID ?: "",
                            args.doctorDetails.Name ?: "",
                            args.doctorDetails.Email ?: "",
                            args.doctorDetails.Phone ?: "",
                            Utils.setConditionValue(requireContext())
                        )
                    }
                }
        }
    }

    private fun handleDatePicker() {
        val datePicker = MaterialDatePicker.Builder.datePicker().apply {
            val constraintsBuilder = CalendarConstraints.Builder()
            constraintsBuilder.setValidator(DateValidatorPointForward.now())
            setCalendarConstraints(constraintsBuilder.build())

            val calendar = Calendar.getInstance()
            setSelection(calendar.timeInMillis)
        }.build()

        datePicker.show(requireActivity().supportFragmentManager, "DatePicker")

        datePicker.addOnPositiveButtonClickListener {
            val dateFormatter = SimpleDateFormat("dd-MM-yyyy", Locale.getDefault())
            val date = dateFormatter.format(Date(it))
            binding.selectDate.setText(date)
            appointmentViewModel.setAppointmentDate(date)

            Toast.makeText(requireContext(), "Fecha seleccionada: $date", Toast.LENGTH_SHORT).show()
        }
    }

    private fun navigateToBookingSummary(summary: Summary) {
        val action =
            AppointmentBookingFragmentDirections.actionAppointmentBookingFragmentToBookingSummaryFragment(
                summary
            )
        findNavController().navigate(action)
    }
}
