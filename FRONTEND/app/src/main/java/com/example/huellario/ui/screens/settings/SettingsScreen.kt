package com.example.huellario.ui.screens.settings

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.selection.toggleable
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.Logout
import androidx.compose.material.icons.rounded.CalendarMonth
import androidx.compose.material.icons.rounded.ChevronRight
import androidx.compose.material.icons.rounded.Notifications
import androidx.compose.material.icons.rounded.Pets
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.huellario.data.model.UserDto
import com.example.huellario.ui.components.HLabel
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

/**
 * Ajustes: acceso al perfil, modo oscuro/claro, recordatorios, atajos y cerrar sesión.
 */
@Composable
fun SettingsScreen(
    user: UserDto?,
    onOpenProfile: () -> Unit,
    onOpenPets: () -> Unit,
    onOpenCalendar: () -> Unit,
    onLogout: () -> Unit
) {
    val colors = Huellario.colors

    Box(modifier = Modifier.fillMaxSize().background(colors.bg)) {
        Column(modifier = Modifier.fillMaxSize()) {
            HTopBar { HTitle("Ajustes") }

            Column(
                verticalArrangement = Arrangement.spacedBy(16.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f)
                    .verticalScroll(rememberScrollState())
                    .padding(start = 20.dp, end = 20.dp, top = 14.dp, bottom = 100.dp)
            ) {
                // Tarjeta de perfil
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(14.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(26.dp))
                        .background(colors.surface)
                        .clickable(role = Role.Button, onClick = onOpenProfile)
                        .padding(horizontal = 16.dp, vertical = 14.dp)
                ) {
                    OwnerAvatar(photoPath = ThemeSettings.profilePhotoPath, size = 60.dp, illustrationSize = 48.dp)
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            user?.fullName ?: "Mi cuenta",
                            fontFamily = Fredoka, fontWeight = FontWeight.SemiBold, fontSize = 20.sp, color = colors.text,
                            maxLines = 1, overflow = TextOverflow.Ellipsis
                        )
                        Text("Ver y editar mi perfil", fontFamily = Nunito, fontWeight = FontWeight.Bold, fontSize = 13.sp, color = colors.muted)
                    }
                    Icon(Icons.Rounded.ChevronRight, null, tint = colors.muted)
                }

                // Apariencia
                Column {
                    HLabel("Apariencia")
                    Row(horizontalArrangement = Arrangement.spacedBy(12.dp), modifier = Modifier.fillMaxWidth()) {
                        ModeCard(
                            label = "Oscuro",
                            selected = ThemeSettings.isDark,
                            previewBg = Color(0xFF3B3834),
                            previewLine = Color(0xFF56514B),
                            previewBorder = null,
                            onClick = { ThemeSettings.updateDark(true) },
                            modifier = Modifier.weight(1f)
                        )
                        ModeCard(
                            label = "Claro",
                            selected = !ThemeSettings.isDark,
                            previewBg = Color.White,
                            previewLine = Color(0xFFEDE6DC),
                            previewBorder = Color(0xFFE5DCCF),
                            onClick = { ThemeSettings.updateDark(false) },
                            modifier = Modifier.weight(1f)
                        )
                    }
                }

                // General
                Column {
                    HLabel("General")
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(24.dp))
                            .background(colors.surface)
                    ) {
                        SettingRow(
                            icon = Icons.Rounded.Notifications,
                            iconBg = colors.card3,
                            label = "Recordatorios de rutinas",
                            modifier = Modifier.toggleable(
                                value = ThemeSettings.remindersEnabled,
                                role = Role.Switch,
                                onValueChange = { ThemeSettings.updateReminders(it) }
                            )
                        ) { HSwitch(ThemeSettings.remindersEnabled) }
                        RowDivider()
                        SettingRow(
                            icon = Icons.Rounded.Pets,
                            iconBg = colors.card2,
                            label = "Mis mascotas",
                            modifier = Modifier.clickable(role = Role.Button, onClick = onOpenPets)
                        ) { Icon(Icons.Rounded.ChevronRight, null, tint = colors.muted) }
                        RowDivider()
                        SettingRow(
                            icon = Icons.Rounded.CalendarMonth,
                            iconBg = colors.card4,
                            label = "Calendario de rutinas",
                            modifier = Modifier.clickable(role = Role.Button, onClick = onOpenCalendar)
                        ) { Icon(Icons.Rounded.ChevronRight, null, tint = colors.muted) }
                    }
                }

                OutlineButton(
                    text = "Cerrar sesión",
                    onClick = onLogout,
                    color = colors.danger,
                    borderColor = colors.danger,
                    fontSize = 18.sp,
                    leadingIcon = Icons.AutoMirrored.Rounded.Logout,
                    modifier = Modifier.fillMaxWidth().padding(top = 4.dp)
                )
            }
        }

        PetIllustration(
            PetSpecies.HAMSTER,
            70.dp,
            modifier = Modifier.align(Alignment.BottomEnd).padding(end = 18.dp).offset(y = 4.dp)
        )
    }
}

/** Tarjeta para elegir el modo con una mini vista previa. */
@Composable
private fun ModeCard(
    label: String,
    selected: Boolean,
    previewBg: Color,
    previewLine: Color,
    previewBorder: Color?,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val colors = Huellario.colors
    val border by animateColorAsState(if (selected) colors.accent else Color.Transparent, label = "borde")
    val radioWidth by animateDpAsState(if (selected) 6.dp else 2.5.dp, label = "radio")
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(8.dp),
        modifier = modifier
            .clip(RoundedCornerShape(22.dp))
            .background(colors.surface)
            .border(3.dp, border, RoundedCornerShape(22.dp))
            .selectable(selected = selected, role = Role.RadioButton, onClick = onClick)
            .padding(8.dp)
    ) {
        Column(
            verticalArrangement = Arrangement.spacedBy(6.dp),
            modifier = Modifier
                .fillMaxWidth()
                .height(86.dp)
                .clip(RoundedCornerShape(14.dp))
                .background(previewBg)
                .then(if (previewBorder != null) Modifier.border(1.5.dp, previewBorder, RoundedCornerShape(14.dp)) else Modifier)
                .padding(10.dp)
        ) {
            Box(Modifier.fillMaxWidth(0.5f).height(10.dp).clip(RoundedCornerShape(6.dp)).background(colors.accent))
            Box(Modifier.fillMaxWidth().height(10.dp).clip(RoundedCornerShape(6.dp)).background(previewLine))
            Box(Modifier.fillMaxWidth(0.7f).height(10.dp).clip(RoundedCornerShape(6.dp)).background(previewLine))
        }
        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            Box(
                Modifier
                    .size(20.dp)
                    .clip(CircleShape)
                    .border(radioWidth, if (selected) colors.accent else colors.line, CircleShape)
            )
            Text(label, fontFamily = Nunito, fontWeight = FontWeight.ExtraBold, fontSize = 14.sp, color = colors.text)
        }
    }
}

@Composable
private fun SettingRow(
    icon: ImageVector,
    iconBg: Color,
    label: String,
    modifier: Modifier = Modifier,
    trailing: @Composable () -> Unit
) {
    val colors = Huellario.colors
    Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(12.dp),
        modifier = modifier
            .fillMaxWidth()
            .heightIn(min = 60.dp)
            .padding(horizontal = 16.dp, vertical = 12.dp)
    ) {
        Box(
            contentAlignment = Alignment.Center,
            modifier = Modifier.size(38.dp).clip(RoundedCornerShape(12.dp)).background(iconBg)
        ) { Icon(icon, null, tint = colors.onCard, modifier = Modifier.size(22.dp)) }
        Text(label, fontFamily = Nunito, fontWeight = FontWeight.Bold, fontSize = 15.sp, color = colors.text, modifier = Modifier.weight(1f))
        trailing()
    }
}

@Composable
private fun RowDivider() = HorizontalDivider(thickness = 1.5.dp, color = Huellario.colors.line)

/** Interruptor redondito del boceto (solo visual; el toque lo maneja la fila completa). */
@Composable
private fun HSwitch(on: Boolean) {
    val colors = Huellario.colors
    val track by animateColorAsState(if (on) colors.accent else colors.line, label = "pista")
    val knob by animateDpAsState(if (on) 23.dp else 3.dp, label = "perilla")
    Box(
        modifier = Modifier
            .width(50.dp)
            .height(30.dp)
            .clip(CircleShape)
            .background(track)
    ) {
        Box(
            Modifier
                .offset(x = knob, y = 3.dp)
                .size(24.dp)
                .clip(CircleShape)
                .background(Color.White)
        )
    }
}
