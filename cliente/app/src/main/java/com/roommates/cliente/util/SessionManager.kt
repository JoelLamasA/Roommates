package com.roommates.cliente.util

import android.content.Context
import com.roommates.cliente.model.Usuario


class SessionManager(context: Context) {

    private val prefs = context.getSharedPreferences("roommates_session", Context.MODE_PRIVATE)

    fun guardarUsuario(usuario: Usuario) {
        prefs.edit().apply {
            putLong("id", usuario.id)
            putString("nombreUsuario", usuario.nombreUsuario)
            putString("rol", usuario.rol)

            if (usuario.idHogar != null) {
                putLong("idHogar", usuario.idHogar)
                putString("nombreHogar", usuario.nombreHogar)
            }
            else {
                remove("idHogar")
                remove("nombreHogar")
            }
            apply()
        }

    }

    fun obtenerIdUsuario(): Long = prefs.getLong("id", -1L)

    fun obtenerNombreUsuario(): String? = prefs.getString("nombreUsuario", null)

    fun obtenerRol(): String? = prefs.getString("rol", null)

    fun obtenerIdHogar(): Long? {
        val id = prefs.getLong("idHogar", -1L)
        return if (id == -1L) null else id
    }

    fun obtenerNombreHogar(): String? = prefs.getString("nombreHogar", null)

    fun sesionActiva(): Boolean = obtenerIdUsuario() != -1L

    fun cerrarSesion() {
        prefs.edit().clear().apply()
    }
}