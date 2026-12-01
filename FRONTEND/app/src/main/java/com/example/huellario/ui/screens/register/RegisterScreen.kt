package com.example.huellario.ui.screens.register

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.ChevronLeft
import androidx.compose.material.icons.rounded.ChevronRight
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalFocusManager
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
import com.example.huellario.ui.components.FillScrollColumn
import com.example.huellario.ui.components.HErrorBox
import com.example.huellario.ui.components.HField
import com.example.huellario.ui.components.HIconButton
import com.example.huellario.ui.components.HPasswordField
import com.example.huellario.ui.components.HSpacer44
import com.example.huellario.ui.components.HSub
import com.example.huellario.ui.components.HTopBar
import com.example.huellario.ui.components.pets.PetIllustration
import com.example.huellario.ui.components.pets.PetSpecies
import com.example.huellario.ui.theme.Fredoka
import com.example.huellario.ui.theme.Huellario
import com.example.huellario.ui.theme.Nunito

/**
 * Registro del propietario: "Nuevo humano, ¿eh?" con el conejito y el botón "miau".
 */
@Composable
fun RegisterScreen(
    onNavigateToLogin: () -> Unit,
    onRegisterSuccess: (UserDto?) -> Unit,
    viewModel: RegisterViewModel = viewModel()
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val focusManager = LocalFocusManager.current
    val colors = Huellario.colors

    fun submit() {
        focusManager.clearFocus()
        viewModel.register { user -> onRegisterSuccess(user) }
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(colors.bg)
    ) {
        Column(modifier = Modifier.fillMaxSize().navigationBarsPadding().imePadding()) {
            HTopBar {
                HIconButton(Icons.Rounded.ChevronLeft, "Volver", onNavigateToLogin, filled = true)
                Text(
                    "Huellario",
                    fontFamily = Fredoka,
                    fontWeight = FontWeight.Bold,
                    fontSize = 24.sp,
                    color = colors.title,
                    textAlign = TextAlign.Center,
                    modifier = Modifier.weight(1f)
                )
                HSpacer44()
            }

            FillScrollColumn(
                verticalArrangement = Arrangement.spacedBy(18.dp),
                contentPadding = PaddingValues(start = 20.dp, end = 20.dp, top = 110.dp, bottom = 24.dp),
                modifier = Modifier.weight(1f)
            ) {
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            "Nuevo humano, ¿eh?",
                            fontFamily = Fredoka,
                            fontWeight = FontWeight.Bold,
                            fontSize = 44.sp,
                            lineHeight = 44.sp,
                            color = colors.title
                        )
                        Spacer(Modifier.height(8.dp))
                        HSub("Crea tu cuenta para cuidar a tus lindas mascotas")
                    }
                    PetIllustration(PetSpecies.CONEJO, 110.dp)
                }

                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    HErrorBox(uiState.errorMessage)
                    HField(
                        value = uiState.fullName,
                        onValueChange = viewModel::onFullNameChanged,
                        label = "Nombre completo del propietario",
                        placeholder = "Cómo te llamas",
                        errorMessage = uiState.fullNameError,
                        keyboardOptions = KeyboardOptions(capitalization = KeyboardCapitalization.Words, imeAction = ImeAction.Next)
                    )
                    HField(
                        value = uiState.email,
                        onValueChange = viewModel::onEmailChanged,
                        label = "Correo electrónico",
                        placeholder = "tu@correo.com",
                        errorMessage = uiState.emailError,
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Email, imeAction = ImeAction.Next)
                    )
                    HPasswordField(
                        value = uiState.password,
                        onValueChange = viewModel::onPasswordChanged,
                        label = "Contraseña",
                        placeholder = "Mínimo 6 caracteres",
                        errorMessage = uiState.passwordError,
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Password, imeAction = ImeAction.Next)
                    )
                    HPasswordField(
                        value = uiState.confirmPassword,
                        onValueChange = viewModel::onConfirmPasswordChanged,
                        label = "Confirmar contraseña",
                        placeholder = "Repítela, por si acaso",
                        errorMessage = uiState.confirmPasswordError,
                        showToggle = false,
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Password, imeAction = ImeAction.Done),
                        keyboardActions = KeyboardActions(onDone = { submit() })
                    )
                    Box(Modifier.fillMaxWidth().padding(top = 4.dp), contentAlignment = Alignment.CenterEnd) {
                        AccentButton(
                            text = "miau",
                            onClick = { submit() },
                            fontSize = 24.sp,
                            isLoading = uiState.isLoading,
                            trailingIcon = Icons.Rounded.ChevronRight,
                            contentPadding = PaddingValues(start = 28.dp, end = 22.dp)
                        )
                    }
                }

                Text(
                    "¿Ya tienes una cuenta? Inicia sesión aquí",
                    fontFamily = Nunito,
                    fontWeight = FontWeight.ExtraBold,
                    fontSize = 14.sp,
                    color = colors.text,
                    textAlign = TextAlign.Center,
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable(role = Role.Button, onClick = onNavigateToLogin)
                        .padding(vertical = 8.dp)
                )
                Spacer(Modifier.weight(1f))
                // Hámster asomándose abajo
                PetIllustration(PetSpecies.HAMSTER, 92.dp, modifier = Modifier.padding(start = 0.dp))
            }
        }
    }
}
