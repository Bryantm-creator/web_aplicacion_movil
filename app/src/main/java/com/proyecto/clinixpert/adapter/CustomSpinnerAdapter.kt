package com.proyecto.clinixpert.adapter

import android.annotation.SuppressLint
import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import com.proyecto.clinixpert.databinding.LayoutSpinnerItemBinding

// Adaptador personalizado para mostrar una lista en un RecyclerView tipo Spinner
class CustomSpinnerAdapter(
    private val onClickListener: (item: String) -> Unit // Acción al seleccionar un ítem
) : RecyclerView.Adapter<CustomSpinnerAdapter.CustomSpinnerViewHolder>() {

    private val items = mutableListOf<String>() // Lista de elementos del Spinner

    class CustomSpinnerViewHolder(val binding: LayoutSpinnerItemBinding) :
        RecyclerView.ViewHolder(binding.root)

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): CustomSpinnerViewHolder {
        // Infla el layout de cada elemento del Spinner
        return CustomSpinnerViewHolder(
            LayoutSpinnerItemBinding.inflate(
                LayoutInflater.from(parent.context),
                parent, false
            )
        )
    }

    override fun onBindViewHolder(holder: CustomSpinnerViewHolder, position: Int) {
        val item = items[position]
        // Asigna el texto y la acción al hacer clic
        holder.binding.apply {
            spinnerRecyclerViewItem.text = item
            root.setOnClickListener { onClickListener(item) }
        }
    }

    override fun getItemCount(): Int = items.size // Total de elementos

    // Actualiza los elementos del Spinner
    @SuppressLint("NotifyDataSetChanged")
    fun setItem(list: List<String>) {
        items.clear()
        items.addAll(list)
        notifyDataSetChanged()
    }
}
