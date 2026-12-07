package uk.ac.tees.mad.votecampus.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Visibility
import androidx.compose.material.icons.filled.VisibilityOff
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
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
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavController
import androidx.navigation.compose.rememberNavController
import kotlinx.coroutines.launch
import uk.ac.tees.mad.votecampus.navigation.Screen
import uk.ac.tees.mad.votecampus.ui.theme.Ink
import uk.ac.tees.mad.votecampus.ui.theme.InkBorder
import uk.ac.tees.mad.votecampus.ui.theme.InkCard
import uk.ac.tees.mad.votecampus.ui.theme.InkLight
import uk.ac.tees.mad.votecampus.ui.theme.Mint
import uk.ac.tees.mad.votecampus.ui.theme.SlateText
import uk.ac.tees.mad.votecampus.ui.theme.Violet
import uk.ac.tees.mad.votecampus.ui.theme.VoteCampusTheme
import uk.ac.tees.mad.votecampus.ui.theme.WhiteText
import uk.ac.tees.mad.votecampus.viewmodel.AuthState
import uk.ac.tees.mad.votecampus.viewmodel.AuthViewModel

@Composable
fun AuthScreen(
    navController: NavController,
    vm: AuthViewModel = viewModel()
) {
    val state by vm.state.collectAsState()
    val snack = remember { SnackbarHostState() }
    val scope = rememberCoroutineScope()

    LaunchedEffect(state) {
        when (state) {
            is AuthState.Success -> {
                navController.navigate(Screen.Home.route) {
                    popUpTo(Screen.Auth.route) { inclusive = true }
                }
                vm.reset()
            }
            is AuthState.Error -> {
                scope.launch { snack.showSnackbar((state as AuthState.Error).message) }
                vm.reset()
            }
            else -> {}
        }
    }

    Scaffold(
        snackbarHost = { SnackbarHost(snack) },
        containerColor = Ink
    ) { pad ->
        AuthContent(
            modifier = Modifier.padding(pad),
            isLoading = state is AuthState.Loading,
            onSignIn = vm::signIn,
            onRegister = vm::register
        )
    }
}

@Composable
fun AuthContent(
    modifier: Modifier = Modifier,
    isLoading: Boolean = false,
    onSignIn: (String, String) -> Unit = { _, _ -> },
    onRegister: (String, String) -> Unit = { _, _ -> }
) {
    var isSignIn by remember { mutableStateOf(true) }
    var email by remember { mutableStateOf("") }
    var password by remember { mutableStateOf("") }
    var confirm by remember { mutableStateOf("") }
    var showPw by remember { mutableStateOf(false) }
    var emailErr by remember { mutableStateOf("") }
    var pwErr by remember { mutableStateOf("") }

    fun validate(): Boolean {
        emailErr = ""; pwErr = ""
        if (!android.util.Patterns.EMAIL_ADDRESS.matcher(email).matches()) {
            emailErr = "Enter a valid email address"
            return false
        }
        if (password.length < 6) { pwErr = "Minimum 6 characters"; return false }
        if (!isSignIn && password != confirm) { pwErr = "Passwords don't match"; return false }
        return true
    }

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(Ink)
            .verticalScroll(rememberScrollState())
            .imePadding()
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(260.dp)
                .background(
                    Brush.verticalGradient(listOf(Violet.copy(alpha = 0.25f), Ink))
                )
                .padding(horizontal = 28.dp),
            contentAlignment = Alignment.BottomStart
        ) {
            Column(modifier = Modifier.padding(bottom = 28.dp)) {
                Box(
                    modifier = Modifier
                        .size(56.dp)
                        .clip(RoundedCornerShape(16.dp))
                        .background(Brush.linearGradient(listOf(Violet, Mint.copy(alpha = 0.5f)))),
                    contentAlignment = Alignment.Center
                ) {
                    Text("✦", fontSize = 26.sp, color = WhiteText)
                }
                Spacer(modifier = Modifier.height(16.dp))
                Text(
                    text = if (isSignIn) "Welcome\nback." else "Create\naccount.",
                    color = WhiteText,
                    fontSize = 36.sp,
                    fontWeight = FontWeight.Black,
                    lineHeight = 40.sp
                )
                Spacer(modifier = Modifier.height(6.dp))
                Text(
                    text = if (isSignIn) "Sign in to cast your vote" else "Join VoteCampus today",
                    color = SlateText,
                    fontSize = 14.sp
                )
            }
        }

        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 24.dp, vertical = 8.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(12.dp))
                    .background(InkLight)
                    .padding(4.dp)
            ) {
                listOf("Sign In", "Register").forEachIndexed { i, label ->
                    val selected = (i == 0) == isSignIn
                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .clip(RoundedCornerShape(9.dp))
                            .background(if (selected) Violet else Color.Transparent)
                            .clickable {
                                isSignIn = i == 0
                                emailErr = ""; pwErr = ""
                            }
                            .padding(vertical = 10.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = label,
                            color = if (selected) WhiteText else SlateText,
                            fontWeight = if (selected) FontWeight.Bold else FontWeight.Normal,
                            fontSize = 14.sp
                        )
                    }
                }
            }

            DarkTextField(
                value = email,
                onValueChange = { email = it; emailErr = "" },
                label = "Email address",
                error = emailErr,
                keyboardType = KeyboardType.Email
            )

            DarkTextField(
                value = password,
                onValueChange = { password = it; pwErr = "" },
                label = "Password",
                error = pwErr,
                keyboardType = KeyboardType.Password,
                visualTransformation = if (showPw) VisualTransformation.None else PasswordVisualTransformation(),
                trailingIcon = {
                    IconButton(onClick = { showPw = !showPw }) {
                        Icon(
                            if (showPw) Icons.Default.VisibilityOff else Icons.Default.Visibility,
                            contentDescription = null,
                            tint = SlateText
                        )
                    }
                }
            )

            if (!isSignIn) {
                DarkTextField(
                    value = confirm,
                    onValueChange = { confirm = it },
                    label = "Confirm password",
                    keyboardType = KeyboardType.Password,
                    visualTransformation = PasswordVisualTransformation()
                )
            }

            Spacer(modifier = Modifier.height(8.dp))

            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(54.dp)
                    .clip(RoundedCornerShape(14.dp))
                    .background(
                        if (!isLoading) Brush.horizontalGradient(listOf(Violet, Mint.copy(alpha = 0.7f)))
                        else Brush.horizontalGradient(listOf(InkCard, InkCard))
                    )
                    .clickable(enabled = !isLoading) {
                        if (validate()) {
                            if (isSignIn) onSignIn(email, password)
                            else onRegister(email, password)
                        }
                    },
                contentAlignment = Alignment.Center
            ) {
                if (isLoading) {
                    CircularProgressIndicator(
                        color = Mint,
                        strokeWidth = 2.dp,
                        modifier = Modifier.size(22.dp)
                    )
                } else {
                    Text(
                        text = if (isSignIn) "SIGN IN" else "CREATE ACCOUNT",
                        color = WhiteText,
                        fontWeight = FontWeight.Bold,
                        fontSize = 14.sp,
                        letterSpacing = 1.5.sp
                    )
                }
            }

            Spacer(modifier = Modifier.height(24.dp))
        }
    }
}

@Composable
fun DarkTextField(
    value: String,
    onValueChange: (String) -> Unit,
    label: String,
    error: String = "",
    keyboardType: KeyboardType = KeyboardType.Text,
    visualTransformation: VisualTransformation = VisualTransformation.None,
    trailingIcon: @Composable (() -> Unit)? = null
) {
    Column {
        Text(
            text = label.uppercase(),
            color = SlateText,
            fontSize = 11.sp,
            letterSpacing = 1.sp,
            fontWeight = FontWeight.Bold,
            modifier = Modifier.padding(bottom = 6.dp)
        )
        OutlinedTextField(
            value = value,
            onValueChange = onValueChange,
            modifier = Modifier.fillMaxWidth(),
            isError = error.isNotEmpty(),
            visualTransformation = visualTransformation,
            keyboardOptions = KeyboardOptions(keyboardType = keyboardType),
            trailingIcon = trailingIcon,
            singleLine = true,
            shape = RoundedCornerShape(12.dp),
            colors = OutlinedTextFieldDefaults.colors(
                unfocusedContainerColor = InkLight,
                focusedContainerColor = InkLight,
                unfocusedBorderColor = InkBorder,
                focusedBorderColor = Violet,
                errorBorderColor = uk.ac.tees.mad.votecampus.ui.theme.Coral,
                unfocusedTextColor = WhiteText,
                focusedTextColor = WhiteText,
                cursorColor = Violet
            )
        )
        if (error.isNotEmpty()) {
            Text(
                text = error,
                color = uk.ac.tees.mad.votecampus.ui.theme.Coral,
                fontSize = 12.sp,
                modifier = Modifier.padding(top = 4.dp, start = 4.dp)
            )
        }
    }
}

@Preview(showBackground = true, showSystemUi = true)
@Composable
fun AuthScreenPreview() {
    VoteCampusTheme { AuthContent() }
}
