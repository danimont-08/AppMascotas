package com.example.huellario.ui.screens.profile

import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.ChevronLeft
import androidx.compose.material.icons.rounded.Delete
import androidx.compose.material.icons.rounded.Folder
import androidx.compose.material.icons.rounded.PhotoCamera
import androidx.compose.material.icons.rounded.PhotoLibrary
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.huellario.data.model.UserDto
import com.example.huellario.ui.components.AccentButton
import com.example.huellario.ui.components.CtaButton
import com.example.huellario.ui.components.FillScrollColumn
import com.example.huellario.ui.components.HCard
import com.example.huellario.ui.components.HErrorBox
import com.example.huellario.ui.components.HField
import com.example.huellario.ui.components.HIconButton
import com.example.huellario.ui.components.HTitle
import com.example.huellario.ui.components.HTopBar
import com.example.huellario.ui.components.OutlineButton
import com.example.huellario.ui.components.OwnerAvatar
import com.example.huellario.ui.components.pets.PetIllustration
import com.example.huellario.ui.components.pets.PetSpecies
import com.example.huellario.ui.theme.Fredoka
import com.example.huellario.ui.theme.Huellario
import com.example.huellario.ui.theme.Nunito
import com.example.huellario.ui.theme.ThemeSettings
import kotlinx.coroutines.launch

/**
 * Mi perfil: foto (o gatito) con botón de cámara para cambiarla desde la galería,
 * archivos o la cámara; nombre y correo editables; resumen de mascotas y rutinas.
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ProfileScreen(
    user: UserDto?,
    onProfileUpdated: (UserDto) -> Unit,
    onNavigateBack: () -> Unit,
    viewModel: ProfileViewModel = viewModel()
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val colors = Huellario.colors
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    var showPhotoSheet by remember { mutableStateOf(false) }
    var editing by rememberSaveable { mutableStateOf(false) }

    LaunchedEffect(user) {
        viewModel.initUserData(user)
        viewModel.loadStats()
    }

    fun onSaved(ok: Boolean) {
        if (!ok) viewModel.showMessage("No se pudo guardar la foto. Intenta con otra imagen.")
    }

    val galleryLauncher = rememberLauncherForActivityResult(ActivityResultContracts.PickVisualMedia()) { uri ->
        if (uri != null) scope.launch { onSaved(ProfilePhotoStore.saveFromUri(context, uri)) }
    }
    val filesLauncher = rememberLauncherForActivityResult(ActivityResultContracts.OpenDocument()) { uri ->
        if (uri != null) scope.launch { onSaved(ProfilePhotoStore.saveFromUri(context, uri)) }
    }
    val cameraLauncher = rememberLauncherForActivityResult(ActivityResultContracts.TakePicturePreview()) { bitmap ->
        if (bitmap != null) scope.launch { onSaved(ProfilePhotoStore.saveFromBitmap(context, bitmap)) }
    }

    Box(modifier = Modifier.fillMaxSize().background(colors.bg)) {
        Column(modifier = Modifier.fillMaxSize().imePadding()) {
            HTopBar {
                HIconButton(Icons.Rounded.ChevronLeft, "Volver a Ajustes", onNavigateBack, filled = true)
                HTitle("Mi perfil", Modifier.weight(1f))
            }

            FillScrollColumn(
                verticalArrangement = Arrangement.spacedBy(14.dp),
                contentPadding = PaddingValues(start = 20.dp, end = 20.dp, top = 10.dp, bottom = 24.dp),
                modifier = Modifier.weight(1f)
            ) {
                HCard(modifier = Modifier.fillMaxWidth(), padding = PaddingValues(start = 18.dp, end = 18.dp, top = 20.dp, bottom = 18.dp)) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally, modifier = Modifier.fillMaxWidth()) {
                        Box(modifier = Modifier.size(112.dp)) {
                            OwnerAvatar(
                                photoPath = ThemeSettings.profilePhotoPath,
                                size = 112.dp,
                                border = 3.dp,
                                illustrationSize = 84.dp
                            )
                            Box(
                                contentAlignment = Alignment.Center,
                                modifier = Modifier
                                    .align(Alignment.BottomEnd)
                                    .offset(x = 4.dp)
                                    .size(42.dp)
                                    .clip(CircleShape)
                                    .background(colors.accent)
                                    .border(3.dp, colors.surface, CircleShape)
                                    .clickable(role = Role.Button, onClickLabel = "Cambiar foto de perfil") { showPhotoSheet = true }
                            ) {
                                Icon(Icons.Rounded.PhotoCamera, contentDescription = "Cambiar foto de perfil", tint = colors.onAccent, modifier = Modifier.size(22.dp))
                            }
                        }
                        Text(
                            uiState.fullName.ifBlank { user?.fullName ?: "Mi cuenta" },
                            fontFamily = Fredoka, fontWeight = FontWeight.SemiBold, fontSize = 26.sp, color = colors.text,
                            textAlign = TextAlign.Center,
                            modifier = Modifier.padding(top = 12.dp, bottom = 2.dp)
                        )
                        Text(
                            "Propietario",
                            fontFamily = Nunito, fontWeight = FontWeight.ExtraBold, fontSize = 11.sp, color = colors.text,
                            modifier = Modifier.clip(CircleShape).background(colors.surface2).padding(horizontal = 10.dp, vertical = 3.dp)
                        )
                        Row(horizontalArrangement = Arrangement.spacedBy(10.dp), modifier = Modifier.fillMaxWidth().padding(top = 16.dp)) {
                            StatBox(uiState.petsCount, "mascotas", Modifier.weight(1f))
                            StatBox(uiState.routinesToday, "rutinas hoy", Modifier.weight(1f))
                        }
                    }
                }

                HErrorBox(uiState.errorMessage)
                uiState.successMessage?.let {
                    Text(it, fontFamily = Nunito, fontWeight = FontWeight.Bold, fontSize = 13.sp, color = colors.low, modifier = Modifier.padding(horizontal = 4.dp))
                }

                HField(
                    value = uiState.fullName,
                    onValueChange = viewModel::onFullNameChanged,
                    readOnly = !editing,
                    label = "Nombre completo",
                    errorMessage = uiState.fullNameError,
                    keyboardOptions = KeyboardOptions(capitalization = KeyboardCapitalization.Words, imeAction = ImeAction.Next)
                )
                HField(
                    value = uiState.email,
                    onValueChange = viewModel::onEmailChanged,
                    readOnly = !editing,
                    label = "Correo electrónico",
                    placeholder = "tu@correo.com",
                    errorMessage = uiState.emailError,
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Email, imeAction = ImeAction.Done)
                )

                Row(horizontalArrangement = Arrangement.spacedBy(10.dp), modifier = Modifier.fillMaxWidth()) {
                    AccentButton(
                        text = if (editing) "Guardar" else "Editar perfil",
                        onClick = {
                            if (!editing) {
                                editing = true
                            } else {
                                viewModel.saveProfile { updated ->
                                    onProfileUpdated(updated)
                                    editing = false
                                }
                            }
                        },
                        fontSize = 17.sp,
                        isLoading = uiState.isLoading,
                        contentPadding = PaddingValues(horizontal = 12.dp),
                        modifier = Modifier.weight(1f)
                    )
                    OutlineButton(
                        text = "Listo",
                        onClick = onNavigateBack,
                        modifier = Modifier.weight(1f)
                    )
                }

                Spacer(Modifier.weight(1f))
                PetIllustration(PetSpecies.PERRO, 78.dp)
            }
        }
    }

    if (showPhotoSheet) {
        val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
        ModalBottomSheet(
            onDismissRequest = { showPhotoSheet = false },
            sheetState = sheetState,
            containerColor = colors.bg,
            dragHandle = {
                Box(Modifier.padding(top = 12.dp).size(width = 44.dp, height = 5.dp).clip(CircleShape).background(colors.line))
            }
        ) {
            Column(
                verticalArrangement = Arrangement.spacedBy(12.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .navigationBarsPadding()
                    .padding(start = 20.dp, end = 20.dp, top = 12.dp, bottom = 28.dp)
            ) {
                Text(
                    "Cambiar foto de perfil",
                    fontFamily = Fredoka, fontWeight = FontWeight.SemiBold, fontSize = 21.sp, color = colors.text,
                    textAlign = TextAlign.Center, modifier = Modifier.fillMaxWidth()
                )
                Column(modifier = Modifier.fillMaxWidth().clip(RoundedCornerShape(24.dp)).background(colors.surface)) {
                    SheetRow(Icons.Rounded.PhotoLibrary, colors.card1, "Elegir de la galería") {
                        showPhotoSheet = false
                        galleryLauncher.launch(PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly))
                    }
                    HorizontalDivider(thickness = 1.5.dp, color = colors.line)
                    SheetRow(Icons.Rounded.Folder, colors.card4, "Buscar en archivos") {
                        showPhotoSheet = false
                        filesLauncher.launch(arrayOf("image/*"))
                    }
                    HorizontalDivider(thickness = 1.5.dp, color = colors.line)
                    SheetRow(Icons.Rounded.PhotoCamera, colors.card2, "Tomar una foto") {
                        showPhotoSheet = false
                        cameraLauncher.launch(null)
                    }
                    if (ThemeSettings.profilePhotoPath != null) {
                        HorizontalDivider(thickness = 1.5.dp, color = colors.line)
                        SheetRow(Icons.Rounded.Delete, colors.card3, "Quitar foto (usar ilustración)", textColor = colors.danger) {
                            showPhotoSheet = false
                            ProfilePhotoStore.clear()
                        }
                    }
                }
                CtaButton("Cancelar", onClick = { showPhotoSheet = false })
            }
        }
    }
}

@Composable
private fun StatBox(value: Int?, label: String, modifier: Modifier = Modifier) {
    val colors = Huellario.colors
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        modifier = modifier
            .clip(RoundedCornerShape(18.dp))
            .background(colors.surface2)
            .padding(10.dp)
    ) {
        Text(value?.toString() ?: "–", fontFamily = Fredoka, fontWeight = FontWeight.SemiBold, fontSize = 24.sp, color = colors.text)
        Text(label, fontFamily = Nunito, fontWeight = FontWeight.ExtraBold, fontSize = 12.sp, color = colors.muted)
    }
}

@Composable
private fun SheetRow(
    icon: ImageVector,
    iconBg: Color,
    label: String,
    textColor: Color = Huellario.colors.text,
    onClick: () -> Unit
) {
    Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(12.dp),
        modifier = Modifier
            .fillMaxWidth()
            .heightIn(min = 60.dp)
            .clickable(role = Role.Button, onClick = onClick)
            .padding(horizontal = 16.dp, vertical = 12.dp)
    ) {
        Box(
            contentAlignment = Alignment.Center,
            modifier = Modifier.size(38.dp).clip(RoundedCornerShape(12.dp)).background(iconBg)
        ) { Icon(icon, null, tint = Huellario.colors.onCard, modifier = Modifier.size(22.dp)) }
        Text(label, fontFamily = Nunito, fontWeight = FontWeight.Bold, fontSize = 15.sp, color = textColor, modifier = Modifier.weight(1f))
    }
}
