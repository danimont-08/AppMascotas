package com.example.huellario.ui.screens.login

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
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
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
import com.example.huellario.ui.components.HPasswordField
import com.example.huellario.ui.components.pets.PetIllustration
import com.example.huellario.ui.components.pets.PetSpecies
import com.example.huellario.ui.theme.Fredoka
import com.example.huellario.ui.theme.Huellario
import com.example.huellario.ui.theme.Nunito

/**
 * Inicio de sesión: perrito y gatito animados, "Hola, humano." y el botón "woof".
 */
@Composable
fun LoginScreen(
    onNavigateToRegister: () -> Unit,
    onLoginSuccess: (UserDto?) -> Unit,
    viewModel: LoginViewModel = viewModel()
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val focusManager = LocalFocusManager.current
    val colors = Huellario.colors

    fun submit() {
        focusManager.clearFocus()
        viewModel.login { user -> onLoginSuccess(user) }
    }

    FillScrollColumn(
        verticalArrangement = Arrangement.spacedBy(18.dp),
        modifier = Modifier
            .fillMaxSize()
            .background(colors.bg)
            .statusBarsPadding()
            .navigationBarsPadding()
            .imePadding(),
        contentPadding = PaddingValues(start = 24.dp, end = 24.dp, top = 160.dp, bottom = 24.dp)
    ) {
        // Perrito y gatito juntitos
        Row(
            horizontalArrangement = Arrangement.Center,
            verticalAlignment = Alignment.Bottom,
            modifier = Modifier
                .fillMaxWidth()
                .height(176.dp)
                .offset(y = (-4).dp)
        ) {
            PetIllustration(PetSpecies.PERRO, 150.dp, modifier = Modifier.offset(x = 18.dp))
            PetIllustration(PetSpecies.GATO, 150.dp, modifier = Modifier.offset(x = (-18).dp))
        }

        Text(
            "Hola, humano.",
            fontFamily = Fredoka,
            fontWeight = FontWeight.Bold,
            fontSize = 58.sp,
            lineHeight = 58.sp,
            color = colors.title,
            textAlign = TextAlign.Center,
            modifier = Modifier.fillMaxWidth()
        )

        Column(
            verticalArrangement = Arrangement.spacedBy(12.dp),
            modifier = Modifier.padding(top = 6.dp)
        ) {
            HErrorBox(uiState.errorMessage)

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
                placeholder = "Tu contraseña",
                errorMessage = uiState.passwordError,
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Password, imeAction = ImeAction.Done),
                keyboardActions = KeyboardActions(onDone = { submit() })
            )

            Box(modifier = Modifier.fillMaxWidth().padding(top = 4.dp), contentAlignment = Alignment.CenterEnd) {
                AccentButton(
                    text = "woof",
                    onClick = { submit() },
                    fontSize = 24.sp,
                    isLoading = uiState.isLoading,
                    trailingIcon = Icons.Rounded.ChevronRight,
                    contentPadding = PaddingValues(start = 28.dp, end = 22.dp)
                )
            }
        }

        Spacer(Modifier.weight(1f))

        Text(
            "¿No tienes cuenta? Regístrate aquí",
            fontFamily = Nunito,
            fontWeight = FontWeight.ExtraBold,
            fontSize = 14.sp,
            color = colors.text,
            textAlign = TextAlign.Center,
            modifier = Modifier
                .fillMaxWidth()
                .clickable(role = Role.Button, onClick = onNavigateToRegister)
                .padding(vertical = 12.dp)
        )
    }
}
