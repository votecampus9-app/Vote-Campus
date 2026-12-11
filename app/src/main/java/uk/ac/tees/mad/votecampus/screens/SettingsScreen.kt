package uk.ac.tees.mad.votecampus.screens

import androidx.biometric.BiometricManager
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material.icons.automirrored.filled.Logout
import androidx.compose.material.icons.filled.AdminPanelSettings
import androidx.compose.material.icons.filled.DeleteSweep
import androidx.compose.material.icons.filled.Fingerprint
import androidx.compose.material.icons.filled.Info
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavController
import androidx.navigation.compose.rememberNavController
import com.google.firebase.auth.FirebaseAuth
import kotlinx.coroutines.launch
import uk.ac.tees.mad.votecampus.navigation.Screen
import uk.ac.tees.mad.votecampus.ui.theme.Coral
import uk.ac.tees.mad.votecampus.ui.theme.Ink
import uk.ac.tees.mad.votecampus.ui.theme.InkBorder
import uk.ac.tees.mad.votecampus.ui.theme.InkCard
import uk.ac.tees.mad.votecampus.ui.theme.InkLight
import uk.ac.tees.mad.votecampus.ui.theme.Mint
import uk.ac.tees.mad.votecampus.ui.theme.SlateText
import uk.ac.tees.mad.votecampus.ui.theme.Violet
import uk.ac.tees.mad.votecampus.ui.theme.VoteCampusTheme
import uk.ac.tees.mad.votecampus.ui.theme.WhiteText
import uk.ac.tees.mad.votecampus.viewmodel.SettingsViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SettingsScreen(
    navController: NavController,
    vm: SettingsViewModel = viewModel()
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val snack = remember { SnackbarHostState() }
    val biometricEnabled by vm.biometricEnabled.collectAsState()
    var logoutDialog by remember { mutableStateOf(false) }
    var clearDialog by remember { mutableStateOf(false) }

    val deviceHasBiometric by remember {
        derivedStateOf {
            BiometricManager.from(context)
                .canAuthenticate(BiometricManager.Authenticators.BIOMETRIC_STRONG) !=
                    BiometricManager.BIOMETRIC_ERROR_NO_HARDWARE
        }
    }

    LaunchedEffect(Unit) { vm.load(context) }

    if (logoutDialog) {
        AlertDialog(
            onDismissRequest = { logoutDialog = false },
            containerColor = InkCard,
            title = { Text("Sign out?", color = WhiteText, fontWeight = FontWeight.Bold) },
            text = { Text("You will be returned to the login screen.", color = SlateText) },
            confirmButton = {
                Button(
                    onClick = {
                        logoutDialog = false
                        FirebaseAuth.getInstance().signOut()
                        navController.navigate(Screen.Auth.route) { popUpTo(0) { inclusive = true } }
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = Coral)
                ) { Text("Sign Out", fontWeight = FontWeight.Bold) }
            },
            dismissButton = { TextButton(onClick = { logoutDialog = false }) { Text("Cancel", color = SlateText) } }
        )
    }

    if (clearDialog) {
        AlertDialog(
            onDismissRequest = { clearDialog = false },
            containerColor = InkCard,
            title = { Text("Clear cache?", color = WhiteText, fontWeight = FontWeight.Bold) },
            text = { Text("Local vote status will be erased. Server records are unaffected.", color = SlateText) },
            confirmButton = {
                Button(onClick = {
                    clearDialog = false
                    vm.clearCache(context) { scope.launch { snack.showSnackbar("Cache cleared") } }
                }) { Text("Clear", fontWeight = FontWeight.Bold) }
            },
            dismissButton = { TextButton(onClick = { clearDialog = false }) { Text("Cancel", color = SlateText) } }
        )
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Column {
                        Text("Settings", color = WhiteText, fontWeight = FontWeight.Black, fontSize = 20.sp)
                        Text("Manage your account", color = SlateText, fontSize = 12.sp)
                    }
                },
                navigationIcon = {
                    IconButton(onClick = { navController.popBackStack() }) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = null, tint = WhiteText)
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = Ink)
            )
        },
        snackbarHost = { SnackbarHost(snack) },
        containerColor = Ink
    ) { pad ->
        SettingsContent(
            modifier = Modifier.padding(pad),
            biometricEnabled = biometricEnabled,
            deviceHasBiometric = deviceHasBiometric,
            onBiometricToggle = { vm.setBiometric(context, it) },
            onLogout = { logoutDialog = true },
            onClear = { clearDialog = true },
            onManagePolls = { navController.navigate(Screen.ManagePolls.route) }
        )
    }
}

@Composable
fun SettingsContent(
    modifier: Modifier = Modifier,
    biometricEnabled: Boolean = true,
    deviceHasBiometric: Boolean = true,
    onBiometricToggle: (Boolean) -> Unit = {},
    onLogout: () -> Unit = {},
    onClear: () -> Unit = {},
    onManagePolls: () -> Unit = {}
) {
    val user = remember { FirebaseAuth.getInstance().currentUser }
    val userInitial = remember(user) { user?.email?.firstOrNull()?.uppercaseChar()?.toString() ?: "U" }

    Column(
        modifier = modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(20.dp)
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(18.dp))
                .background(Brush.linearGradient(listOf(Violet.copy(alpha = 0.2f), InkCard)))
                .border(1.dp, Violet.copy(alpha = 0.3f), RoundedCornerShape(18.dp))
                .padding(20.dp)
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Box(
                    modifier = Modifier
                        .size(48.dp)
                        .clip(RoundedCornerShape(14.dp))
                        .background(Brush.linearGradient(listOf(Violet, Mint.copy(alpha = 0.5f)))),
                    contentAlignment = Alignment.Center
                ) {
                    Text(userInitial, color = WhiteText, fontSize = 22.sp, fontWeight = FontWeight.Black)
                }
                Spacer(Modifier.width(14.dp))
                Column {
                    Text(
                        text = user?.email ?: "preview@votecampus.app",
                        color = WhiteText,
                        fontWeight = FontWeight.SemiBold,
                        fontSize = 14.sp
                    )
                    Spacer(Modifier.height(3.dp))
                    Box(
                        Modifier
                            .clip(RoundedCornerShape(4.dp))
                            .background(Mint.copy(alpha = 0.15f))
                            .padding(horizontal = 6.dp, vertical = 2.dp)
                    ) {
                        Text("AUTHENTICATED", color = Mint, fontSize = 9.sp, fontWeight = FontWeight.Bold, letterSpacing = 1.sp)
                    }
                }
            }
        }

        Spacer(Modifier.height(24.dp))

        SectionLabel("SECURITY")
        Spacer(Modifier.height(10.dp))
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(16.dp))
                .background(InkCard)
                .border(1.dp, InkBorder, RoundedCornerShape(16.dp))
        ) {
            ToggleRow(
                icon = Icons.Default.Fingerprint,
                iconTint = if (biometricEnabled && deviceHasBiometric) Mint else SlateText,
                title = "Biometric Lock",
                subtitle = when {
                    !deviceHasBiometric -> "Not available on this device"
                    biometricEnabled -> "Fingerprint required to cast votes"
                    else -> "Votes submit without fingerprint"
                },
                checked = biometricEnabled && deviceHasBiometric,
                enabled = deviceHasBiometric,
                onCheckedChange = onBiometricToggle
            )
        }

        Spacer(Modifier.height(20.dp))

        SectionLabel("ADMIN")
        Spacer(Modifier.height(10.dp))
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(16.dp))
                .background(InkCard)
                .border(1.dp, InkBorder, RoundedCornerShape(16.dp))
        ) {
            SettingsRow(
                icon = Icons.Default.AdminPanelSettings,
                iconTint = Violet,
                title = "Manage Polls",
                subtitle = "Create, edit, delete polls",
                onClick = onManagePolls
            )
        }

        Spacer(Modifier.height(20.dp))

        SectionLabel("GENERAL")
        Spacer(Modifier.height(10.dp))
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(16.dp))
                .background(InkCard)
                .border(1.dp, InkBorder, RoundedCornerShape(16.dp))
        ) {
            SettingsRow(
                icon = Icons.Default.DeleteSweep,
                iconTint = Violet,
                title = "Clear Vote Cache",
                subtitle = "Remove local voting status",
                onClick = onClear
            )
            HorizontalDivider(color = InkBorder, modifier = Modifier.padding(start = 58.dp))
            SettingsRow(
                icon = Icons.Default.Info,
                iconTint = SlateText,
                title = "App Version",
                subtitle = "VoteCampus v1.0",
                onClick = {}
            )
        }

        Spacer(Modifier.height(32.dp))

        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(54.dp)
                .clip(RoundedCornerShape(14.dp))
                .background(Coral.copy(alpha = 0.12f))
                .border(1.dp, Coral.copy(alpha = 0.4f), RoundedCornerShape(14.dp))
                .clickable(onClick = onLogout),
            contentAlignment = Alignment.Center
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(Icons.AutoMirrored.Filled.Logout, contentDescription = null, tint = Coral, modifier = Modifier.size(18.dp))
                Spacer(Modifier.width(10.dp))
                Text("SIGN OUT", color = Coral, fontWeight = FontWeight.Bold, fontSize = 13.sp, letterSpacing = 1.sp)
            }
        }

        Spacer(Modifier.height(24.dp))
    }
}

@Composable
private fun SectionLabel(text: String) {
    Text(text, color = SlateText, fontSize = 10.sp, letterSpacing = 2.sp, fontWeight = FontWeight.Bold)
}

@Composable
fun ToggleRow(
    icon: ImageVector,
    iconTint: Color,
    title: String,
    subtitle: String,
    checked: Boolean,
    enabled: Boolean = true,
    onCheckedChange: (Boolean) -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(enabled = enabled, onClick = { onCheckedChange(!checked) })
            .padding(horizontal = 16.dp, vertical = 14.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Box(
            modifier = Modifier
                .size(36.dp)
                .clip(RoundedCornerShape(10.dp))
                .background(iconTint.copy(alpha = 0.12f)),
            contentAlignment = Alignment.Center
        ) {
            Icon(icon, contentDescription = null, tint = iconTint, modifier = Modifier.size(18.dp))
        }
        Spacer(Modifier.width(14.dp))
        Column(Modifier.weight(1f)) {
            Text(text = title, color = if (enabled) WhiteText else SlateText, fontWeight = FontWeight.Medium, fontSize = 14.sp)
            Text(text = subtitle, color = SlateText, fontSize = 12.sp, lineHeight = 16.sp)
        }
        Spacer(Modifier.width(12.dp))
        Switch(
            checked = checked,
            onCheckedChange = if (enabled) onCheckedChange else null,
            enabled = enabled,
            colors = SwitchDefaults.colors(
                checkedThumbColor = WhiteText,
                checkedTrackColor = Mint,
                uncheckedThumbColor = SlateText,
                uncheckedTrackColor = InkLight,
                disabledUncheckedTrackColor = InkBorder,
                disabledUncheckedThumbColor = InkBorder
            )
        )
    }
}

@Composable
fun SettingsRow(
    icon: ImageVector,
    iconTint: Color,
    title: String,
    subtitle: String,
    onClick: () -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick)
            .padding(horizontal = 16.dp, vertical = 14.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Box(
            modifier = Modifier
                .size(36.dp)
                .clip(RoundedCornerShape(10.dp))
                .background(iconTint.copy(alpha = 0.12f)),
            contentAlignment = Alignment.Center
        ) {
            Icon(icon, contentDescription = null, tint = iconTint, modifier = Modifier.size(18.dp))
        }
        Spacer(Modifier.width(14.dp))
        Column(Modifier.weight(1f)) {
            Text(text = title, color = WhiteText, fontWeight = FontWeight.Medium, fontSize = 14.sp)
            Text(text = subtitle, color = SlateText, fontSize = 12.sp)
        }
        Icon(Icons.AutoMirrored.Filled.KeyboardArrowRight, contentDescription = null, tint = InkBorder, modifier = Modifier.size(18.dp))
    }
}

@Preview(showBackground = true, showSystemUi = true)
@Composable
fun SettingsScreenPreview() {
    VoteCampusTheme { SettingsContent(biometricEnabled = true, deviceHasBiometric = true) }
}