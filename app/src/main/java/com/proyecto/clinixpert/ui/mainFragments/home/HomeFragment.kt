package com.proyecto.clinixpert.ui.mainFragments.home

import android.app.AlertDialog
import android.content.Context
import android.content.SharedPreferences
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Toast
import androidx.core.widget.addTextChangedListener
import androidx.fragment.app.Fragment
import androidx.fragment.app.viewModels
import androidx.navigation.fragment.findNavController
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.proyecto.clinixpert.R
import com.proyecto.clinixpert.adapter.DoctorListAdapter
import com.proyecto.clinixpert.base.ViewModelFactory
import com.proyecto.clinixpert.databinding.FragmentHomeBinding
import com.proyecto.clinixpert.databinding.RatingDisputeLayoutBinding
import com.proyecto.clinixpert.model.Doctor
import com.proyecto.clinixpert.model.User
import com.proyecto.clinixpert.utils.Constants
import com.proyecto.clinixpert.utils.DialogUtil.createBottomSheet
import com.proyecto.clinixpert.utils.DialogUtil.setBottomSheet
import com.proyecto.clinixpert.utils.Logger
import com.proyecto.clinixpert.utils.Utils
import com.proyecto.clinixpert.utils.Utils.containsLetters
import com.proyecto.clinixpert.utils.Utils.toStringWithoutSpaces
import com.google.android.material.chip.Chip
import com.google.firebase.database.DatabaseReference
import com.google.firebase.database.FirebaseDatabase

class HomeFragment : Fragment() {

    private var _binding: FragmentHomeBinding? = null
    private val homeViewModel by viewModels<HomeViewModel> { ViewModelFactory() }
    private val binding get() = _binding!!
    private lateinit var db: DatabaseReference
    private lateinit var recyclerView: RecyclerView
    private lateinit var doctorListAdapter: DoctorListAdapter
    private lateinit var sharedPreference: SharedPreferences

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?
    ): View {
        _binding = FragmentHomeBinding.inflate(inflater, container, false)

        initViews()
        initObservers()

        return binding.root
    }

    private fun initViews() {
        db = FirebaseDatabase.getInstance().reference
        sharedPreference = requireActivity().getSharedPreferences("UserData", Context.MODE_PRIVATE)

        // 🔹 Búsqueda de doctores
        binding.doctorData.addTextChangedListener {
            homeViewModel.searchDoctor(it.toString())
        }

        handleChipFilter()
        homeViewModel.getDataFromSharedPreference(sharedPreference)

        // 🔹 Configurar lista de doctores
        doctorListAdapter = DoctorListAdapter {
            val rating = homeViewModel.totalRating.value!!
            binding.doctorData.setText("")
            onDoctorCardClick(it, rating)
        }

        recyclerView = binding.doctorList
        recyclerView.layoutManager = LinearLayoutManager(requireContext())
        recyclerView.adapter = doctorListAdapter
    }

    private fun onDoctorCardClick(doctor: User, rating: Float) {
        if (homeViewModel.user.value?.Prescription.isNullOrEmpty().not()) {
            if (rating < Constants.ratingThreshold) {
                showAlertDialog()
                return
            }
            val action = HomeFragmentDirections.actionHomeToDoctorDetailsFragment(doctor)
            findNavController().navigate(action)
        } else {
            Toast.makeText(
                requireActivity(),
                "Por favor, sube tu receta médica en la pestaña de configuración 🩺",
                Toast.LENGTH_SHORT
            ).show()
        }
    }

    private fun initObservers() {
        homeViewModel.run {
            getDoctorList()
            searchedDoctor.observe(viewLifecycleOwner) {
                handleDoctorSearch(it)
            }
            user.observe(viewLifecycleOwner) {
                Logger.debugLog("Datos del usuario: $it")
                binding.nameDisplay.text =
                    if (it.isDoctor == Doctor.IS_DOCTOR.toItemString()) "Dr. ${it.Name}" else it.Name
                getTotalRating()
            }
            doctorList.observe(viewLifecycleOwner) {
                if (it.isNotEmpty()) {
                    Logger.debugLog("Lista de doctores: $it")
                    doctorListAdapter.addItems(it)
                }
            }
        }
    }

    private fun handleChipFilter() {

        val listOfDoctorSpecialists = mutableListOf<String>()
        resources.getStringArray(R.array.all_specialists).forEach {
            listOfDoctorSpecialists.add(it)
        }

        // 🔹 Crear chips de filtros dinámicamente según la lista de especialidades
        for ((count, filter) in listOfDoctorSpecialists.withIndex()) {
            val newChip = Chip(requireContext(), null, R.attr.FilterChips)
            newChip.text = filter
            newChip.id = count
            binding.chipGroup.addView(newChip)
        }

        binding.chipGroup.check(0)

        binding.chipGroup.setOnCheckedStateChangeListener { group, checkedId ->

            if (checkedId.isNotEmpty()) {
                val chip: Chip? = group.findViewById(checkedId[0])
                val selectedSpecialist = chip?.text.toString()

                if (selectedSpecialist.isNotEmpty()) {
                    if (selectedSpecialist == "Todos" || selectedSpecialist == "All") {
                        doctorListAdapter.addItems(homeViewModel.doctorList.value!!)
                    } else {
                        val searchedList = homeViewModel.doctorList.value!!.filter {
                            it.Specialist!!.trim().lowercase().toStringWithoutSpaces()
                                .contains(
                                    selectedSpecialist.lowercase().trim().toStringWithoutSpaces(),
                                    true
                                )
                        }
                        doctorListAdapter.addItems(searchedList)
                    }
                } else {
                    doctorListAdapter.addItems(homeViewModel.doctorList.value!!)
                }
            }
        }
    }

    private fun handleDoctorSearch(searchedData: String) {
        if (searchedData.isNotEmpty()) {
            val searchedList = homeViewModel.doctorList.value!!.filter {
                containsLetters(it.Name!!, searchedData)
                        || containsLetters(it.Email!!, searchedData)
                        || containsLetters(it.Phone!!, searchedData)
            }
            doctorListAdapter.addItems(searchedList)
        } else {
            doctorListAdapter.addItems(homeViewModel.doctorList.value!!)
        }
    }

    private fun showAlertDialog() {
        val builder = AlertDialog.Builder(requireContext())
        builder.setTitle("No puedes reservar una cita ❌")
        builder.setMessage("Debes tener una calificación de 3 o más para poder reservar una cita con un doctor.")

        builder.setPositiveButton("Presentar una apelación") { dialog, _ ->
            showBottomSheetForDispute()
            dialog.dismiss()
        }

        builder.setNegativeButton("Cancelar") { dialog, _ ->
            dialog.dismiss()
        }

        val dialog: AlertDialog = builder.create()
        dialog.show()
    }

    private fun showBottomSheetForDispute() {
        val dialog = RatingDisputeLayoutBinding.inflate(layoutInflater)
        val bottomSheet = requireContext().createBottomSheet()
        dialog.apply {
            this.apply {
                btnSubmitDispute.setOnClickListener {
                    Logger.debugLog("Botón de apelación presionado")
                    val subject = disputeSubject.text.toString().trim()
                    val reason = disputeReason.text.toString().trim()

                    if (subject.isEmpty() || reason.isEmpty()) {
                        Toast.makeText(
                            requireContext(),
                            "Por favor, completa todos los campos antes de enviar 📋",
                            Toast.LENGTH_SHORT
                        ).show()
                        return@setOnClickListener
                    }

                    Utils.sendEmailToGmail(
                        requireActivity(),
                        subject,
                        reason,
                        Constants.supportEmail
                    )
                    bottomSheet.dismiss()
                }
            }
        }
        dialog.root.setBottomSheet(bottomSheet)
    }
}
