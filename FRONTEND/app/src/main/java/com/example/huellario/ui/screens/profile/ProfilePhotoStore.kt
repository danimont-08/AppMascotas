package com.example.huellario.ui.screens.profile

import android.content.Context
import android.graphics.Bitmap
import android.net.Uri
import com.example.huellario.ui.theme.ThemeSettings
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.io.File
import java.io.FileOutputStream

/**
 * Guarda la foto de perfil del propietario dentro de la app (el backend aún no tiene
 * endpoint para esto). Se copia la imagen elegida para que no dependa del permiso
 * temporal de la galería o de archivos.
 */
object ProfilePhotoStore {

    private fun newFile(context: Context): File {
        val dir = File(context.filesDir, "perfil").apply { mkdirs() }
        // Nombre nuevo en cada cambio para que Coil no muestre la foto anterior en caché
        return File(dir, "foto_${System.currentTimeMillis()}.jpg")
    }

    private fun replace(newPath: String?) {
        ThemeSettings.profilePhotoPath?.let { old -> if (old != newPath) File(old).delete() }
        ThemeSettings.updateProfilePhoto(newPath)
    }

    /** Copia una imagen de la galería o de archivos. Devuelve false si no se pudo leer. */
    suspend fun saveFromUri(context: Context, uri: Uri): Boolean = withContext(Dispatchers.IO) {
        runCatching {
            val file = newFile(context)
            context.contentResolver.openInputStream(uri)?.use { input ->
                FileOutputStream(file).use { output -> input.copyTo(output) }
            } ?: return@runCatching false
            withContext(Dispatchers.Main) { replace(file.absolutePath) }
            true
        }.getOrDefault(false)
    }

    /** Guarda la foto tomada con la cámara. */
    suspend fun saveFromBitmap(context: Context, bitmap: Bitmap): Boolean = withContext(Dispatchers.IO) {
        runCatching {
            val file = newFile(context)
            FileOutputStream(file).use { bitmap.compress(Bitmap.CompressFormat.JPEG, 92, it) }
            withContext(Dispatchers.Main) { replace(file.absolutePath) }
            true
        }.getOrDefault(false)
    }

    /** Quita la foto: se vuelve a usar la ilustración. */
    fun clear() = replace(null)
}
