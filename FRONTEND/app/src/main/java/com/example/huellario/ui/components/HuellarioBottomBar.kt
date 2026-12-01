package com.example.huellario.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Checklist
import androidx.compose.material.icons.rounded.Forum
import androidx.compose.material.icons.rounded.Home
import androidx.compose.material.icons.rounded.Pets
import androidx.compose.material.icons.rounded.Settings
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.selected
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.huellario.navigation.NavRoutes
import com.example.huellario.ui.theme.Huellario
import com.example.huellario.ui.theme.Nunito

private data class Tab(val route: String, val label: String, val icon: ImageVector)

private val tabs = listOf(
    Tab(NavRoutes.HOME, "Inicio", Icons.Rounded.Home),
    Tab(NavRoutes.PETS, "Mascotas", Icons.Rounded.Pets),
    Tab(NavRoutes.ASSISTANT_TAB, "Asistente", Icons.Rounded.Forum),
    Tab(NavRoutes.ROUTINES, "Rutinas", Icons.Rounded.Checklist),
    Tab(NavRoutes.SETTINGS, "Ajustes", Icons.Rounded.Settings)
)

/** Pestaña activa según la ruta actual (el asistente va en el centro; calendario cuenta como Rutinas y Mi perfil como Ajustes). */
fun tabForRoute(route: String?): String? = when {
    route == null -> null
    route == NavRoutes.HOME -> NavRoutes.HOME
    route == NavRoutes.PETS -> NavRoutes.PETS
    route.startsWith(NavRoutes.ASSISTANT_TAB) -> NavRoutes.ASSISTANT_TAB
    route.startsWith("routines") || route.startsWith("pet_routines") || route == NavRoutes.ROUTINE_CALENDAR -> NavRoutes.ROUTINES
    route == NavRoutes.SETTINGS || route == NavRoutes.PROFILE -> NavRoutes.SETTINGS
    else -> null
}

/**
 * Barra inferior del boceto: superficie con esquinas superiores redondeadas
 * y una píldora naranja detrás del icono activo.
 */
@Composable
fun HuellarioBottomBar(
    currentRoute: String?,
    onNavigateToRoute: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    val colors = Huellario.colors
    val active = tabForRoute(currentRoute)
    Row(
        horizontalArrangement = Arrangement.SpaceEvenly,
        modifier = modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(topStart = 28.dp, topEnd = 28.dp))
            .background(colors.surface)
            .navigationBarsPadding()
            .padding(start = 8.dp, end = 8.dp, top = 10.dp, bottom = 12.dp)
    ) {
        tabs.forEach { tab ->
            val selected = tab.route == active
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(4.dp),
                modifier = Modifier
                    .weight(1f)
                    .semantics { this.selected = selected }
                    .clickable(
                        interactionSource = remember { MutableInteractionSource() },
                        indication = null,
                        role = Role.Tab,
                        onClick = { onNavigateToRoute(tab.route) }
                    )
            ) {
                Box(
                    contentAlignment = Alignment.Center,
                    modifier = Modifier
                        .size(width = 56.dp, height = 32.dp)
                        .clip(RoundedCornerShape(16.dp))
                        .background(if (selected) colors.accent else Color.Transparent)
                ) {
                    Icon(
                        tab.icon,
                        contentDescription = null,
                        tint = if (selected) colors.onAccent else colors.muted,
                        modifier = Modifier.size(24.dp)
                    )
                }
                Text(
                    tab.label,
                    fontFamily = Nunito,
                    fontWeight = FontWeight.ExtraBold,
                    fontSize = 12.sp,
                    color = if (selected) colors.text else colors.muted,
                    modifier = Modifier.height(16.dp)
                )
            }
        }
    }
}
