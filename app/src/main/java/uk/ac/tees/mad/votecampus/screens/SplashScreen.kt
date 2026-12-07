package uk.ac.tees.mad.votecampus.screens

import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavController
import androidx.navigation.compose.rememberNavController
import com.google.firebase.auth.FirebaseAuth
import kotlinx.coroutines.delay
import uk.ac.tees.mad.votecampus.navigation.Screen
import uk.ac.tees.mad.votecampus.ui.theme.Ink
import uk.ac.tees.mad.votecampus.ui.theme.Mint
import uk.ac.tees.mad.votecampus.ui.theme.SlateText
import uk.ac.tees.mad.votecampus.ui.theme.Violet
import uk.ac.tees.mad.votecampus.ui.theme.VoteCampusTheme
import uk.ac.tees.mad.votecampus.ui.theme.WhiteText

@Composable
fun SplashScreen(navController: NavController) {
    var visible by remember { mutableStateOf(false) }
    val alpha by animateFloatAsState(
        targetValue = if (visible) 1f else 0f,
        animationSpec = tween(900),
        label = "alpha"
    )

    LaunchedEffect(Unit) {
        visible = true
        delay(2800)
        val route = if (FirebaseAuth.getInstance().currentUser != null) Screen.Home.route
        else Screen.Auth.route
        navController.navigate(route) {
            popUpTo(Screen.Splash.route) { inclusive = true }
        }
    }

    SplashContent(alpha = alpha)
}

@Composable
fun SplashContent(alpha: Float = 1f) {
    val pulse = rememberInfiniteTransition(label = "pulse")
    val pulseScale by pulse.animateFloat(
        initialValue = 1f,
        targetValue = 1.12f,
        animationSpec = infiniteRepeatable(tween(1200, easing = LinearEasing), RepeatMode.Reverse),
        label = "scale"
    )
    val dotAnim by pulse.animateFloat(
        initialValue = 0.3f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(tween(700), RepeatMode.Reverse),
        label = "dot"
    )

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(
                Brush.radialGradient(
                    colors = listOf(Violet.copy(alpha = 0.18f), Ink),
                    radius = 900f
                )
            ),
        contentAlignment = Alignment.Center
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            modifier = Modifier.alpha(alpha)
        ) {
            Box(
                modifier = Modifier
                    .scale(pulseScale)
                    .size(110.dp)
                    .clip(RoundedCornerShape(32.dp))
                    .background(
                        Brush.linearGradient(listOf(Violet, Mint.copy(alpha = 0.6f)))
                    ),
                contentAlignment = Alignment.Center
            ) {
                Text("✦", fontSize = 52.sp, color = WhiteText)
            }

            Spacer(modifier = Modifier.height(36.dp))

            Text(
                text = "VOTE",
                color = WhiteText,
                fontSize = 52.sp,
                fontWeight = FontWeight.Black,
                letterSpacing = 6.sp,
                lineHeight = 52.sp
            )
            Text(
                text = "CAMPUS",
                color = Mint,
                fontSize = 22.sp,
                fontWeight = FontWeight.Bold,
                letterSpacing = 10.sp
            )

            Spacer(modifier = Modifier.height(64.dp))

            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                repeat(3) { i ->
                    Box(
                        modifier = Modifier
                            .size(8.dp)
                            .clip(CircleShape)
                            .background(
                                if (i == 1) Mint.copy(alpha = dotAnim) else SlateText.copy(alpha = 0.4f)
                            )
                    )
                }
            }

            Spacer(modifier = Modifier.height(12.dp))

            Text(
                text = "Initialising session…",
                color = SlateText,
                fontSize = 12.sp,
                letterSpacing = 1.sp
            )
        }

        Text(
            text = "CAMPUS POLLING PLATFORM",
            color = SlateText.copy(alpha = 0.35f),
            fontSize = 10.sp,
            letterSpacing = 3.sp,
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .padding(bottom = 40.dp)
                .alpha(alpha)
        )
    }
}

@Preview(showBackground = true, showSystemUi = true)
@Composable
fun SplashScreenPreview() {
    VoteCampusTheme { SplashContent() }
}
