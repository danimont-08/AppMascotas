package com.example.huellario.ui.screens.pets

import android.content.Context
import android.graphics.Bitmap
import android.graphics.ImageDecoder
import android.net.Uri
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.huellario.data.model.ApiResult
import com.example.huellario.data.model.PetRequest
import com.example.huellario.data.repository.PetRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.io.File
import java.io.FileOutputStream

/**
 * ViewModel encargado del formulario de creación y edición de mascotas.
 */
class PetFormViewModel(
    private val petRepository: PetRepository = PetRepository()
) : ViewModel() {

    private val _uiState = MutableStateFlow(PetFormUiState())
    val uiState: StateFlow<PetFormUiState> = _uiState.asStateFlow()

    fun loadPetForEditing(petId: Int) {
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true, errorMessage = null) }

            when (val result = petRepository.getPetById(petId)) {
                is ApiResult.Success -> {
                    val pet = result.data
                    val (baseSpecies, custom) = parseSpecies(pet.species)
                    _uiState.update {
                        it.copy(
                            petId = pet.id,
                            name = pet.name,
                            species = baseSpecies,
                            specificSpecies = custom,
                            breed = pet.breed ?: "",
                            birthDate = pet.birthDate?.take(10) ?: "",
                            weightKg = pet.weightKg?.toDoubleOrNull()?.let { w -> if (w % 1.0 == 0.0) w.toInt().toString() else w.toString() } ?: "",
                            existingPhotoUrl = pet.photoUrl,
                            isLoading = false
                        )
                    }
                }
                is ApiResult.Error -> {
                    _uiState.update { it.copy(isLoading = false, errorMessage = result.message) }
                }
                is ApiResult.Loading -> {
                    _uiState.update { it.copy(isLoading = true) }
                }
            }
        }
    }

    private fun parseSpecies(speciesRaw: String): Pair<String, String> {
        val upper = speciesRaw.uppercase()
        return when {
            upper == "PERRO" || upper == "GATO" || upper == "AVE" || upper == "HAMSTER" || upper == "PEZ" -> Pair(upper, "")
            upper.startsWith("AVE:") -> Pair("AVE", speciesRaw.substringAfter("AVE:").trim())
            upper.startsWith("OTRO:") -> Pair("OTRO", speciesRaw.substringAfter("OTRO:").trim())
            else -> Pair("OTRO", speciesRaw)
        }
    }

    fun onNameChanged(name: String) {
        _uiState.update { it.copy(name = name, nameError = null, errorMessage = null) }
    }

    fun onSpeciesChanged(species: String) {
        _uiState.update { it.copy(species = species, specificSpecies = "") }
    }

    fun onSpecificSpeciesChanged(specific: String) {
        _uiState.update { it.copy(specificSpecies = specific) }
    }

    fun onBreedChanged(breed: String) {
        _uiState.update { it.copy(breed = breed) }
    }

    fun onBirthDateChanged(birthDate: String) {
        _uiState.update { it.copy(birthDate = birthDate) }
    }

    fun onPhotoSelected(uri: Uri?) {
        _uiState.update { it.copy(photoUri = uri) }
    }

    fun onWeightChanged(weight: String) {
        // Solo números y un separador decimal (punto o coma)
        val clean = weight.filter { it.isDigit() || it == '.' || it == ',' }.take(6)
        _uiState.update { it.copy(weightKg = clean, weightError = null) }
    }

    fun savePet(context: Context, onSuccess: () -> Unit) {
        val currentState = _uiState.value
        val name = currentState.name.trim()

        if (name.isEmpty()) {
            _uiState.update { it.copy(nameError = "El nombre de la mascota es obligatorio") }
            return
        }

        val finalSpecies = when (currentState.species) {
            "AVE" -> if (currentState.specificSpecies.isNotBlank()) "Ave: ${currentState.specificSpecies.trim()}" else "AVE"
            "OTRO" -> if (currentState.specificSpecies.isNotBlank()) "Otro: ${currentState.specificSpecies.trim()}" else "OTRO"
            else -> currentState.species
        }

        // "" significa "sin fecha" / "sin peso": así también se pueden borrar al editar
        val formattedBirthDate = currentState.birthDate.trim().replace(" ", "-").replace("/", "-")

        val weightText = currentState.weightKg.trim().replace(',', '.')
        val weight = weightText.toDoubleOrNull()
        if (weightText.isNotEmpty() && (weight == null || weight <= 0.0 || weight > 300.0)) {
            _uiState.update { it.copy(weightError = "Escribe un peso válido en kg (ej. 4.5)") }
            return
        }

        val petRequest = PetRequest(
            name = name,
            species = finalSpecies,
            breed = currentState.breed.trim().ifEmpty { null },
            birthDate = formattedBirthDate,
            weightKg = weightText
        )

        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true, errorMessage = null) }

            val result = if (currentState.petId != null) {
                petRepository.updatePet(currentState.petId, petRequest)
            } else {
                petRepository.createPet(petRequest)
            }

            when (result) {
                is ApiResult.Success -> {
                    val savedPet = result.data
                    if (currentState.photoUri != null) {
                        // Se convierte siempre a un JPEG liviano: el backend solo acepta JPEG/PNG/WebP de hasta 5 MB,
                        // y las fotos del celular pueden ser HEIC o pesar mucho más.
                        val imageFile = withContext(Dispatchers.IO) { compressPhoto(context, currentState.photoUri) }
                        val uploadError = when {
                            imageFile == null -> "No se pudo leer la foto seleccionada"
                            else -> (petRepository.uploadPetPhoto(savedPet.id, imageFile, "image/jpeg") as? ApiResult.Error)?.message
                        }
                        imageFile?.delete()
                        if (uploadError != null) {
                            // La mascota ya quedó guardada; si se vuelve a guardar, se edita en lugar de duplicarla
                            _uiState.update {
                                it.copy(
                                    isLoading = false,
                                    petId = savedPet.id,
                                    errorMessage = "La mascota se guardó, pero la foto no: $uploadError"
                                )
                            }
                            return@launch
                        }
                    }
                    _uiState.update { it.copy(isLoading = false, isSuccess = true) }
                    onSuccess()
                }
                is ApiResult.Error -> {
                    _uiState.update { it.copy(isLoading = false, errorMessage = result.message) }
                }
                is ApiResult.Loading -> {
                    _uiState.update { it.copy(isLoading = true) }
                }
            }
        }
    }

    /**
     * Lee la foto elegida (JPEG, PNG, WebP, HEIC...), la reduce a máximo [MaxPhotoSide] px por lado
     * y la guarda como JPEG en caché. Devuelve null si no se pudo leer.
     */
    private fun compressPhoto(context: Context, uri: Uri): File? = try {
        val source = ImageDecoder.createSource(context.contentResolver, uri)
        val bitmap = ImageDecoder.decodeBitmap(source) { decoder, info, _ ->
            decoder.allocator = ImageDecoder.ALLOCATOR_SOFTWARE
            val largest = maxOf(info.size.width, info.size.height)
            if (largest > MaxPhotoSide) {
                val scale = MaxPhotoSide.toFloat() / largest
                decoder.setTargetSize(
                    (info.size.width * scale).toInt().coerceAtLeast(1),
                    (info.size.height * scale).toInt().coerceAtLeast(1)
                )
            }
        }
        val file = File(context.cacheBufferDir(), "mascota_${System.currentTimeMillis()}.jpg")
        FileOutputStream(file).use { out -> bitmap.compress(Bitmap.CompressFormat.JPEG, 85, out) }
        bitmap.recycle()
        file
    } catch (e: Exception) {
        null
    }

    private fun Context.cacheBufferDir(): File {
        val dir = File(cacheDir, "pet_images")
        if (!dir.exists()) dir.mkdirs()
        return dir
    }

    private companion object {
        const val MaxPhotoSide = 1600
    }
}
