package com.proyecto.clinixpert.ui.mainFragments.settings.prescription

import android.app.ProgressDialog
import android.content.Context
import android.content.Intent
import android.content.SharedPreferences
import android.net.Uri
import android.os.Bundle
import android.view.View
import android.widget.Toast
import androidx.activity.result.ActivityResultLauncher
import androidx.activity.result.contract.ActivityResultContracts
import androidx.appcompat.app.AppCompatActivity
import com.google.firebase.database.FirebaseDatabase
import com.proyecto.clinixpert.databinding.ActivityAddPrescriptionBinding
import java.io.InputStream
import android.util.Base64

class AddPrescriptionActivity : AppCompatActivity() {

    private lateinit var binding: ActivityAddPrescriptionBinding
    private var fileUri: Uri? = null
    private lateinit var sharedPreference: SharedPreferences
    private lateinit var pdfPickerLauncher: ActivityResultLauncher<Intent>

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityAddPrescriptionBinding.inflate(layoutInflater)
        setContentView(binding.root)

        // Guardamos los datos del usuario actual
        sharedPreference = baseContext.getSharedPreferences("UserData", Context.MODE_PRIVATE)

        // Referencia al Realtime Database
        val databaseReference = FirebaseDatabase.getInstance().reference

        // 🧩 Sistema moderno para abrir archivos (sin permisos peligrosos)
        pdfPickerLauncher = registerForActivityResult(
            ActivityResultContracts.StartActivityForResult()
        ) { result ->
            if (result.resultCode == RESULT_OK && result.data != null) {
                fileUri = result.data!!.data
                binding.filelogo.visibility = View.VISIBLE
                binding.cancelfile.visibility = View.VISIBLE
                binding.imagebrowse.visibility = View.INVISIBLE
            }
        }

        // ❌ Botón "Cancelar"
        binding.cancelfile.setOnClickListener {
            binding.filetitle.text.clear()
            binding.filelogo.visibility = View.INVISIBLE
            binding.cancelfile.visibility = View.INVISIBLE
            binding.imagebrowse.visibility = View.VISIBLE
            fileUri = null
        }

        // 📂 Botón "Seleccionar receta"
        binding.imagebrowse.setOnClickListener {
            try {
                val intent = Intent(Intent.ACTION_GET_CONTENT).apply {
                    type = "application/pdf"
                    addCategory(Intent.CATEGORY_OPENABLE)
                }
                pdfPickerLauncher.launch(Intent.createChooser(intent, "Seleccionar archivo PDF"))
            } catch (e: Exception) {
                Toast.makeText(this, "No se pudo abrir el explorador.", Toast.LENGTH_SHORT).show()
            }
        }

        // ☁️ Botón "Subir receta"
        binding.imageupload.setOnClickListener {
            if (fileUri == null) {
                Toast.makeText(this, "Primero selecciona un archivo.", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }
            if (binding.filetitle.text.toString().isEmpty()) {
                Toast.makeText(this, "Escribe un título.", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }

            val pd = ProgressDialog(this)
            pd.setTitle("Subiendo archivo...")
            pd.show()

            try {
                // Abrimos el PDF y lo convertimos en texto Base64 (funciona sin Storage)
                val inputStream: InputStream? = contentResolver.openInputStream(fileUri!!)
                val bytes = inputStream?.readBytes()
                val base64String = Base64.encodeToString(bytes, Base64.DEFAULT)

                val userId = sharedPreference.getString("uid", "").toString()
                val title = binding.filetitle.text.toString().trim()

                val data = HashMap<String, String>()
                data["title"] = title
                data["pdfBase64"] = base64String

                // Guardamos el PDF codificado directamente en la base de datos
                databaseReference.child("Users").child(userId).child("Prescription")
                    .setValue(data)
                    .addOnSuccessListener {
                        pd.dismiss()
                        Toast.makeText(
                            this,
                            "Receta guardada correctamente ✅",
                            Toast.LENGTH_SHORT
                        ).show()
                        binding.filelogo.visibility = View.INVISIBLE
                        binding.cancelfile.visibility = View.INVISIBLE
                        binding.imagebrowse.visibility = View.VISIBLE
                        binding.filetitle.setText("")
                        fileUri = null
                    }
                    .addOnFailureListener {
                        pd.dismiss()
                        Toast.makeText(this, "Error al guardar receta ❌", Toast.LENGTH_SHORT).show()
                    }
            } catch (e: Exception) {
                pd.dismiss()
                Toast.makeText(this, "Error: ${e.message}", Toast.LENGTH_LONG).show()
            }
        }
    }
}
