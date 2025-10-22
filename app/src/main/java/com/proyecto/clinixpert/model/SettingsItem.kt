package com.proyecto.clinixpert.model

// Representa un ítem dentro del menú de Configuración
data class SettingsItem(
    val itemID: Int,        // ID del ítem
    val drawableInt: Int,   // Ícono que se muestra
    val itemName: String    // Nombre del ítem en el menú
)

// Define los distintos estados o acciones posibles del menú de Configuración
enum class SettingsState {
    TO_EDIT_PROFILE,        // Ir a editar perfil
    TO_UPLOAD_PRESCRIPTION, // Subir receta médica
    TO_ABOUT_US,            // Acerca de nosotros
    TO_FEEDBACK,            // Enviar comentarios
    TO_NEED_HELP,
    TO_LOGOUT;
    companion object {
        // Devuelve un número según la opción seleccionada
        fun getSettingsState(state: SettingsState): Int {
            return when (state) {
                TO_EDIT_PROFILE -> 0
                TO_UPLOAD_PRESCRIPTION -> 1
                TO_ABOUT_US -> 2
                TO_FEEDBACK -> 3
                TO_NEED_HELP -> 4
                TO_LOGOUT -> 5
            }
        }
    }
}
